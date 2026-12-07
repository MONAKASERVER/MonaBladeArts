package net.monacraft.bladearts.combat;

import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.item.BladeItemFactory;
import net.monacraft.bladearts.item.BladeType;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Renders a smooth, interpolated 3D waist-mounted katana sheath (鞘) on each player's left hip.
 * Shows the empty themed Saya while the blade is drawn in main hand, and the sheathed katana
 * while carried in the hotbar/offhand, with crisp metallic draw/sheath audio cues.
 */
public final class WaistSheathService implements Listener {
    private final MonaBladeArtsPlugin plugin;
    private final BladeItemFactory items;
    private final Map<UUID, SheathEntry> active = new HashMap<>();
    private final Set<UUID> hiddenPlayers = new HashSet<>();

    private static final class SheathEntry {
        ItemDisplay display;
        BladeType lastBlade;
        boolean lastDrawn;
    }

    public WaistSheathService(MonaBladeArtsPlugin plugin, BladeItemFactory items) {
        this.plugin = plugin;
        this.items = items;
    }

    public boolean toggle(Player player) {
        UUID id = player.getUniqueId();
        if (hiddenPlayers.remove(id)) {
            return true;
        }
        hiddenPlayers.add(id);
        remove(id);
        return false;
    }

    public void tick() {
        if (!plugin.getConfig().getBoolean("sheath.enabled", true)) {
            if (!active.isEmpty()) clear();
            return;
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            updatePlayer(player);
        }
    }

    private void updatePlayer(Player player) {
        UUID id = player.getUniqueId();
        if (hiddenPlayers.contains(id)
                || !player.isOnline()
                || player.isDead()
                || player.isInvisible()
                || player.getGameMode() == GameMode.SPECTATOR) {
            remove(id);
            return;
        }

        ItemStack mainHand = player.getInventory().getItemInMainHand();
        BladeType mainBlade = items.type(mainHand);
        boolean drawn = mainBlade != null;
        BladeType carried = drawn ? mainBlade : findHotbarBlade(player);
        if (carried == null) {
            remove(id);
            return;
        }

        Location hip = computeHipLocation(player);
        SheathEntry entry = active.get(id);
        if (entry != null && (entry.display == null || !entry.display.isValid() || entry.display.getWorld() != player.getWorld())) {
            remove(id);
            entry = null;
        }

        boolean visualChanged = entry == null || entry.lastBlade != carried || entry.lastDrawn != drawn;
        if (entry == null) {
            entry = new SheathEntry();
            entry.display = spawnSheathDisplay(hip, carried, drawn);
            entry.lastBlade = carried;
            entry.lastDrawn = drawn;
            active.put(id, entry);
            return;
        }

        if (visualChanged) {
            ItemStack visual = drawn ? items.saya(carried) : items.blade(carried);
            entry.display.setItemStack(visual);
            if (entry.lastDrawn != drawn) {
                player.getWorld().playSound(player.getLocation(),
                        Sound.ITEM_ARMOR_EQUIP_IRON, SoundCategory.PLAYERS, 0.45f, drawn ? 1.85f : 1.25f);
            }
            entry.lastBlade = carried;
            entry.lastDrawn = drawn;
        }

        entry.display.teleport(hip);
        applyHipTransform(entry.display, player, drawn);
    }

    private BladeType findHotbarBlade(Player player) {
        BladeType off = items.type(player.getInventory().getItemInOffHand());
        if (off != null) return off;
        for (int slot = 0; slot < 9; slot++) {
            BladeType found = items.type(player.getInventory().getItem(slot));
            if (found != null) return found;
        }
        return null;
    }

    private Location computeHipLocation(Player player) {
        Location base = player.getLocation();
        double yawRad = Math.toRadians(base.getYaw());
        // Player's left side vector (perpendicular to forward)
        double leftX = Math.cos(yawRad) * 0.36;
        double leftZ = Math.sin(yawRad) * 0.36;
        // Slight backward offset along body
        double backX = Math.sin(yawRad) * 0.14;
        double backZ = -Math.cos(yawRad) * 0.14;
        double height = player.isSneaking() ? 0.68 : 0.88;
        Location hip = base.clone().add(leftX + backX, height, leftZ + backZ);
        hip.setYaw(base.getYaw());
        hip.setPitch(0f);
        return hip;
    }

    private ItemDisplay spawnSheathDisplay(Location hip, BladeType blade, boolean drawn) {
        ItemStack visual = drawn ? items.saya(blade) : items.blade(blade);
        return hip.getWorld().spawn(hip, ItemDisplay.class, entity -> {
            entity.setItemStack(visual);
            entity.setPersistent(false);
            entity.setBillboard(Display.Billboard.FIXED);
            entity.setTeleportDuration(2);
            entity.setViewRange(0.75f);
            float scale = drawn ? 0.72f : 0.76f;
            Quaternionf rot = new Quaternionf()
                    .rotateY((float) Math.toRadians(90))
                    .rotateZ((float) Math.toRadians(drawn ? 128 : 132));
            entity.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    rot,
                    new Vector3f(scale, scale, scale),
                    new Quaternionf()
            ));
        });
    }

    private void applyHipTransform(ItemDisplay display, Player player, boolean drawn) {
        float scale = drawn ? 0.72f : 0.76f;
        float pitchTilt = player.isSneaking() ? 142f : (drawn ? 128f : 132f);
        Quaternionf rot = new Quaternionf()
                .rotateY((float) Math.toRadians(90))
                .rotateZ((float) Math.toRadians(pitchTilt));
        display.setTransformation(new Transformation(
                new Vector3f(0f, 0f, 0f),
                rot,
                new Vector3f(scale, scale, scale),
                new Quaternionf()
        ));
    }

    private void remove(UUID id) {
        SheathEntry entry = active.remove(id);
        if (entry != null && entry.display != null && entry.display.isValid()) {
            entry.display.remove();
        }
    }

    public void clear() {
        for (SheathEntry entry : active.values()) {
            if (entry != null && entry.display != null && entry.display.isValid()) {
                entry.display.remove();
            }
        }
        active.clear();
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) { remove(event.getPlayer().getUniqueId()); }
    @EventHandler public void onWorld(PlayerChangedWorldEvent event) { remove(event.getPlayer().getUniqueId()); }
    @EventHandler public void onDeath(PlayerDeathEvent event) { remove(event.getEntity().getUniqueId()); }
}
