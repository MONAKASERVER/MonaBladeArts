package net.monacraft.bladearts.item;

import net.monacraft.bladearts.BladeKeys;
import net.monacraft.bladearts.combat.CombatMath;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

/**
 * SlashBlade: Resharped-style Anvil forging & Broken-blade repair.
 * Each ProudSoul tier raises the maximum refine cap and repairs durability:
 *   FRAGMENT (10), SOUL (50), INGOT (100), SPHERE (150), CRYSTAL (200), TRAPEZOHEDRON (250, +2 refine).
 */
public final class BladeForgeListener implements Listener {
    private final BladeItemFactory items;
    private final BladeKeys keys;

    public BladeForgeListener(BladeItemFactory items, BladeKeys keys) {
        this.items = items;
        this.keys = keys;
    }

    @EventHandler
    public void onPrepare(PrepareAnvilEvent event) {
        ItemStack blade = event.getInventory().getFirstItem();
        ItemStack catalyst = event.getInventory().getSecondItem();
        BladeType type = items.type(blade);
        if (type == null || catalyst == null) return;

        String catId = items.id(catalyst);
        if (catId == null) return;

        ForgeTier tier = tierFor(catId);
        if (tier == null) return;

        int refine = items.get(blade, keys.refine());
        boolean broken = items.isBroken(blade);
        boolean damaged = blade.getItemMeta() instanceof Damageable d && d.getDamage() > 0;
        boolean canRefine = refine < tier.maxRefine;
        if (!canRefine && !broken && !damaged) {
            event.setResult(null);
            return;
        }

        ItemStack result = blade.clone();
        int nextRefine = canRefine ? Math.min(tier.maxRefine, refine + tier.refineGain) : refine;
        int kills = items.get(blade, keys.kills());
        int souls = Math.min(100, items.get(blade, keys.souls()) + tier.soulGain);

        if (broken) {
            items.setBroken(result, false);
        }
        items.setCombatData(result, kills, nextRefine, souls);

        if (result.getItemMeta() instanceof Damageable d) {
            int maxDmg = type.durability() + CombatMath.refineDurabilityBonus(nextRefine);
            d.setMaxDamage(maxDmg);
            int restored = (int) Math.ceil(maxDmg * tier.repairFraction);
            d.setDamage(Math.max(0, d.getDamage() - restored));
            result.setItemMeta(d);
        }

        event.setResult(result);
        event.getView().setRepairCost(Math.min(39, 3 + Math.min(25, nextRefine / 5)));
    }

    private ForgeTier tierFor(String id) {
        if (SoulItem.FRAGMENT.id().equals(id)) return new ForgeTier(10, 1, 0.25, 5);
        if (SoulItem.SOUL.id().equals(id)) return new ForgeTier(50, 1, 0.40, 12);
        if (SoulItem.INGOT.id().equals(id)) return new ForgeTier(100, 1, 0.65, 20);
        if (SoulItem.SPHERE.id().equals(id)) return new ForgeTier(150, 1, 0.85, 30);
        if (SoulItem.CRYSTAL.id().equals(id)) return new ForgeTier(200, 1, 1.00, 45);
        if (SoulItem.TRAPEZOHEDRON.id().equals(id)) return new ForgeTier(250, 2, 1.00, 60);
        return null;
    }

    private record ForgeTier(int maxRefine, int refineGain, double repairFraction, int soulGain) {}
}
