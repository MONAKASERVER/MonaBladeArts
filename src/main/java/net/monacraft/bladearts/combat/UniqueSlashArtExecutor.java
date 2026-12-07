package net.monacraft.bladearts.combat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.item.BladeType;
import net.monacraft.bladearts.slimefun.BladeEnergyService;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Executes all 32 unique original Slash Arts (SA) — one bespoke combat technique per blade.
 * Respects target caps, boss CC resistance, and safe entity lifecycles.
 */
public final class UniqueSlashArtExecutor {
    public interface DamageBridge {
        void deal(Player player, LivingEntity target, double amount);
        boolean canHit(Player player, LivingEntity target);
        boolean isBoss(LivingEntity target);
        List<LivingEntity> findTargets(Player player, double maxRange, double arcDegrees);
        LivingEntity resolveTarget(Player player, double maxRange);
    }

    private final MonaBladeArtsPlugin plugin;
    private final BladeAnimationEngine animations;
    private final UniqueSpecialEffectService se;
    private final ProjectEEmcService emc;

    public UniqueSlashArtExecutor(
            MonaBladeArtsPlugin plugin,
            BladeAnimationEngine animations,
            UniqueSpecialEffectService se,
            ProjectEEmcService emc
    ) {
        this.plugin = plugin;
        this.animations = animations;
        this.se = se;
        this.emc = emc;
    }

