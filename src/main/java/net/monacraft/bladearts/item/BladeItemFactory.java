package net.monacraft.bladearts.item;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.monacraft.bladearts.BladeKeys;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class BladeItemFactory {
    private final BladeKeys keys;
    public BladeItemFactory(BladeKeys keys) { this.keys = keys; }

    public ItemStack blade(BladeType type) {
        ItemStack stack = craftEngine(type.model(), type.material());
        ItemMeta meta = stack.getItemMeta();
        meta.setItemModel(NamespacedKey.fromString(type.model()));
        NamedTextColor titleColor = type.isInfinityExpansion() ? NamedTextColor.LIGHT_PURPLE
                : type.isMonaProjectE() ? NamedTextColor.RED
                : type.isSlimefunMech() ? NamedTextColor.GOLD : NamedTextColor.AQUA;
        meta.displayName(Component.text(type.displayName(), titleColor).decoration(TextDecoration.ITALIC, false));
        meta.lore(buildLore(type, 0, 0, 0, false));
        meta.getPersistentDataContainer().set(keys.id(), PersistentDataType.STRING, type.id());
        meta.getPersistentDataContainer().set(keys.kills(), PersistentDataType.INTEGER, 0);
        meta.getPersistentDataContainer().set(keys.refine(), PersistentDataType.INTEGER, 0);
        meta.getPersistentDataContainer().set(keys.souls(), PersistentDataType.INTEGER, 0);
        meta.getPersistentDataContainer().set(keys.broken(), PersistentDataType.BYTE, (byte) 0);
        meta.getPersistentDataContainer().set(keys.bladeUuid(), PersistentDataType.STRING, java.util.UUID.randomUUID().toString());
        meta.getPersistentDataContainer().set(keys.createdAt(), PersistentDataType.LONG, System.currentTimeMillis());
        meta.getPersistentDataContainer().set(keys.evolutionHistory(), PersistentDataType.STRING, type.displayName());
        if (meta instanceof Damageable damageable) damageable.setMaxDamage(type.durability());
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack material(BladeMaterialItem type, int amount) {
        ItemStack stack = craftEngine(type.model(), type.material());
        stack.setAmount(Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        meta.setItemModel(NamespacedKey.fromString(type.model()));
        NamedTextColor color = switch (type.group()) {
            case METAL -> NamedTextColor.GOLD;
            case CORE -> NamedTextColor.AQUA;
            case MECH -> NamedTextColor.YELLOW;
            case COSMIC -> NamedTextColor.LIGHT_PURPLE;
            case LAW_CORE -> NamedTextColor.RED;
        };
        meta.displayName(Component.text(type.displayName(), color).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                line(type.group() == BladeMaterialItem.Group.LAW_CORE
                        ? "【法則核】クラフト・EMC変換・複製不可"
                        : "MonaBladeArts 抜刀鍛造素材", NamedTextColor.GRAY)));
        meta.getPersistentDataContainer().set(keys.id(), PersistentDataType.STRING, type.id());
        stack.setItemMeta(meta);
        return stack;
    }

    /**
     * Evolves a blade to the target BladeType while inheriting 100% of KillCount, ProudSoul,
     * Refine, Enchantments, UUID, Original Owner, Creation Date, and Evolution History.
     */
    public ItemStack evolveBlade(ItemStack source, BladeType target, String ownerName) {
        ItemStack evolved = blade(target);
        if (source == null || !source.hasItemMeta()) return evolved;

        int kills = get(source, keys.kills());
        int refine = get(source, keys.refine());
        int souls = get(source, keys.souls());
        var srcPdc = source.getItemMeta().getPersistentDataContainer();
        String uuid = srcPdc.getOrDefault(keys.bladeUuid(), PersistentDataType.STRING, java.util.UUID.randomUUID().toString());
        long createdAt = srcPdc.getOrDefault(keys.createdAt(), PersistentDataType.LONG, System.currentTimeMillis());
        String origOwner = srcPdc.getOrDefault(keys.originalOwner(), PersistentDataType.STRING, ownerName);
        String history = srcPdc.getOrDefault(keys.evolutionHistory(), PersistentDataType.STRING, "");
        String nextHistory = history.isEmpty() ? target.displayName() : (history + " → " + target.displayName());

        // Inherit all enchantments
        source.getEnchantments().forEach((ench, lvl) -> evolved.addUnsafeEnchantment(ench, lvl));

        ItemMeta meta = evolved.getItemMeta();
        var dstPdc = meta.getPersistentDataContainer();
        dstPdc.set(keys.bladeUuid(), PersistentDataType.STRING, uuid);
        dstPdc.set(keys.createdAt(), PersistentDataType.LONG, createdAt);
        dstPdc.set(keys.originalOwner(), PersistentDataType.STRING, origOwner);
        dstPdc.set(keys.evolutionHistory(), PersistentDataType.STRING, nextHistory);
        dstPdc.set(keys.broken(), PersistentDataType.BYTE, (byte) 0);
        if (meta instanceof Damageable d) {
            d.setMaxDamage(target.durability() + net.monacraft.bladearts.combat.CombatMath.refineDurabilityBonus(refine));
            d.setDamage(0);
        }
        evolved.setItemMeta(meta);

        setCombatData(evolved, kills, refine, souls);
        if (target.isRechargeable()) {
            net.monacraft.bladearts.slimefun.BladeEnergyService.recharge(evolved, target.maxEnergyCharge());
        }
        return evolved;
    }

    public ItemStack saya(BladeType type) {
        String model = type.sayaModel();
        ItemStack stack = craftEngine(model, org.bukkit.Material.STICK);
        ItemMeta meta = stack.getItemMeta();
        meta.setItemModel(NamespacedKey.fromString(model));
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack soul(SoulItem type, int amount) {
        ItemStack stack = craftEngine(type.model(), type.material());
        stack.setAmount(amount);
        ItemMeta meta = stack.getItemMeta();
        meta.setItemModel(NamespacedKey.fromString(type.model()));
        meta.displayName(Component.text(type.displayName(), NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false));
        meta.getPersistentDataContainer().set(keys.id(), PersistentDataType.STRING, type.id());
        stack.setItemMeta(meta);
        return stack;
    }

    public BladeType type(ItemStack stack) {
        if (stack == null || stack.getType().isAir() || !stack.hasItemMeta()) return null;
        String id = stack.getItemMeta().getPersistentDataContainer().get(keys.id(), PersistentDataType.STRING);
        return id == null ? null : BladeType.byId(id);
    }

    public String id(ItemStack stack) {
        if (stack == null || stack.getType().isAir() || !stack.hasItemMeta()) return null;
        return stack.getItemMeta().getPersistentDataContainer().get(keys.id(), PersistentDataType.STRING);
    }

    public int get(ItemStack stack, org.bukkit.NamespacedKey key) {
        if (stack == null || !stack.hasItemMeta()) return 0;
        return stack.getItemMeta().getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    public boolean isBroken(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) return false;
        return stack.getItemMeta().getPersistentDataContainer().getOrDefault(keys.broken(), PersistentDataType.BYTE, (byte) 0) == 1;
    }

    public void setBroken(ItemStack stack, boolean broken) {
        BladeType type = type(stack);
        if (type == null) return;
        ItemMeta meta = stack.getItemMeta();
        meta.getPersistentDataContainer().set(keys.broken(), PersistentDataType.BYTE, (byte) (broken ? 1 : 0));
        int kills = get(stack, keys.kills());
        int refine = get(stack, keys.refine());
        int souls = get(stack, keys.souls());
        meta.lore(buildLore(type, kills, refine, souls, broken));
        stack.setItemMeta(meta);
        net.monacraft.bladearts.slimefun.BladeEnergyService.syncChargeLore(stack, type);
    }

    public void setCombatData(ItemStack stack, int kills, int refine, int souls) {
        BladeType type = type(stack);
        if (type == null) return;
        boolean broken = isBroken(stack);
        ItemMeta meta = stack.getItemMeta();
        int safeRefine = Math.max(0, refine);
        meta.getPersistentDataContainer().set(keys.kills(), PersistentDataType.INTEGER, Math.max(0, kills));
        meta.getPersistentDataContainer().set(keys.refine(), PersistentDataType.INTEGER, safeRefine);
        meta.getPersistentDataContainer().set(keys.souls(), PersistentDataType.INTEGER, Math.max(0, Math.min(10_000_000, souls)));
        if (meta instanceof Damageable damageable) {
            damageable.setMaxDamage(type.durability() + net.monacraft.bladearts.combat.CombatMath.refineDurabilityBonus(safeRefine));
        }
        meta.lore(buildLore(type, kills, safeRefine, souls, broken));
        stack.setItemMeta(meta);
        net.monacraft.bladearts.slimefun.BladeEnergyService.syncChargeLore(stack, type);
    }

    public void damage(ItemStack stack, int amount) {
        if (stack == null || !(stack.getItemMeta() instanceof Damageable damageable)) return;
        damageable.setDamage(Math.min(damageable.getMaxDamage(), damageable.getDamage() + Math.max(0, amount)));
        stack.setItemMeta(damageable);
    }

    private ItemStack craftEngine(String id, org.bukkit.Material fallback) {
        try {
            var definition = CraftEngineItems.byId(id);
            if (definition != null) return definition.buildBukkitItem();
        } catch (LinkageError | RuntimeException ignored) {}
        return new ItemStack(fallback);
    }
    private static List<Component> buildLore(BladeType type, int kills, int refine, int souls, boolean broken) {
        java.util.ArrayList<Component> lines = new java.util.ArrayList<>();
        if (broken) {
            lines.add(line("【破損】金床で耀魂素材と合成して修復可能", NamedTextColor.DARK_RED));
        }
        if (type.isInfinityExpansion()) {
            lines.add(line("[InfinityExpansion 無限刀アドオン]", NamedTextColor.LIGHT_PURPLE));
        } else if (type.isMonaProjectE()) {
            lines.add(line("[MonaProjectE 錬金刀アドオン]", NamedTextColor.RED));
        } else if (type.isSlimefunMech()) {
            lines.add(line("[Slimefun 機械刀アドオン]", NamedTextColor.AQUA));
        }
        lines.add(line("SA: " + type.slashArt().label(), NamedTextColor.GOLD));
        lines.add(line("SE: " + type.specialEffect().label() + " (要Lv." + type.specialEffect().requiredLevel() + ")", NamedTextColor.GREEN));
        lines.add(line("基礎威力: " + type.damage() + "  /  最大耐久: " + (type.durability() + net.monacraft.bladearts.combat.CombatMath.refineDurabilityBonus(refine)), NamedTextColor.RED));
        lines.add(line("討伐数: " + kills + "  /  鍛錬: +" + refine, NamedTextColor.DARK_AQUA));
        lines.add(line("耀魂: " + souls, NamedTextColor.LIGHT_PURPLE));
        if (type.isRechargeable()) {
            lines.add(line("⚡ 0.0 / " + (int) type.maxEnergyCharge() + " J", NamedTextColor.YELLOW));
        }
        if (type.isMonaProjectE()) {
            lines.add(line("✦ EMC消費: " + type.swingEmcCost() + " / 奥義 " + (type.swingEmcCost() * 16L) + " EMC", NamedTextColor.GOLD));
        }
        return lines;
    }
    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
