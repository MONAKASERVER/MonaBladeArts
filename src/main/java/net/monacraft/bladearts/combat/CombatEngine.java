package net.monacraft.bladearts.combat;

import io.papermc.paper.event.player.PlayerArmSwingEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.monacraft.bladearts.BladeKeys;
import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.item.BladeItemFactory;
import net.monacraft.bladearts.item.BladeType;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class CombatEngine implements Listener {
    private final MonaBladeArtsPlugin plugin;
    private final BladeItemFactory items;
    private final BladeKeys keys;
    private final BladeAnimationEngine animations;
    private final ProjectEEmcService emc;
    private final UniqueSpecialEffectService specialEffects;
    private final UniqueSlashArtExecutor slashArts;
    private final Map<UUID, PlayerCombatState> states = new HashMap<>();
    private final Set<UUID> internalDamage = new HashSet<>();
    private final long comboReset;
    private final long globalCooldown;
    private final int maxTargets;
    private final double range;
    private final boolean pvp;

    public CombatEngine(MonaBladeArtsPlugin plugin, BladeItemFactory items, BladeKeys keys) {
        this.plugin = plugin;
        this.items = items;
        this.keys = keys;
        this.animations = new BladeAnimationEngine(plugin);
        this.emc = new ProjectEEmcService();
        this.specialEffects = new UniqueSpecialEffectService(plugin, items, keys, animations, emc);
        this.slashArts = new UniqueSlashArtExecutor(plugin, animations, specialEffects, emc);
        comboReset = plugin.getConfig().getLong("combat.combo-reset-ticks", 18);
        globalCooldown = plugin.getConfig().getLong("combat.global-cooldown-ticks", 4);
        maxTargets = plugin.getConfig().getInt("combat.max-targets-per-swing", 8);
        range = plugin.getConfig().getDouble("combat.hit-range", 4.25);
        pvp = plugin.getConfig().getBoolean("combat.pvp-enabled", false);
    }

    private PlayerCombatState state(Player player) { return states.computeIfAbsent(player.getUniqueId(), ignored -> new PlayerCombatState()); }
    private long tick() { return Bukkit.getCurrentTick(); }
    private boolean disabled(Player player) { return plugin.getConfig().getStringList("combat.disabled-worlds").contains(player.getWorld().getName()); }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onVanillaAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (internalDamage.remove(event.getEntity().getUniqueId())) return;
        BladeType blade = items.type(player.getInventory().getItemInMainHand());
        if (blade == null || disabled(player)) return;
        event.setCancelled(true);
        if (event.getEntity() instanceof LivingEntity target) attack(player, target);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onSwing(PlayerArmSwingEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player player = event.getPlayer();
        if (items.type(player.getInventory().getItemInMainHand()) == null || disabled(player)) return;
        attack(player, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !event.getAction().isRightClick()) return;
        Player player = event.getPlayer();
        if (items.type(player.getInventory().getItemInMainHand()) == null || disabled(player)) return;
        event.setCancelled(true);
        if (player.isSneaking()) {
            special(player);
        } else if (!player.isOnGround()) {
            heavyRainSwords(player);
        } else if (player.isSprinting()) {
            blisteringSwords(player);
        } else {
            summonedSword(player);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (items.type(player.getInventory().getItemInMainHand()) == null || disabled(player)) return;
        event.setCancelled(true);
        if (player.isSneaking() && player.isSprinting()) {
            superSpecial(player);
        } else if (player.isSneaking()) {
            stormSwords(player);
        } else {
            spiralSwords(player);
        }
    }

    public void attack(Player player, LivingEntity preferred) {
        ItemStack held = player.getInventory().getItemInMainHand();
        BladeType blade = items.type(held);
        if (blade == null || player.isDead() || disabled(player)) return;
        PlayerCombatState state = state(player);
        long now = tick();
        if (now - state.lastActionTick < globalCooldown) return;
        state.lastActionTick = now;
        state.drawn = true;

        int step = CombatMath.nextCombo(state.comboStep, now - state.lastAttackTick, comboReset, 4);
        state.comboStep = step;
        state.lastAttackTick = now;

        boolean air = !player.isOnGround();
        boolean drawSlash = player.isSneaking() && !air;
        boolean dash = player.isSprinting() && !air;
        boolean plunge = air && step == 3;
        double multiplier = drawSlash ? 1.48 : air ? (plunge ? 1.70 : 1.15) : dash ? 1.32 : switch (step) {
            case 1 -> 0.92; case 2 -> 1.02; case 3 -> 1.20; default -> 1.46;
        };
        double arc = drawSlash ? 135 : step == 4 ? 185 : 85;
        double actionRange = dash ? range + 1.55 : (step == 4 || drawSlash) ? range + 0.65 : range;

        // SlashBlade-style combat motion impulses
        Vector flatLook = player.getLocation().getDirection().setY(0);
        if (flatLook.lengthSquared() > 0.001) flatLook.normalize();
        if (dash) {
            player.setVelocity(player.getVelocity().add(flatLook.clone().multiply(0.68)).setY(Math.max(player.getVelocity().getY(), 0.08)));
        } else if (drawSlash) {
            player.setVelocity(player.getVelocity().add(flatLook.clone().multiply(0.45)));
        } else if (step == 4 && !air) {
            player.setVelocity(player.getVelocity().add(flatLook.clone().multiply(0.28)));
        } else if (plunge) {
            player.setVelocity(new Vector(flatLook.getX() * 0.25, -0.82, flatLook.getZ() * 0.25));
            schedulePlungeLanding(player, blade);
        }

        List<LivingEntity> targets = findTargets(player, preferred, actionRange, arc);
        int refine = items.get(held, keys.refine());
        boolean broken = items.isBroken(held);
        CombatRank rank = CombatRank.fromScore(state.rankScore);
        boolean sfPowered = !broken && blade.isRechargeable() && net.monacraft.bladearts.slimefun.BladeEnergyService.consume(held, blade.swingEnergyCost());
        boolean emcPowered = !broken && blade.isMonaProjectE() && emc.consume(player, blade.swingEmcCost(), "bladearts:" + blade.id() + ":swing");
        if (emcPowered) state.emcSpentTotal += blade.swingEmcCost();
        boolean powered = sfPowered || emcPowered;
        double powerBonus = emcPowered ? 1.25 : (sfPowered ? 1.20 : 1.0);
        double brokenScale = broken ? 0.35 : 1.0;
        double baseDamage = blade.damage() * multiplier * CombatMath.refineMultiplier(refine) * CombatMath.rankMultiplier(rank) * powerBonus * brokenScale;
        int hitCount = 0;
        for (LivingEntity target : targets) {
            if (!canHit(player, target)) continue;
            double seMult = broken ? 1.0 : specialEffects.preHitMultiplier(player, target, blade, held, state, air, plunge);
            double finalDamage = baseDamage * seMult;
            deal(player, target, finalDamage);
            applyKnockback(player, target, step, air, plunge);
            if (!broken) {
                specialEffects.onHit(player, target, blade, held, state, finalDamage, isBoss(target), (t, d) -> deal(player, t, d));
                if (step == 4 || drawSlash || plunge) applyBladeFlavor(player, target, blade, false);
            }
            hitCount++;
        }

        // Aerial rave micro-hover when landing aerial combo steps 1-2
        if (air && !plunge && hitCount > 0) {
            player.setVelocity(player.getVelocity().setY(Math.max(player.getVelocity().getY(), 0.22)));
        }
        if (dash && (blade.artStyle() == BladeType.ArtStyle.GALE || blade.artStyle() == BladeType.ArtStyle.THUNDER)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 30, 0, true, false, false));
        }

        animations.playSlash(player, blade, held, step, drawSlash, dash, air, hitCount > 0);
        if (hitCount > 0) addRank(player, state, 8 + hitCount * 3 + step * 2);
        if (!powered) damageBlade(player, 1);
    }

    public void summonedSword(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        long cooldown = plugin.getConfig().getLong("combat.summoned-sword-cooldown-ticks", 12);
        if (now - state.lastSummonedSwordTick < cooldown) return;
        int cost = plugin.getConfig().getInt("souls.summoned-sword-cost", 5);
        ItemStack bladeStack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(bladeStack);
        if (type == null) return;
        int souls = items.get(bladeStack, keys.souls());
        if (souls < cost) { player.sendActionBar(Component.text("魂量が不足しています", NamedTextColor.RED)); return; }
        state.lastSummonedSwordTick = now;
        items.setCombatData(bladeStack, items.get(bladeStack, keys.kills()), items.get(bladeStack, keys.refine()), souls - cost);

        Location start = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(0.75)).add(0, -0.15, 0);
        Vector direction = start.getDirection().normalize();
        double maxDist = switch (type.artStyle()) {
            case INF_ETERNITY -> 48.0;
            case INF_MATRIX -> 44.0;
            case PE_KLEIN_OMEGA -> 42.0;
            case INF_VOID, INF_SINGULARITY -> 40.0;
            case PE_RED_MATTER -> 38.0;
            case MECH_RAIL, MECH_OVERDRIVE -> 36.0;
            default -> 24.0;
        };
        var result = player.getWorld().rayTraceEntities(start, direction, maxDist, 0.4, entity -> entity instanceof LivingEntity living && canHit(player, living));
        Location end = result != null
                ? result.getHitPosition().toLocation(player.getWorld())
                : start.clone().add(direction.clone().multiply(maxDist));

        boolean sfPowered = type.isRechargeable() && net.monacraft.bladearts.slimefun.BladeEnergyService.consume(bladeStack, type.swingEnergyCost() * 3.5f);
        boolean emcPowered = type.isMonaProjectE() && emc.consume(player, type.swingEmcCost() * 4L, "bladearts:" + type.id() + ":summon");
        boolean hit = result != null && result.getHitEntity() instanceof LivingEntity;
        animations.playSummonedSword(player, type, bladeStack, start, end, hit);
        if (hit && result.getHitEntity() instanceof LivingEntity target) {
            double dmgMult = emcPowered ? 1.08 : (sfPowered ? 1.02 : 0.85);
            deal(player, target, type.damage() * dmgMult);
            addRank(player, state, 14);
        }
    }

    public void special(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        long cooldown = plugin.getConfig().getLong("combat.special-cooldown-ticks", 80);
        if (now - state.lastSpecialTick < cooldown) {
            player.sendActionBar(Component.text("奥義再使用まで " + String.format("%.1f", (cooldown - (now - state.lastSpecialTick)) / 20.0) + "秒", NamedTextColor.YELLOW));
            return;
        }
        int cost = plugin.getConfig().getInt("souls.special-cost", 30);
        ItemStack bladeStack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(bladeStack);
        if (type == null) return;
        if (items.isBroken(bladeStack)) {
            player.sendActionBar(Component.text("破損中の刀では奥義を発動できません", NamedTextColor.RED));
            return;
        }
        int souls = items.get(bladeStack, keys.souls());
        if (souls < cost) { player.sendActionBar(Component.text("奥義には耀魂" + cost + "が必要です", NamedTextColor.RED)); return; }
        state.lastSpecialTick = now;
        items.setCombatData(bladeStack, items.get(bladeStack, keys.kills()), items.get(bladeStack, keys.refine()), souls - cost);

        CombatRank rank = CombatRank.fromScore(state.rankScore);
        boolean sfPowered = type.isRechargeable() && net.monacraft.bladearts.slimefun.BladeEnergyService.consume(bladeStack, type.swingEnergyCost() * 12.0f);
        long specialEmcCost = type.swingEmcCost() * 16L;
        boolean emcPowered = type.isMonaProjectE() && emc.consume(player, specialEmcCost, "bladearts:" + type.id() + ":special");
        boolean powered = sfPowered || emcPowered;
        double specialScale = (emcPowered ? 1.30 : (sfPowered ? 1.25 : 1.0)) * CombatMath.rankMultiplier(rank);
        String suffix = type.isRechargeable()
                ? (sfPowered ? " ⚡OVERDRIVE" : " (電力不足・通常出力)")
                : type.isMonaProjectE()
                ? (emcPowered ? " ✦EMC増幅 (-" + specialEmcCost + " EMC)" : " (EMC不足・通常出力)")
                : "";
        player.sendActionBar(Component.text("SA《" + type.slashArt().label() + "》" + suffix, powered ? NamedTextColor.AQUA : NamedTextColor.GOLD));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, org.bukkit.SoundCategory.PLAYERS, 0.42f, 1.85f);
        if (emcPowered) state.emcSpentTotal += specialEmcCost;

        slashArts.execute(player, type, bladeStack, state, specialScale, new UniqueSlashArtExecutor.DamageBridge() {
            @Override public void deal(Player p, LivingEntity t, double amt) { CombatEngine.this.deal(p, t, amt); }
            @Override public boolean canHit(Player p, LivingEntity t) { return CombatEngine.this.canHit(p, t); }
            @Override public boolean isBoss(LivingEntity t) { return CombatEngine.this.isBoss(t); }
            @Override public List<LivingEntity> findTargets(Player p, double r, double arc) { return CombatEngine.this.findTargets(p, null, r, arc); }
            @Override public LivingEntity resolveTarget(Player p, double r) { return CombatEngine.this.resolveLockedOrAimedTarget(p, r); }
        });
        addRank(player, state, 35);
        if (!powered) damageBlade(player, 3);
    }

    public void blisteringSwords(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        if (now - state.lastSummonedSwordTick < 24) return;
        ItemStack stack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(stack);
        if (type == null || items.isBroken(stack)) return;
        int souls = items.get(stack, keys.souls());
        int cost = 12;
        if (souls < cost) { player.sendActionBar(Component.text("ブリスタリング幻影剣には耀魂" + cost + "が必要です", NamedTextColor.RED)); return; }
        state.lastSummonedSwordTick = now;
        items.setCombatData(stack, items.get(stack, keys.kills()), items.get(stack, keys.refine()), souls - cost);

        CombatRank rank = CombatRank.fromScore(state.rankScore);
        int count = CombatMath.summonedSwordCount(rank);
        player.sendActionBar(Component.text("幻影剣《ブリスタリング ×" + count + "》", NamedTextColor.AQUA));
        for (int i = 0; i < count; i++) {
            final int idx = i;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline()) return;
                LivingEntity focus = resolveLockedOrAimedTarget(player, 26.0);
                Location start = player.getEyeLocation().add((idx % 2 == 0 ? 0.65 : -0.65), 0.35 + (idx / 2) * 0.15, 0);
                Location end = focus != null ? focus.getLocation().add(0, focus.getHeight() * 0.5, 0)
                        : start.clone().add(player.getEyeLocation().getDirection().multiply(24));
                animations.playSummonedSword(player, type, stack, start, end, focus != null);
                if (focus != null && canHit(player, focus)) {
                    deal(player, focus, type.damage() * 0.42 * CombatMath.rankMultiplier(rank));
                    addRank(player, state, 6);
                }
            }, i * 2L);
        }
    }

    public void heavyRainSwords(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        if (now - state.lastSummonedSwordTick < 30) return;
        ItemStack stack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(stack);
        if (type == null || items.isBroken(stack)) return;
        int souls = items.get(stack, keys.souls());
        int cost = 15;
        if (souls < cost) { player.sendActionBar(Component.text("ヘビーレイン幻影剣には耀魂" + cost + "が必要です", NamedTextColor.RED)); return; }
        state.lastSummonedSwordTick = now;
        items.setCombatData(stack, items.get(stack, keys.kills()), items.get(stack, keys.refine()), souls - cost);

        CombatRank rank = CombatRank.fromScore(state.rankScore);
        int count = CombatMath.summonedSwordCount(rank);
        LivingEntity focus = resolveLockedOrAimedTarget(player, 24.0);
        Location zone = focus != null ? focus.getLocation()
                : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(9.0));
        player.sendActionBar(Component.text("幻影剣《ヘビーレイン ×" + count + "》", NamedTextColor.AQUA));
        animations.playHeavyRainSwords(player, type, stack, zone, count, impact -> {
            for (Entity e : impact.getWorld().getNearbyEntities(impact, 2.2, 2.5, 2.2)) {
                if (!(e instanceof LivingEntity living) || living == player || !canHit(player, living)) continue;
                deal(player, living, type.damage() * 0.55 * CombatMath.rankMultiplier(rank));
                addRank(player, state, 5);
            }
        });
    }

    public void spiralSwords(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        if (now - state.lastSpiralTick < 70) return;
        ItemStack stack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(stack);
        if (type == null || items.isBroken(stack)) return;
        int souls = items.get(stack, keys.souls());
        int cost = 15;
        if (souls < cost) { player.sendActionBar(Component.text("スパイラル幻影剣には耀魂" + cost + "が必要です", NamedTextColor.RED)); return; }
        state.lastSpiralTick = now;
        items.setCombatData(stack, items.get(stack, keys.kills()), items.get(stack, keys.refine()), souls - cost);

        CombatRank rank = CombatRank.fromScore(state.rankScore);
        int count = CombatMath.summonedSwordCount(rank);
        player.sendActionBar(Component.text("幻影剣《スパイラル ×" + count + "》", NamedTextColor.AQUA));
        animations.playSpiralSwords(player, type, stack, count, center -> {
            for (Entity e : center.getWorld().getNearbyEntities(center, 2.8, 1.8, 2.8)) {
                if (!(e instanceof LivingEntity living) || living == player || !canHit(player, living)) continue;
                deal(player, living, type.damage() * 0.35 * CombatMath.rankMultiplier(rank));
                addRank(player, state, 4);
            }
        });
    }

    public void stormSwords(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        if (now - state.lastSummonedSwordTick < 30) return;
        ItemStack stack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(stack);
        if (type == null || items.isBroken(stack)) return;
        LivingEntity target = resolveLockedOrAimedTarget(player, 24.0);
        if (target == null) {
            player.sendActionBar(Component.text("ストーム幻影剣の対象が見つかりません", NamedTextColor.YELLOW));
            return;
        }
        int souls = items.get(stack, keys.souls());
        int cost = 16;
        if (souls < cost) { player.sendActionBar(Component.text("ストーム幻影剣には耀魂" + cost + "が必要です", NamedTextColor.RED)); return; }
        state.lastSummonedSwordTick = now;
        items.setCombatData(stack, items.get(stack, keys.kills()), items.get(stack, keys.refine()), souls - cost);

        CombatRank rank = CombatRank.fromScore(state.rankScore);
        int count = CombatMath.summonedSwordCount(rank);
        player.sendActionBar(Component.text("幻影剣《ストーム ×" + count + "》", NamedTextColor.AQUA));
        animations.playStormSwords(player, type, stack, target, count, () -> {
            if (target.isValid() && !target.isDead() && canHit(player, target)) {
                deal(player, target, type.damage() * (0.42 * count) * CombatMath.rankMultiplier(rank));
                addRank(player, state, 18);
            }
        });
    }

    public void superSpecial(Player player) {
        PlayerCombatState state = state(player);
        long now = tick();
        if (now - state.lastSuperSaTick < 200) {
            player.sendActionBar(Component.text("超必殺技(Super SA)クールダウン中", NamedTextColor.YELLOW));
            return;
        }
        ItemStack stack = player.getInventory().getItemInMainHand();
        BladeType type = items.type(stack);
        if (type == null) return;
        int requiredKills = plugin.getConfig().getInt("super-sa.required-kills", 1000);
        int kills = items.get(stack, keys.kills());
        boolean broken = items.isBroken(stack);
        boolean enchanted = !stack.getEnchantments().isEmpty();
        boolean fullDurability = !(stack.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable d) || d.getDamage() == 0;
        if (broken || !enchanted || !fullDurability || kills < requiredKills) {
            player.sendActionBar(Component.text("Super SA条件: 討伐" + requiredKills + "↑・最大耐久・エンチャント済・非破損", NamedTextColor.RED));
            return;
        }
        state.lastSuperSaTick = now;
        if (stack.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable d) {
            int half = Math.max(1, d.getMaxDamage() / 2);
            d.setDamage(Math.min(d.getMaxDamage() - 1, d.getDamage() + half));
            stack.setItemMeta(d);
        }
        player.sendActionBar(Component.text("✦ SUPER SA《" + type.specialName() + "・極》✦", NamedTextColor.LIGHT_PURPLE));
        animations.playSuperSaOrbit(player, type, stack);
        List<LivingEntity> targets = findTargets(player, null, 14.0, 360);
        for (int wave = 0; wave < 8; wave++) {
            final int pass = wave;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline()) return;
                for (LivingEntity target : targets) {
                    if (!target.isValid() || target.isDead() || !canHit(player, target)) continue;
                    deal(player, target, type.damage() * (pass == 7 ? 2.6 : 0.65));
                    applyBladeFlavor(player, target, type, true);
                    animations.playSpecialSlashWave(target.getLocation().add(0, target.getHeight() * 0.5, 0), type, Math.min(4, pass));
                }
            }, wave * 3L);
        }
        addRank(player, state, 80);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onGuard(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack held = player.getInventory().getItemInMainHand();
        BladeType blade = items.type(held);
        if (blade == null) return;
        PlayerCombatState state = state(player);

        // Defensive SEs (月鏡返刃, 未来予測演算, 暗黒物質装甲) work even outside sneak guard
        Entity damager = event instanceof EntityDamageByEntityEvent by ? by.getDamager() : null;
        double modified = specialEffects.onPlayerDamaged(player, damager, blade, held, state, event.getDamage(), (t, d) -> deal(player, t, d));
        if (modified < 0) {
            event.setCancelled(true);
            return;
        }
        event.setDamage(modified);

        if (!player.isSneaking() || !plugin.getConfig().getBoolean("guard.enabled", true)) return;
        long now = tick();
        long window = plugin.getConfig().getLong("guard.just-guard-window-ticks", 5);
        if (now - state.sneakStartedTick <= window && now - state.lastJustGuardTick > plugin.getConfig().getLong("guard.just-guard-cooldown-ticks", 16)) {
            event.setCancelled(true);
            state.lastJustGuardTick = now;
            state.lastJustGuardEmpoweredTick = now;
            animations.playJustGuard(player, blade);
            player.sendActionBar(Component.text("見切り成功！", NamedTextColor.GOLD));
            addRank(player, state, 22);
            if (event instanceof EntityDamageByEntityEvent by && plugin.getConfig().getBoolean("guard.reflect-projectiles", true)) reflect(player, by.getDamager());
        } else {
            event.setDamage(event.getDamage() * (1.0 - plugin.getConfig().getDouble("guard.damage-reduction", 0.70)));
            animations.playGuardSparks(player, blade);
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        PlayerCombatState state = state(player);
        if (event.isSneaking()) {
            state.sneakStartedTick = tick();
            if (items.type(player.getInventory().getItemInMainHand()) != null) {
                LivingEntity aimed = raytraceTarget(player, 22.0);
                if (aimed != null) {
                    state.lockedTargetId = aimed.getUniqueId();
                    player.sendActionBar(Component.text("◎ ロックオン: " + aimed.getName(), NamedTextColor.YELLOW));
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;
        ItemStack blade = killer.getInventory().getItemInMainHand();
        BladeType type = items.type(blade);
        if (type == null) return;
        int kills = items.get(blade, keys.kills()) + 1;
        int souls = Math.min(plugin.getConfig().getInt("souls.maximum", 100), items.get(blade, keys.souls()) + plugin.getConfig().getInt("souls.gain-per-kill", 3));
        items.setCombatData(blade, kills, items.get(blade, keys.refine()), souls);
        double fragmentChance = isBoss(event.getEntity()) ? 0.65 : 0.18;
        if (ThreadLocalRandom.current().nextDouble() < fragmentChance) event.getDrops().add(items.soul(net.monacraft.bladearts.item.SoulItem.FRAGMENT, 1));
        specialEffects.onKill(killer, event.getEntity(), type, blade, state(killer), (t, d) -> deal(killer, t, d));
        killer.sendActionBar(Component.text("耀魂 " + souls + "/100  •  討伐 " + kills, NamedTextColor.LIGHT_PURPLE));
    }

    public void tickRanks() {
        long now = tick();
        int delay = plugin.getConfig().getInt("combat.rank-decay-delay-ticks", 100);
        int decay = plugin.getConfig().getInt("combat.rank-decay-per-second", 4);
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            ItemStack held = player.getInventory().getItemInMainHand();
            BladeType blade = items.type(held);
            if (blade == null) continue;
            PlayerCombatState state = state(player);
            if (now - state.lastRankGainTick > delay) state.rankScore = CombatMath.clampedRankScore(state.rankScore - decay);
            specialEffects.tickPassive(player, blade, held, state, (t, d) -> deal(player, t, d));
            player.sendActionBar(specialEffects.buildHud(player, blade, held, state));
        }
    }

    public String cycleBladeMode(Player player) {
        BladeType blade = items.type(player.getInventory().getItemInMainHand());
        if (blade == null) return null;
        PlayerCombatState state = state(player);
        if (blade == BladeType.PE_ALCHEMICAL) {
            state.alchemicalMode = (state.alchemicalMode + 1) % 3;
            return switch (state.alchemicalMode) {
                case 1 -> "万象錬成モード: 防御錬成";
                case 2 -> "万象錬成モード: 修復錬成";
                default -> "万象錬成モード: 破壊錬成";
            };
        }
        if (blade == BladeType.PE_KLEIN_OMEGA) {
            state.omegaEmcTier = (state.omegaEmcTier + 1) % 4;
            long[] tiers = {65_536L, 262_144L, 1_048_576L, 4_194_304L};
            return "クラインΩ 出力階梯: 第" + (state.omegaEmcTier + 1) + "階梯 (" + tiers[state.omegaEmcTier] + " EMC)";
        }
        if (blade == BladeType.INF_ETERNITY) {
            state.activeLaw = state.activeLaw.next();
            return "無限法則切替: " + state.activeLaw.code() + " (" + state.activeLaw.description() + ")";
        }
        return "この刀には切替モードがありません（対象: アルケミア / クラインΩ / インフィニティ）";
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) { states.remove(event.getPlayer().getUniqueId()); }
    @EventHandler public void onWorld(PlayerChangedWorldEvent event) { states.remove(event.getPlayer().getUniqueId()); }
    public PlayerCombatState inspect(Player player) { return state(player); }
    public void clear() {
        states.clear();
        internalDamage.clear();
        animations.clear();
        emc.reset();
    }

    private void schedulePlungeLanding(Player player, BladeType blade) {
        final int[] ticks = {0};
        var task = new org.bukkit.scheduler.BukkitRunnable() {
            @Override public void run() {
                ticks[0]++;
                if (!player.isOnline() || player.isDead() || ticks[0] > 18) {
                    cancel();
                    return;
                }
                if (player.isOnGround()) {
                    animations.playPlungeImpact(player, blade, player.getLocation());
                    for (LivingEntity target : findTargets(player, null, 4.2, 360)) {
                        if (!canHit(player, target)) continue;
                        deal(player, target, blade.damage() * 0.85);
                        target.setVelocity(target.getVelocity().add(new Vector(0, 0.35, 0)));
                    }
                    cancel();
                }
            }
        };
        task.runTaskTimer(plugin, 2L, 1L);
    }

    private void applyBladeFlavor(Player player, LivingEntity target, BladeType blade, boolean isSpecial) {
        switch (blade.artStyle()) {
            case FROST -> target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, isSpecial ? 50 : 30, 0, true, false, false));
            case MECH_CHRONO -> target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, isSpecial ? 70 : 35, isSpecial ? 1 : 0, true, false, false));
            case FLAME, SOLAR, MECH_THERMAL -> target.setFireTicks(Math.max(target.getFireTicks(), isSpecial ? 65 : 35));
            case BLOOD -> { if (isSpecial) target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 40, 0, true, false, false)); }
            case VOID, AETHER -> {
                if (isSpecial) {
                    Vector pull = player.getLocation().toVector().subtract(target.getLocation().toVector()).setY(0);
                    if (pull.lengthSquared() > 1.5) target.setVelocity(target.getVelocity().add(pull.normalize().multiply(0.18)));
                }
            }
            case GALE, THUNDER, MECH_PLASMA, MECH_RAIL -> {
                if (isSpecial) player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 0, true, false, false));
            }
            case MECH_OVERDRIVE -> {
                if (isSpecial) player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, false));
            }
            case PE_ALCHEMICAL -> {
                if (isSpecial) {
                    ItemStack held = player.getInventory().getItemInMainHand();
                    if (items.type(held) == blade) {
                        int maxSouls = plugin.getConfig().getInt("souls.maximum", 100);
                        int nextSouls = Math.min(maxSouls, items.get(held, keys.souls()) + 2);
                        items.setCombatData(held, items.get(held, keys.kills()), items.get(held, keys.refine()), nextSouls);
                    }
                }
            }
            case PE_DARK_MATTER -> {
                if (isSpecial) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 50, 0, true, false, false));
                    pullToward(player, target, 0.25);
                }
            }
            case PE_RED_MATTER -> {
                target.setFireTicks(Math.max(target.getFireTicks(), isSpecial ? 70 : 40));
                if (isSpecial) target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 50, 0, true, false, false));
            }
            case PE_KLEIN_OMEGA -> {
                if (isSpecial) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0, true, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, false));
                }
            }
            case INF_VOID -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, isSpecial ? 60 : 30, 0, true, false, false));
                if (isSpecial) pullToward(player, target, 0.25);
            }
            case INF_SINGULARITY -> {
                if (isSpecial) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1, true, false, false));
                    pullToward(player, target, 0.35);
                }
            }
            case INF_MATRIX -> {
                if (isSpecial) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 70, 1, true, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, false));
                }
            }
            case INF_ETERNITY -> {
                if (isSpecial) {
                    pullToward(player, target, 0.30);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 70, 1, true, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false, false));
                }
            }
            default -> {}
        }
    }

    private LivingEntity raytraceTarget(Player player, double maxDist) {
        Location eye = player.getEyeLocation();
        var hit = player.getWorld().rayTraceEntities(eye, eye.getDirection().normalize(), maxDist, 0.75,
                e -> e instanceof LivingEntity living && living != player && canHit(player, living));
        return hit != null && hit.getHitEntity() instanceof LivingEntity living ? living : null;
    }

    private LivingEntity resolveLockedOrAimedTarget(Player player, double maxDist) {
        PlayerCombatState state = state(player);
        if (state.lockedTargetId != null) {
            Entity entity = Bukkit.getEntity(state.lockedTargetId);
            if (entity instanceof LivingEntity living && canHit(player, living)
                    && living.getLocation().distanceSquared(player.getLocation()) <= maxDist * maxDist) {
                return living;
            }
            state.lockedTargetId = null;
        }
        return raytraceTarget(player, maxDist);
    }

    private void pullToward(Player player, LivingEntity target, double strength) {
        Vector pull = player.getLocation().toVector().subtract(target.getLocation().toVector()).setY(0);
        if (pull.lengthSquared() > 1.5) target.setVelocity(target.getVelocity().add(pull.normalize().multiply(strength)));
    }

    private List<LivingEntity> findTargets(Player player, LivingEntity preferred, double maxRange, double arcDegrees) {
        List<LivingEntity> result = new ArrayList<>();
        if (preferred != null && canHit(player, preferred) && player.getLocation().distanceSquared(preferred.getLocation()) <= maxRange * maxRange) result.add(preferred);
        Vector look = player.getEyeLocation().getDirection().normalize();
        double threshold = arcDegrees >= 359 ? -1.0 : Math.cos(Math.toRadians(arcDegrees / 2.0));
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), maxRange, maxRange, maxRange)) {
            if (!(entity instanceof LivingEntity living) || living == player || result.contains(living) || !canHit(player, living)) continue;
            Vector toward = living.getEyeLocation().toVector().subtract(player.getEyeLocation().toVector());
            if (toward.lengthSquared() == 0 || toward.normalize().dot(look) < threshold) continue;
            result.add(living);
        }
        result.sort(Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(player.getLocation())));
        return result.size() > maxTargets ? new ArrayList<>(result.subList(0, maxTargets)) : result;
    }

    private boolean canHit(Player attacker, LivingEntity target) {
        if (!target.isValid() || target.isDead() || isProtectedNpc(target)) return false;
        if (target instanceof Player playerTarget) {
            if (!pvp || playerTarget.getGameMode() == GameMode.CREATIVE || playerTarget.getGameMode() == GameMode.SPECTATOR) return false;
        }
        return target.getWorld() == attacker.getWorld();
    }

    private boolean isProtectedNpc(LivingEntity entity) {
        if (entity.hasMetadata("NPC") || entity.hasMetadata("shopkeeper")) return true;
        for (String tag : entity.getScoreboardTags()) {
            String lower = tag.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("npc") || lower.contains("shopkeeper") || lower.contains("citizens")) return true;
        }
        return false;
    }

    private boolean isBoss(LivingEntity entity) {
        for (String tag : entity.getScoreboardTags()) {
            String lower = tag.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("boss") || lower.contains("mythicmob")) return true;
        }
        return entity.getPersistentDataContainer().getKeys().stream().anyMatch(key -> key.getKey().toLowerCase(java.util.Locale.ROOT).contains("boss"));
    }

    private void deal(Player player, LivingEntity target, double amount) {
        internalDamage.add(target.getUniqueId());
        try { target.damage(Math.max(0, amount), player); }
        finally { internalDamage.remove(target.getUniqueId()); }
    }

    private void applyKnockback(Player player, LivingEntity target, int step, boolean air, boolean plunge) {
        Vector away = target.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
        if (away.lengthSquared() > 0) away.normalize().multiply(step == 4 ? 0.58 : 0.18);
        if (plunge) away.setY(-0.35);
        else if (air) away.setY(0.28);
        else if (step == 3) away.setY(0.48);
        target.setVelocity(target.getVelocity().add(away));
    }

    private void reflect(Player player, Entity source) {
        if (!(source instanceof Projectile projectile)) return;
        ProjectileSource shooter = projectile.getShooter();
        projectile.setShooter(player);
        projectile.setVelocity(projectile.getVelocity().multiply(-1.25));
        if (projectile instanceof AbstractArrow arrow) arrow.setCritical(true);
        if (shooter instanceof LivingEntity living) projectile.setRotation(living.getYaw(), living.getPitch());
    }

    private void addRank(Player player, PlayerCombatState state, int points) {
        state.rankScore = CombatMath.clampedRankScore(state.rankScore + points);
        state.lastRankGainTick = tick();
        player.getPersistentDataContainer().set(keys.rankScore(), PersistentDataType.INTEGER, state.rankScore);
        player.getPersistentDataContainer().set(keys.lastRankUpdate(), PersistentDataType.LONG, System.currentTimeMillis());
    }

    private void damageBlade(Player player, int amount) {
        ItemStack stack = player.getInventory().getItemInMainHand();
        if (items.isBroken(stack)) return;
        if (!(stack.getItemMeta() instanceof org.bukkit.inventory.meta.Damageable damageable)) return;
        int next = damageable.getDamage() + amount;
        if (next >= damageable.getMaxDamage()) {
            damageable.setDamage(Math.max(0, damageable.getMaxDamage() - 1));
            stack.setItemMeta(damageable);
            items.setBroken(stack, true);
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1, 1);
            player.sendActionBar(Component.text("刀が破損しました！金床で耀魂素材と合成して修復できます", NamedTextColor.DARK_RED));
            return;
        }
        damageable.setDamage(next);
        stack.setItemMeta(damageable);
    }
}