    public void execute(
            Player player,
            BladeType blade,
            ItemStack held,
            PlayerCombatState state,
            double scale,
            DamageBridge bridge
    ) {
        double base = blade.damage() * scale;
        World world = player.getWorld();

        switch (blade.slashArt()) {
            // ================= I. 18 CORE BLADES =================
            case MUSHIN_SANREN -> {
                for (int i = 0; i < 3; i++) {
                    final int hit = i;
                    later(i * 3L, () -> {
                        if (!player.isOnline()) return;
                        animations.playSlash(player, blade, held, hit + 1, false, false, false, true);
                        for (LivingEntity t : bridge.findTargets(player, 4.8, 100)) {
                            bridge.deal(player, t, base * 0.85);
                        }
                    });
                }
            }
            case CHIKURIN_ZANKYO -> {
                Location snap = player.getLocation().clone();
                animations.playSlash(player, blade, held, 4, true, false, false, true);
                for (int i = 1; i <= 2; i++) {
                    later(i * 6L, () -> {
                        if (!player.isOnline()) return;
                        world.spawnParticle(Particle.CLOUD, snap.clone().add(0, 1, 0), 8, 0.5, 0.4, 0.5, 0.02);
                        animations.playSlash(player, blade, held, 2, false, false, false, true);
                        for (LivingEntity t : bridge.findTargets(player, 5.2, 130)) {
                            bridge.deal(player, t, base * 0.95);
                        }
                    });
                }
            }
            case SHIRATSUYU_SHUNPO -> {
                LivingEntity target = bridge.resolveTarget(player, 14.0);
                if (target != null) {
                    Vector behind = target.getLocation().getDirection().setY(0);
                    if (behind.lengthSquared() < 0.01) behind = player.getLocation().getDirection().setY(0);
                    Location dest = target.getLocation().subtract(behind.normalize().multiply(1.6));
                    dest.setDirection(target.getLocation().toVector().subtract(dest.toVector()));
                    if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable()) {
                        player.teleport(dest);
                    }
                    world.playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.7f);
                    animations.playSlash(player, blade, held, 4, true, false, false, true);
                    bridge.deal(player, target, base * 2.2);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false, false));
                } else {
                    animations.playDriveWave(player, blade, false, loc -> hitNearby(player, loc, 2.2, base * 1.4, bridge));
                }
            }
            case GYOKO_ICHIMONJI -> {
                double rankMult = 1.0 + CombatRank.fromScore(state.rankScore).ordinal() * 0.15;
                Set<UUID> seen = new HashSet<>();
                animations.playDriveWave(player, blade, false, loc -> {
                    for (Entity e : world.getNearbyEntities(loc, 2.4, 1.8, 2.4)) {
                        if (e instanceof LivingEntity t && t != player && bridge.canHit(player, t) && seen.add(t.getUniqueId())) {
                            bridge.deal(player, t, base * 1.75 * rankMult);
                        }
                    }
                });
            }
            case ONTETSU_SHINSHOKU -> {
                animations.playSlash(player, blade, held, 4, false, false, false, true);
                for (LivingEntity t : bridge.findTargets(player, 6.5, 160)) {
                    state.armorBreak.merge(t.getUniqueId(), 4, Integer::sum);
                    t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 1, true, false, false));
                    bridge.deal(player, t, base * 1.45);
                }
            }
            case SENZAKURA_SANGE -> {
                LivingEntity focus = bridge.resolveTarget(player, 14.0);
                Location center = focus != null ? focus.getLocation().add(0, 1, 0) : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(6));
                for (int i = 0; i < 8; i++) {
                    double a = (Math.PI * 2 * i) / 8.0;
                    Location petal = center.clone().add(Math.cos(a) * 2.6, 0.4, Math.sin(a) * 2.6);
                    world.spawnParticle(Particle.CHERRY_LEAVES, petal, 8, 0.2, 0.2, 0.2, 0.03);
                }
                later(16L, () -> {
                    world.spawnParticle(Particle.CHERRY_LEAVES, center, 40, 1.8, 1.0, 1.8, 0.08);
                    animations.playSpecialSlashWave(center, blade, 4);
                    hitNearby(player, center, 4.2, base * 2.35, bridge);
                });
            }
            case KOSHIN_HARETSU -> {
                double crystalBonus = 1.0 + state.rubyCrystals * 0.12;
                state.rubyCrystals = 0;
                for (LivingEntity t : bridge.findTargets(player, 7.5, 150)) {
                    state.rubyEmbedded.add(t.getUniqueId());
                    bridge.deal(player, t, base * 1.5 * crystalBonus);
                    world.spawnParticle(Particle.CRIT, t.getLocation().add(0, 1, 0), 10, 0.3, 0.4, 0.3, 0.1);
                }
            }
            case GEKKYO_HENJIN -> {
                state.lunarCounterUntilTick = Bukkit.getCurrentTick() + 50;
                player.sendActionBar(Component.text("✦ 月鏡返刃：迎撃態勢 (2.5秒)", NamedTextColor.AQUA));
                animations.playJustGuard(player, blade);
                animations.playDriveWave(player, blade, false, loc -> hitNearby(player, loc, 2.0, base * 0.9, bridge));
            }
            case KYUBI_KITSUNEBI -> {
                List<LivingEntity> targets = bridge.findTargets(player, 16.0, 360);
                for (int i = 0; i < 9; i++) {
                    final int idx = i;
                    later(i * 2L, () -> {
                        if (!player.isOnline()) return;
                        LivingEntity t = targets.isEmpty() ? null : targets.get(idx % targets.size());
                        Location start = player.getEyeLocation().add(Math.cos(idx * 0.7) * 1.4, 0.6, Math.sin(idx * 0.7) * 1.4);
                        Location end = (t != null && t.isValid() && !t.isDead()) ? t.getLocation().add(0, 1, 0) : start.clone().add(player.getEyeLocation().getDirection().multiply(12));
                        animations.playSummonedSword(player, blade, held, start, end, t != null);
                        if (t != null && t.isValid() && !t.isDead() && bridge.canHit(player, t)) {
                            bridge.deal(player, t, base * 0.48);
                        }
                    });
                }
            }
            case HYAKKI_YAKO -> {
                LivingEntity focus = bridge.resolveTarget(player, 14.0);
                Location c = focus != null ? focus.getLocation().add(0, 1, 0) : player.getLocation().add(player.getLocation().getDirection().multiply(5));
                for (int i = 0; i < 4; i++) {
                    final int clone = i;
                    later(i * 3L, () -> {
                        animations.playSpecialSlashWave(c, blade, clone);
                        hitNearby(player, c, 3.8, base * 0.72, bridge);
                    });
                }
                state.stealthEmpoweredUntilTick = Bukkit.getCurrentTick() + 60;
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 40, 0, true, false, false));
            }
            case ZETSUREI_HYOKA -> {
                Location c = player.getLocation();
                for (int tick = 0; tick < 3; tick++) {
                    later(tick * 10L, () -> {
                        world.spawnParticle(Particle.SNOWFLAKE, c.clone().add(0, 0.5, 0), 30, 3.5, 0.6, 3.5, 0.03);
                        for (LivingEntity t : bridge.findTargets(player, 7.5, 360)) {
                            t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, bridge.isBoss(t) ? 30 : 70, bridge.isBoss(t) ? 1 : 4, true, false, false));
                            bridge.deal(player, t, base * 0.45);
                        }
                    });
                }
                later(36L, () -> {
                    world.playSound(c, Sound.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.2f, 1.3f);
                    for (LivingEntity t : bridge.findTargets(player, 7.5, 360)) {
                        bridge.deal(player, t, base * 1.45);
                    }
                });
            }
            case TENSHO_FUGOKU -> {
                List<LivingEntity> targets = bridge.findTargets(player, 8.0, 360);
                for (LivingEntity t : targets) {
                    t.setVelocity(new Vector(0, bridge.isBoss(t) ? 0.45 : 0.95, 0));
                }
                for (int wave = 1; wave <= 4; wave++) {
                    final int w = wave;
                    later(wave * 4L, () -> {
                        for (LivingEntity t : targets) {
                            if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) continue;
                            animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, w);
                            bridge.deal(player, t, base * 0.58);
                        }
                    });
                }
            }
            case RAIJIN_NANARENSEN -> {
                List<LivingEntity> targets = bridge.findTargets(player, 14.0, 360);
                int strikes = Math.min(7, Math.max(1, targets.size() * 2));
                for (int i = 0; i < strikes; i++) {
                    final int idx = i;
                    later(i * 2L, () -> {
                        if (!player.isOnline() || targets.isEmpty()) return;
                        LivingEntity t = targets.get(idx % targets.size());
                        if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) return;
                        world.spawnParticle(Particle.ELECTRIC_SPARK, t.getLocation().add(0, 1, 0), 14, 0.4, 0.5, 0.4, 0.1);
                        world.playSound(t.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.4f, 1.8f);
                        bridge.deal(player, t, base * 0.52);
                    });
                }
            }
            case KAKUSHAKU_RENGOKU -> {
                Location origin = player.getLocation();
                Vector dir = origin.getDirection().setY(0).normalize();
                for (int i = 1; i <= 6; i++) {
                    Location pt = origin.clone().add(dir.clone().multiply(i * 1.8)).add(0, 0.2, 0);
                    world.spawnParticle(Particle.FLAME, pt, 12, 0.3, 0.2, 0.3, 0.04);
                }
                later(24L, () -> {
                    world.playSound(origin, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.9f, 1.1f);
                    for (int i = 1; i <= 6; i++) {
                        Location pt = origin.clone().add(dir.clone().multiply(i * 1.8)).add(0, 0.8, 0);
                        world.spawnParticle(Particle.FLAME, pt, 20, 0.7, 1.0, 0.7, 0.08);
                        hitNearby(player, pt, 2.5, base * 1.8, bridge);
                    }
                });
            }
            case KETSUGETSU_SOSO -> {
                List<LivingEntity> marked = bridge.findTargets(player, 10.0, 360);
                for (LivingEntity t : marked) {
                    state.bloodMoonRecorded.put(t.getUniqueId(), base * 0.8);
                    animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, 1);
                }
                later(70L, () -> {
                    for (LivingEntity t : marked) {
                        Double rec = state.bloodMoonRecorded.remove(t.getUniqueId());
                        if (rec != null && t.isValid() && !t.isDead() && bridge.canHit(player, t)) {
                            animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, 4);
                            bridge.deal(player, t, rec * 0.55 + base * 0.9);
                        }
                    }
                });
            }
            case AMATERASU_OKAGURA -> {
                Location sun = player.getLocation().add(0, 6.5, 0);
                for (int w = 0; w < 4; w++) {
                    final int pass = w;
                    later(w * 8L, () -> {
                        world.spawnParticle(Particle.FLAME, sun, 24, 0.9, 0.9, 0.9, 0.04);
                        world.spawnParticle(Particle.END_ROD, sun, 14, 0.7, 0.7, 0.7, 0.06);
                        for (LivingEntity t : bridge.findTargets(player, 12.0, 360)) {
                            bridge.deal(player, t, base * (pass == 3 ? 1.55 : 0.45));
                            t.setFireTicks(80);
                        }
                        if (pass == 3) world.spawnParticle(Particle.FLASH, sun, 2);
                    });
                }
            }
            case SEISHOKU_DANKAI -> {
                Location c = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(6.0));
                List<LivingEntity> pulled = new ArrayList<>();
                for (Entity e : world.getNearbyEntities(c, 9.0, 6.0, 9.0)) {
                    if (e instanceof LivingEntity t && t != player && bridge.canHit(player, t)) {
                        pulled.add(t);
                        Vector pull = c.toVector().subtract(t.getLocation().toVector());
                        if (pull.lengthSquared() > 0.5) t.setVelocity(pull.normalize().multiply(0.75));
                    }
                }
                animations.playSpecialOrbit(player, blade, held);
                later(16L, () -> {
                    animations.playSpecialSlashWave(c, blade, 4);
                    for (LivingEntity t : pulled) {
                        if (t.isValid() && !t.isDead() && bridge.canHit(player, t)) bridge.deal(player, t, base * 2.4);
                    }
                });
            }
            case YAMATA_TENSEI -> {
                LivingEntity focus = bridge.resolveTarget(player, 18.0);
                Location zone = focus != null ? focus.getLocation() : player.getLocation().add(player.getLocation().getDirection().multiply(8));
                animations.playHeavyRainSwords(player, blade, held, zone, 8, impact -> hitNearby(player, impact, 3.0, base * 0.55, bridge));
                later(22L, () -> {
                    animations.playPlungeImpact(player, blade, zone);
                    hitNearby(player, zone, 6.0, base * 1.8, bridge);
                });
            }

            // ================= II. 6 SLIMEFUN MECHANICAL BLADES =================
            case RESONANCE_BREAKER -> {
                BladeEnergyService.consume(held, 300f);
                LivingEntity target = bridge.resolveTarget(player, 7.0);
                if (target != null) {
                    for (int i = 0; i < 12; i++) {
                        final int hit = i;
                        later(i, () -> {
                            if (!target.isValid() || target.isDead() || !bridge.canHit(player, target)) return;
                            state.armorBreak.merge(target.getUniqueId(), 1, Integer::sum);
                            world.spawnParticle(Particle.ELECTRIC_SPARK, target.getLocation().add(0, 1, 0), 4, 0.2, 0.3, 0.2, 0.05);
                            bridge.deal(player, target, base * (hit == 11 ? 1.45 : 0.22));
                        });
                    }
                } else {
                    animations.playSlash(player, blade, held, 4, false, false, false, true);
                }
            }
            case THERMAL_MELTDOWN -> {
                double heatBonus = 1.0 + (state.mechHeat / 100.0) * 0.5;
                for (int s = 0; s < 4; s++) {
                    later(s * 20L, () -> {
                        if (!player.isOnline()) return;
                        BladeEnergyService.consume(held, 200f);
                        state.mechHeat = Math.min(100.0, state.mechHeat + 12.0);
                        Location eye = player.getEyeLocation();
                        Vector dir = eye.getDirection().normalize();
                        for (double d = 1.0; d <= 16.0; d += 0.9) {
                            Location pt = eye.clone().add(dir.clone().multiply(d));
                            world.spawnParticle(Particle.FLAME, pt, 2, 0.1, 0.1, 0.1, 0.01);
                            hitNearby(player, pt, 1.5, base * 0.42 * heatBonus, bridge);
                        }
                    });
                }
            }
            case PARTICLE_ACCELERATOR -> {
                BladeEnergyService.consume(held, 900f);
                List<LivingEntity> targets = bridge.findTargets(player, 12.0, 360);
                int hitCount = Math.min(8, targets.size());
                for (int i = 0; i < 6; i++) {
                    final int idx = i;
                    later(i * 3L, () -> {
                        for (int k = 0; k < hitCount; k++) {
                            LivingEntity t = targets.get(k);
                            if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) continue;
                            world.spawnParticle(Particle.ELECTRIC_SPARK, t.getLocation().add(0, 1, 0), 8, 0.3, 0.4, 0.3, 0.08);
                            bridge.deal(player, t, base * 0.42);
                            if (se.isUnlocked(player, blade)) BladeEnergyService.recharge(held, 35f);
                        }
                    });
                }
            }
            case RAILBLADE_CANNON -> {
                boolean charged = BladeEnergyService.consume(held, 2400f);
                double railMult = charged ? 3.2 : 1.8;
                Location eye = player.getEyeLocation();
                Vector dir = eye.getDirection().normalize();
                world.playSound(eye, Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.85f, 1.5f);
                Set<UUID> pierced = new HashSet<>();
                for (double d = 1.5; d <= 64.0; d += 1.5) {
                    Location pt = eye.clone().add(dir.clone().multiply(d));
                    if (d % 4.5 == 0) world.spawnParticle(Particle.SONIC_BOOM, pt, 1);
                    else world.spawnParticle(Particle.END_ROD, pt, 2, 0.05, 0.05, 0.05, 0);
                    for (Entity e : world.getNearbyEntities(pt, 1.6, 1.6, 1.6)) {
                        if (e instanceof LivingEntity t && t != player && bridge.canHit(player, t) && pierced.add(t.getUniqueId())) {
                            bridge.deal(player, t, base * railMult);
                        }
                    }
                }
            }
            case CHRONO_PARTITION -> {
                BladeEnergyService.consume(held, 3200f);
                Location center = player.getLocation();
                List<LivingEntity> frozen = new ArrayList<>();
                for (Entity e : world.getNearbyEntities(center, 12.0, 8.0, 12.0)) {
                    if (e instanceof LivingEntity t && t != player && bridge.canHit(player, t)) {
                        frozen.add(t);
                        t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, bridge.isBoss(t) ? 45 : 100, bridge.isBoss(t) ? 1 : 5, true, false, false));
                    }
                }
                world.spawnParticle(Particle.SCULK_CHARGE_POP, center.clone().add(0, 1, 0), 35, 4.0, 1.2, 4.0, 0.04);
                for (int w = 0; w < 4; w++) {
                    final int pass = w;
                    later(20L + w * 20L, () -> {
                        for (LivingEntity t : frozen) {
                            if (t.isValid() && !t.isDead() && bridge.canHit(player, t)) {
                                animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, pass);
                                bridge.deal(player, t, base * (pass == 3 ? 1.55 : 0.55));
                            }
                        }
                    });
                }
            }
            case ZERO_SYSTEM -> {
                BladeEnergyService.consume(held, 3000f);
                player.sendActionBar(Component.text("[ZERO SYSTEM] 殲滅機構・展開完了 (8ユニット自律稼働)", NamedTextColor.AQUA));
                animations.playSpecialOrbit(player, blade, held);
                for (int sec = 0; sec < 10; sec++) {
                    later(sec * 20L, () -> {
                        if (!player.isOnline() || player.isDead()) return;
                        BladeEnergyService.consume(held, 400f);
                        List<LivingEntity> targets = bridge.findTargets(player, 24.0, 360);
                        int limit = Math.min(4, targets.size());
                        for (int i = 0; i < limit; i++) {
                            LivingEntity t = targets.get(i);
                            if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) continue;
                            animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, i % 4);
                            bridge.deal(player, t, base * 0.55);
                        }
                    });
                }
            }

            // ================= III. 4 MONAPROJECTE EMC BLADES =================
            case UNIVERSAL_TRANSMUTATION -> {
                switch (state.alchemicalMode) {
                    case 1 -> { // 防御錬成
                        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 2, true, false, false));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 120, 0, true, false, false));
                        player.sendActionBar(Component.text("✦ 万象錬成【防御錬成】：吸収障壁を展開", NamedTextColor.GOLD));
                    }
                    case 2 -> { // 修復錬成
                        double maxHp = player.getAttribute(Attribute.MAX_HEALTH) != null ? player.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
                        player.setHealth(Math.min(maxHp, player.getHealth() + 8.0));
                        if (held.getItemMeta() instanceof Damageable d) {
                            d.setDamage(Math.max(0, d.getDamage() - 300));
                            held.setItemMeta(d);
                        }
                        player.sendActionBar(Component.text("✦ 万象錬成【修復錬成】：体力＆耐久を復元", NamedTextColor.GREEN));
                    }
                    default -> { // 破壊錬成
                        animations.playSpecialOrbit(player, blade, held);
                        for (LivingEntity t : bridge.findTargets(player, 9.0, 180)) {
                            animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, 4);
                            bridge.deal(player, t, base * 2.1);
                        }
                    }
                }
            }
            case DARK_MATTER_COLLAPSE -> {
                Location sphere = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(7.0));
                for (int w = 0; w < 4; w++) {
                    final int pass = w;
                    later(w * 6L, () -> {
                        world.spawnParticle(Particle.PORTAL, sphere, 30, 1.5, 1.5, 1.5, 0.2);
                        for (Entity e : world.getNearbyEntities(sphere, 10.0, 8.0, 10.0)) {
                            if (e instanceof LivingEntity t && t != player && bridge.canHit(player, t)) {
                                Vector pull = sphere.toVector().subtract(t.getLocation().toVector());
                                if (pull.lengthSquared() > 0.5) t.setVelocity(pull.normalize().multiply(0.55));
                                bridge.deal(player, t, base * (pass == 3 ? 1.7 : 0.48));
                            }
                        }
                    });
                }
            }
            case CRIMSON_CHAIN_REACTION -> {
                animations.playSpecialOrbit(player, blade, held);
                for (LivingEntity t : bridge.findTargets(player, 10.0, 360)) {
                    if (state.crimsonCores.size() < 12) state.crimsonCores.add(t.getUniqueId());
                    t.setFireTicks(100);
                    bridge.deal(player, t, base * 1.9);
                    animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, 2);
                }
            }
            case OMEGA_TRANSMUTATION -> {
                long[] tiers = {65_536L, 262_144L, 1_048_576L, 4_194_304L};
                double[] radii = {12.0, 18.0, 24.0, 32.0};
                double[] mults = {1.8, 2.6, 3.6, 5.0};
                int tier = Math.max(0, Math.min(3, state.omegaEmcTier));
                long extraCost = tiers[tier];
                boolean paid = emc.consume(player, extraCost, "bladearts:omega_tier_" + tier);
                if (paid) state.emcSpentTotal += extraCost;
                double radius = paid ? radii[tier] : 10.0;
                double mult = paid ? mults[tier] : 1.5;
                player.sendActionBar(Component.text("✦ 万物再構成 [第" + (tier + 1) + "階梯" + (paid ? " -" + extraCost + " EMC" : "・通常") + "]", NamedTextColor.GOLD));
                animations.playSpecialOrbit(player, blade, held);
                List<LivingEntity> targets = bridge.findTargets(player, radius, 360);
                for (int w = 0; w < 5; w++) {
                    final int pass = w;
                    later(w * 4L, () -> {
                        for (LivingEntity t : targets) {
                            if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) continue;
                            animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, pass);
                            bridge.deal(player, t, base * mult * (pass == 4 ? 0.55 : 0.25));
                        }
                    });
                }
            }

            // ================= IV. 4 INFINITYEXPANSION BLADES =================
            case ABYSS_DOMAIN -> {
                state.abyssDomainUntilTick = Bukkit.getCurrentTick() + 160;
                player.sendActionBar(Component.text("✦ 深淵展開・虚無葬界 (8秒間空間伝播＋6幻影剣)", NamedTextColor.LIGHT_PURPLE));
                animations.playSpecialOrbit(player, blade, held);
                List<LivingEntity> targets = bridge.findTargets(player, 20.0, 360);
                for (int i = 0; i < 6; i++) {
                    final int idx = i;
                    later(i * 4L, () -> {
                        if (targets.isEmpty() || !player.isOnline()) return;
                        LivingEntity t = targets.get(idx % targets.size());
                        if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) return;
                        animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, idx % 5);
                        bridge.deal(player, t, base * 0.85);
                        se.applyErosion(t, state, 25, blade, (e, d) -> bridge.deal(player, e, d));
                    });
                }
            }
            case EVENT_HORIZON -> {
                double massBonus = 1.0 + (state.singularityMass / 100.0) * 0.65;
                double radius = 16.0 + (state.singularityMass / 100.0) * 8.0;
                state.singularityMass = 0;
                Location center = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(9.0));
                for (int stage = 0; stage < 3; stage++) {
                    final int st = stage;
                    later(stage * 14L, () -> {
                        world.spawnParticle(Particle.PORTAL, center, 40, 2.5, 2.5, 2.5, 0.3);
                        for (Entity e : world.getNearbyEntities(center, radius, 12.0, radius)) {
                            if (!(e instanceof LivingEntity t) || t == player || !bridge.canHit(player, t)) continue;
                            if (st < 2) {
                                Vector pull = center.toVector().subtract(t.getLocation().toVector());
                                if (pull.lengthSquared() > 1.0) t.setVelocity(pull.normalize().multiply(0.8));
                                bridge.deal(player, t, base * 0.65 * massBonus);
                            } else {
                                animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, 4);
                                bridge.deal(player, t, base * 2.1 * massBonus);
                            }
                        }
                    });
                }
            }
            case INFINITE_MATRIX -> {
                List<LivingEntity> targets = bridge.findTargets(player, 22.0, 360);
                player.sendActionBar(Component.text("[MATRIX OS] 並列殲滅機構、展開完了 (" + targets.size() + "体解析)", NamedTextColor.AQUA));
                animations.playSpecialOrbit(player, blade, held);
                for (LivingEntity t : targets) {
                    double maxHp = t.getAttribute(Attribute.MAX_HEALTH) != null ? t.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
                    double adaptive = maxHp >= 80 ? 2.4 : (targets.size() >= 4 ? 1.85 : 2.1);
                    state.armorBreak.merge(t.getUniqueId(), 5, Integer::sum);
                    animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, 4);
                    bridge.deal(player, t, base * adaptive);
                }
            }
            case INFINITY_END_OF_ALL_THINGS -> {
                player.sendActionBar(Component.text("✦ 無限終焉・世界裁断 [" + state.activeLaw.code() + "] ✦", NamedTextColor.LIGHT_PURPLE));
                animations.playSuperSaOrbit(player, blade, held);
                List<LivingEntity> targets = bridge.findTargets(player, 32.0, 360);
                // 5-stage cosmic execution
                for (int stage = 0; stage < 5; stage++) {
                    final int st = stage;
                    later(stage * 6L, () -> {
                        if (!player.isOnline()) return;
                        for (LivingEntity t : targets) {
                            if (!t.isValid() || t.isDead() || !bridge.canHit(player, t)) continue;
                            if (st == 3) {
                                t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 80, 1, true, false, false));
                                t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, bridge.isBoss(t) ? 35 : 80, 2, true, false, false));
                            }
                            animations.playSpecialSlashWave(t.getLocation().add(0, 1, 0), blade, st);
                            bridge.deal(player, t, base * (st == 4 ? 1.85 : 0.45));
                        }
                    });
                }
            }
        }
    }

    private void hitNearby(Player player, Location center, double radius, double damage, DamageBridge bridge) {
        World world = center.getWorld();
        if (world == null) return;
        for (Entity e : world.getNearbyEntities(center, radius, radius, radius)) {
            if (e instanceof LivingEntity t && t != player && bridge.canHit(player, t)) {
                bridge.deal(player, t, damage);
            }
        }
    }

    private void later(long ticks, Runnable task) {
        if (ticks <= 0) task.run();
        else plugin.getServer().getScheduler().runTaskLater(plugin, task, ticks);
    }
}
