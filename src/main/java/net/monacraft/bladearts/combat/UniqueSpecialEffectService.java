package net.monacraft.bladearts.combat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.monacraft.bladearts.BladeKeys;
import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.item.BladeItemFactory;
import net.monacraft.bladearts.item.BladeType;
import net.monacraft.bladearts.item.InfinityLaw;
import net.monacraft.bladearts.item.SpecialEffectType;
import net.monacraft.bladearts.slimefun.BladeEnergyService;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * Implements all 32 dedicated Special Effects (SE) and the 4 Infinity Unique Mechanics:
 *   - 深淵の眼 (Gaze Erosion for INF_VOID_EDGE)
 *   - 質量蓄積 (Mass Accumulation for INF_SINGULARITY)
 *   - 戦術演算コア (Matrix Combat OS adaptive learning for INF_MATRIX)
 *   - 無限法則選択 & 超越ランク EX/EX+/Ω/∞ (for INF_ETERNITY)
 */
public final class UniqueSpecialEffectService {
    private final MonaBladeArtsPlugin plugin;
    private final BladeItemFactory items;
    private final BladeKeys keys;
    private final BladeAnimationEngine animations;
    private final ProjectEEmcService emc;

    public UniqueSpecialEffectService(
            MonaBladeArtsPlugin plugin,
            BladeItemFactory items,
            BladeKeys keys,
            BladeAnimationEngine animations,
            ProjectEEmcService emc
    ) {
        this.plugin = plugin;
        this.items = items;
        this.keys = keys;
        this.animations = animations;
        this.emc = emc;
    }

    public boolean isUnlocked(Player player, BladeType blade) {
        return player.getLevel() >= blade.specialEffect().requiredLevel();
    }

    /**
     * Computes pre-hit damage multiplier contributed by the blade's dedicated SE & unique gauges.
     */
    public double preHitMultiplier(Player player, LivingEntity target, BladeType blade, ItemStack held, PlayerCombatState state, boolean air, boolean plunge) {
        double mult = 1.0;
        long now = Bukkit.getCurrentTick();
        boolean unlocked = isUnlocked(player, blade);
        UUID tid = target.getUniqueId();

        // Accumulated armor break / erosion bonus
        int ab = state.armorBreak.getOrDefault(tid, 0);
        if (ab > 0) mult += Math.min(0.30, ab * 0.03);
        int ero = state.erosion.getOrDefault(tid, 0);
        if (ero >= 80) mult += 0.25;
        else if (ero >= 40) mult += 0.12;

        // Bamboo SE: 柔剛一体 (post just-guard strike boost)
        if (unlocked && blade.specialEffect() == SpecialEffectType.JUGO_ITTAI && now - state.lastJustGuardEmpoweredTick <= 50) {
            mult *= 1.45;
            state.lastJustGuardEmpoweredTick = 0;
        }
        // Black Fox SE: 妖影潜伏 (post-dodge stealth strike)
        if (unlocked && blade.specialEffect() == SpecialEffectType.YOEI_SENPUKU && now <= state.stealthEmpoweredUntilTick) {
            mult *= 1.50;
            state.stealthEmpoweredUntilTick = 0;
        }
        // Nameless SE: 開眼 (extra rank scaling)
        if (unlocked && blade.specialEffect() == SpecialEffectType.KAIGAN) {
            CombatRank rank = CombatRank.fromScore(state.rankScore);
            mult += rank.ordinal() * 0.04;
        }
        // Rusted SE: 朽ちぬ怨念 (lower durability = higher damage, up to +45%)
        if (unlocked && blade.specialEffect() == SpecialEffectType.KUCHINU_ONNEN && held.getItemMeta() instanceof Damageable d && d.getMaxDamage() > 0) {
            double missingRatio = (double) d.getDamage() / d.getMaxDamage();
            mult += Math.min(0.45, missingRatio * 0.50);
        }
        // Gale SE: 風神の脚 (plunge damage boost)
        if (unlocked && blade.specialEffect() == SpecialEffectType.FUJIN_NO_ASHI && plunge) {
            mult *= 1.35;
        }
        // Umbra SE: 妖刀の渇望 (bloodlust scaling)
        if (unlocked && blade.specialEffect() == SpecialEffectType.YOTO_NO_KATSUBO && state.bloodLust >= 50) {
            mult += (state.bloodLust / 100.0) * 0.30;
        }
        // Solar SE: 日輪神域 (bonus vs undead)
        if (unlocked && blade.specialEffect() == SpecialEffectType.NICHIRIN_SHINIKI && isUndead(target.getType())) {
            mult *= 1.35;
        }
        // Mech Thermal: heat boosts damage up to +25%
        if (blade == BladeType.MECH_THERMAL) {
            mult += Math.min(0.25, (state.mechHeat / 100.0) * 0.25);
        }
        // Mech Overdrive SE: 超臨界機関 (SSS + >=80% charge)
        if (unlocked && blade.specialEffect() == SpecialEffectType.SUPERCRITICAL_ENGINE
                && CombatRank.fromScore(state.rankScore) == CombatRank.SSS
                && BladeEnergyService.currentCharge(held) >= blade.maxEnergyCharge() * 0.8f) {
            mult *= 1.35;
        }
        // Red Matter SE: 物質捕食 (temporary predation bonus)
        if (unlocked && blade.specialEffect() == SpecialEffectType.MATTER_PREDATION && state.matterPredationBonus > 0) {
            mult += state.matterPredationBonus;
            state.matterPredationBonus = Math.max(0, state.matterPredationBonus - 0.08);
        }
        // Matrix SE: 自己進化演算 (learned enemy type bonus up to +35%)
        if (unlocked && blade.specialEffect() == SpecialEffectType.SELF_EVOLVING_COMPUTATION) {
            int data = state.matrixAnalysis.getOrDefault(target.getType(), 0);
            mult += Math.min(0.35, data * 0.025);
        }
        // Infinity SE: 無限超越 (EX/EX+/Ω/∞ rank multiplier + active Law bonuses)
        if (unlocked && blade.specialEffect() == SpecialEffectType.INFINITE_TRANSCENDENCE) {
            TranscendentRank tr = TranscendentRank.fromScore(state.rankScore);
            if (tr != TranscendentRank.NONE) mult *= tr.multiplier();
            if (state.activeLaw == InfinityLaw.ENERGY || state.activeLaw == InfinityLaw.VOID || state.activeLaw == InfinityLaw.INFINITY) {
                mult *= 1.18;
            }
        }
        return mult;
    }

    /**
     * Triggers on-hit Special Effects, stacks, unique mechanics, and level-deficit backfires.
     */
    public void onHit(
            Player player,
            LivingEntity target,
            BladeType blade,
            ItemStack held,
            PlayerCombatState state,
            double dealtDamage,
            boolean isBoss,
            BiConsumer<LivingEntity, Double> extraDamage
    ) {
        UUID tid = target.getUniqueId();
        boolean unlocked = isUnlocked(player, blade);
        long now = Bukkit.getCurrentTick();

        // Record Blood Moon SA damage
        if (state.bloodMoonRecorded.containsKey(tid)) {
            state.bloodMoonRecorded.merge(tid, dealtDamage, Double::sum);
        }
        // Ruby SA: embedded crystal chain detonation on follow-up hit
        if (state.rubyEmbedded.remove(tid)) {
            target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 14, 0.5, 0.5, 0.5, 0.15);
            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.55f, 1.8f);
            extraDamage.accept(target, blade.damage() * 1.1);
        }
        // Abyss Domain spatial propagation
        if (blade == BladeType.INF_VOID_EDGE && now <= state.abyssDomainUntilTick) {
            int propagated = 0;
            for (Entity e : target.getWorld().getNearbyEntities(target.getLocation(), 8.0, 4.0, 8.0)) {
                if (propagated >= 3) break;
                if (e instanceof LivingEntity other && other != player && other != target && other.isValid() && !other.isDead()) {
                    extraDamage.accept(other, dealtDamage * 0.35);
                    other.getWorld().spawnParticle(Particle.PORTAL, other.getLocation().add(0, 1, 0), 6, 0.3, 0.4, 0.3, 0.05);
                    propagated++;
                }
            }
        }

        // Mechanical Blade heat generation
        if (blade.isSlimefunMech()) {
            state.mechHeat = Math.min(100.0, state.mechHeat + (blade == BladeType.MECH_OVERDRIVE ? 8.0 : 5.0));
        }

        // Backfire check when player level is below SE requirement for cursed/void blades
        if (!unlocked) {
            if (blade == BladeType.UMBRA || blade == BladeType.RUSTED || blade == BladeType.INF_VOID_EDGE) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 35, 0, true, false, false));
            } else if (blade == BladeType.VOID || blade == BladeType.INF_SINGULARITY) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 35, 0, true, false, false));
            }
            return;
        }

        switch (blade.specialEffect()) {
            case SHUREN_NO_KOKOROE -> {
                int max = plugin.getConfig().getInt("souls.maximum", 100);
                items.setCombatData(held, items.get(held, keys.kills()), items.get(held, keys.refine()), Math.min(max, items.get(held, keys.souls()) + 1));
            }
            case OKA_KOKUIN -> {
                int marks = state.sakuraMarks.merge(tid, 1, Integer::sum);
                if (marks >= 5) {
                    state.sakuraMarks.remove(tid);
                    target.getWorld().spawnParticle(Particle.CHERRY_LEAVES, target.getLocation().add(0, 1, 0), 18, 0.6, 0.6, 0.6, 0.05);
                    target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.9f, 1.7f);
                    extraDamage.accept(target, blade.damage() * 1.25);
                }
            }
            case EIKYU_TODO -> {
                int frost = Math.min(100, state.frostBuild.getOrDefault(tid, 0) + (isBoss ? 15 : 30));
                state.frostBuild.put(tid, frost);
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, isBoss ? 25 : 45, 0, true, false, false));
                if (frost >= 100) {
                    state.frostBuild.remove(tid);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, isBoss ? 30 : 70, isBoss ? 1 : 4, true, false, false));
                    target.getWorld().spawnParticle(Particle.SNOWFLAKE, target.getLocation().add(0, 1, 0), 16, 0.4, 0.6, 0.4, 0.04);
                }
            }
            case CHIKURAI_KIKO -> {
                state.thunderCharge = Math.min(100, state.thunderCharge + 25);
                if (state.thunderCharge >= 100) {
                    state.thunderCharge = 0;
                    int chained = 0;
                    for (Entity e : target.getWorld().getNearbyEntities(target.getLocation(), 6.5, 4.0, 6.5)) {
                        if (chained >= 4) break;
                        if (e instanceof LivingEntity other && other != player && other != target && other.isValid() && !other.isDead()) {
                            extraDamage.accept(other, blade.damage() * 0.75);
                            other.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, other.getLocation().add(0, 1, 0), 10, 0.3, 0.4, 0.3, 0.08);
                            chained++;
                        }
                    }
                    target.getWorld().playSound(target.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.45f, 1.75f);
                }
            }
            case FUMETSU_GOKA -> {
                int burn = Math.min(5, state.burnStacks.merge(tid, 1, Integer::sum));
                target.setFireTicks(Math.max(target.getFireTicks(), 40 + burn * 25));
                if (burn >= 3) extraDamage.accept(target, burn * 1.2);
            }
            case YOTO_NO_KATSUBO -> {
                state.bloodLust = Math.min(100.0, state.bloodLust + 14.0);
                if (state.bloodLust >= 80.0) {
                    double maxHp = player.getAttribute(Attribute.MAX_HEALTH) != null ? player.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
                    player.setHealth(Math.min(maxHp, player.getHealth() + 1.0));
                }
            }
            case KYOMU_SHINSHOKU, MOLECULAR_VIBRO_EDGE -> {
                int ab = Math.min(8, state.armorBreak.merge(tid, 1, Integer::sum));
                if (ab >= 4) target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 6, 0.2, 0.2, 0.2, 0.1);
            }
            case TENJO_TENGE -> {
                if (CombatRank.fromScore(state.rankScore) == CombatRank.SSS) {
                    extraDamage.accept(target, blade.damage() * 0.45);
                    target.getWorld().spawnParticle(Particle.END_ROD, target.getLocation().add(0, 1, 0), 6, 0.2, 0.3, 0.2, 0.05);
                }
            }
            case HEAT_RECOVERY -> {
                double eff = state.mechHeat >= 85.0 ? 0.35 : 1.0;
                BladeEnergyService.recharge(held, (float) (14.0 * eff));
            }
            case INERTIA_ACCUMULATION -> {
                state.mechInertia = Math.min(100.0, state.mechInertia + 20.0);
                if (state.mechInertia >= 100.0) {
                    state.mechInertia = 0;
                    target.getWorld().spawnParticle(Particle.SONIC_BOOM, target.getLocation().add(0, 1, 0), 1);
                    extraDamage.accept(target, blade.damage() * 0.85);
                }
            }
            case EXISTENCE_EROSION -> applyErosion(target, state, isBoss ? 12 : 22, blade, extraDamage);
            case GRAVITY_DOMINION -> state.singularityMass = Math.min(100.0, state.singularityMass + 15.0);
            case SELF_EVOLVING_COMPUTATION -> {
                EntityType et = target.getType();
                int count = Math.min(15, state.matrixAnalysis.merge(et, 1, Integer::sum));
                if (count == 1) {
                    player.sendActionBar(Component.text("[MATRIX OS] 敵性個体を確認(" + et.name() + ")。戦闘演算を開始します", NamedTextColor.AQUA));
                } else if (count == 5 || count == 10) {
                    player.sendActionBar(Component.text("[MATRIX OS] 戦闘データを更新しました (適応度 " + (count * 6) + "%)", NamedTextColor.AQUA));
                }
            }
            case INFINITE_TRANSCENDENCE -> applyInfinityLawOnHit(player, target, blade, state, dealtDamage, isBoss, extraDamage);
            default -> {}
        }
    }

    private void applyInfinityLawOnHit(
            Player player, LivingEntity target, BladeType blade, PlayerCombatState state,
            double dealtDamage, boolean isBoss, BiConsumer<LivingEntity, Double> extraDamage
    ) {
        InfinityLaw law = state.activeLaw;
        boolean all = law == InfinityLaw.INFINITY;
        if (all || law == InfinityLaw.TIME) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, isBoss ? 25 : 55, 2, true, false, false));
        }
        if (all || law == InfinityLaw.GRAVITY) {
            Vector pull = player.getLocation().toVector().subtract(target.getLocation().toVector()).setY(0);
            if (pull.lengthSquared() > 1.5) target.setVelocity(target.getVelocity().add(pull.normalize().multiply(0.28)));
        }
        if (all || law == InfinityLaw.LIFE) {
            double maxHp = player.getAttribute(Attribute.MAX_HEALTH) != null ? player.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
            player.setHealth(Math.min(maxHp, player.getHealth() + 1.5));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 0, true, false, false));
        }
        if (all || law == InfinityLaw.VOID) {
            applyErosion(target, state, 18, blade, extraDamage);
        }
        if (all || law == InfinityLaw.CAUSALITY) {
            long now = Bukkit.getCurrentTick();
            if (state.lastCausalityDamage > 0 && now - state.lastCausalityDamageTick <= 40 && target.getUniqueId().equals(state.lastHitTargetId)) {
                double echo = state.lastCausalityDamage * 0.35;
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (target.isValid() && !target.isDead()) {
                        extraDamage.accept(target, echo);
                        target.getWorld().spawnParticle(Particle.END_ROD, target.getLocation().add(0, 1, 0), 8, 0.3, 0.3, 0.3, 0.05);
                    }
                }, 4L);
            }
            state.lastCausalityDamage = dealtDamage;
            state.lastCausalityDamageTick = now;
            state.lastHitTargetId = target.getUniqueId();
        }
    }

    public void applyErosion(LivingEntity target, PlayerCombatState state, int delta, BladeType blade, BiConsumer<LivingEntity, Double> extraDamage) {
        UUID tid = target.getUniqueId();
        int next = Math.min(100, state.erosion.getOrDefault(tid, 0) + delta);
        state.erosion.put(tid, next);
        if (next >= 20) target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 0, true, false, false));
        if (next >= 60) target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 50, 0, true, false, false));
        if (next >= 100) {
            state.erosion.remove(tid);
            target.getWorld().spawnParticle(Particle.PORTAL, target.getLocation().add(0, 1, 0), 24, 0.6, 0.8, 0.6, 0.15);
            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WITHER_BREAK_BLOCK, SoundCategory.PLAYERS, 0.7f, 1.5f);
            extraDamage.accept(target, blade.damage() * 1.4);
        }
    }

    /**
     * Handles on-kill Special Effects (Ruby crystals, Kitsune heal, Equivalent Cycle EMC refund, Red Matter detonation).
     */
    public void onKill(Player player, LivingEntity victim, BladeType blade, ItemStack held, PlayerCombatState state, BiConsumer<LivingEntity, Double> extraDamage) {
        UUID vid = victim.getUniqueId();
        state.sakuraMarks.remove(vid);
        state.frostBuild.remove(vid);
        state.armorBreak.remove(vid);
        state.erosion.remove(vid);
        state.burnStacks.remove(vid);
        state.bloodMoonRecorded.remove(vid);

        // Red Matter SA: 紅蓮物質連鎖反応 (explodes on death and spreads up to 3 nearby targets)
        if (state.crimsonCores.remove(vid)) {
            Location loc = victim.getLocation().add(0, 1, 0);
            loc.getWorld().spawnParticle(Particle.FLAME, loc, 20, 0.8, 0.6, 0.8, 0.08);
            loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.6f, 1.5f);
            int spread = 0;
            for (Entity e : loc.getWorld().getNearbyEntities(loc, 5.0, 3.0, 5.0)) {
                if (spread >= 3) break;
                if (e instanceof LivingEntity other && other != player && other != victim && other.isValid() && !other.isDead()) {
                    extraDamage.accept(other, blade.damage() * 1.25);
                    if (state.crimsonCores.size() < 12) state.crimsonCores.add(other.getUniqueId());
                    spread++;
                }
            }
        }

        if (!isUnlocked(player, blade)) return;
        switch (blade.specialEffect()) {
            case KESSHO_SEISEI -> state.rubyCrystals = Math.min(10, state.rubyCrystals + 1);
            case INARI_NO_ONCHO -> {
                double maxHp = player.getAttribute(Attribute.MAX_HEALTH) != null ? player.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
                player.setHealth(Math.min(maxHp, player.getHealth() + 2.0));
                int max = plugin.getConfig().getInt("souls.maximum", 100);
                items.setCombatData(held, items.get(held, keys.kills()), items.get(held, keys.refine()), Math.min(max, items.get(held, keys.souls()) + 5));
            }
            case EQUIVALENT_CYCLE -> {
                // Refund up to 35% of spent EMC, strictly capped so recovered never exceeds spent!
                long refundable = Math.max(0L, state.emcSpentTotal - state.emcRecoveredTotal);
                long gain = Math.min(refundable, blade.swingEmcCost() * 2L);
                if (gain > 0 && emc.credit(player, gain, "bladearts:equivalent_cycle")) {
                    state.emcRecoveredTotal += gain;
                }
            }
            case MATTER_PREDATION -> {
                double maxHp = victim.getAttribute(Attribute.MAX_HEALTH) != null ? victim.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
                state.matterPredationBonus = Math.min(0.45, state.matterPredationBonus + Math.min(0.18, maxHp / 200.0));
            }
            default -> {}
        }
    }

    /**
     * Handles defensive SEs when player takes damage:
     *   - 月鏡返刃 counter stance
     *   - 未来予測演算 (auto-dodge via Slimefun J)
     *   - 暗黒物質装甲 (damage reduction via EMC)
     * Returns modified damage (< 0 means completely cancelled/dodged).
     */
    public double onPlayerDamaged(Player player, Entity damager, BladeType blade, ItemStack held, PlayerCombatState state, double incomingDamage, BiConsumer<LivingEntity, Double> counterHit) {
        long now = Bukkit.getCurrentTick();
        state.lastDamagedTick = now;

        // White SA: 月鏡返刃 counter-slash stance
        if (blade == BladeType.WHITE && now <= state.lunarCounterUntilTick) {
            state.lunarCounterUntilTick = 0;
            player.getWorld().spawnParticle(Particle.FLASH, player.getEyeLocation(), 1);
            player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.2f, 2.0f);
            if (damager instanceof LivingEntity attacker && attacker.isValid()) {
                counterHit.accept(attacker, blade.damage() * 2.4 + incomingDamage);
            }
            player.sendActionBar(Component.text("✦ 月鏡返刃・反撃発動！", NamedTextColor.AQUA));
            return -1.0;
        }

        if (!isUnlocked(player, blade)) return incomingDamage;

        // Mech Chrono SE: 未来予測演算 (auto-dodge consuming 250 J, 5s internal CD)
        if (blade.specialEffect() == SpecialEffectType.FUTURE_PREDICTION
                && now - state.lastFutureDodgeTick >= 100
                && BladeEnergyService.consume(held, 250f)) {
            state.lastFutureDodgeTick = now;
            player.getWorld().spawnParticle(Particle.SCULK_CHARGE_POP, player.getLocation().add(0, 1, 0), 12, 0.4, 0.6, 0.4, 0.05);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.8f);
            player.sendActionBar(Component.text("⚡ 未来予測演算：自動回避 (-250 J)", NamedTextColor.AQUA));
            return -1.0;
        }

        // Dark Matter SE: 暗黒物質装甲 (reduces 40% damage by consuming EMC)
        if (blade.specialEffect() == SpecialEffectType.DARK_MATTER_ARMOR) {
            long cost = Math.max(128L, (long) (incomingDamage * 64L));
            if (emc.consume(player, cost, "bladearts:dark_matter_armor")) {
                state.emcSpentTotal += cost;
                player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation().add(0, 1, 0), 10, 0.4, 0.5, 0.4, 0.05);
                return incomingDamage * 0.60;
            }
        }
        return incomingDamage;
    }

    /**
     * 1-second passive tick for mechanical cooling, gaze erosion (深淵の眼), gravity projectile slow, solar sanctuary, and bloodlust decay.
     */
    public void tickPassive(Player player, BladeType blade, ItemStack held, PlayerCombatState state, BiConsumer<LivingEntity, Double> extraDamage) {
        long now = Bukkit.getCurrentTick();
        // Cool down mechanical heat & decay bloodlust out of combat
        if (state.mechHeat > 0) state.mechHeat = Math.max(0, state.mechHeat - 6.0);
        if (now - state.lastAttackTick > 80 && state.bloodLust > 0) state.bloodLust = Math.max(0, state.bloodLust - 8.0);

        if (!isUnlocked(player, blade)) return;

        // White SE: 月下無傷 (no damage for 8s -> brief absorption)
        if (blade.specialEffect() == SpecialEffectType.GEKKA_MUSHO && now - state.lastDamagedTick >= 160) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 60, 0, true, false, false));
        }
        // Solar SE: 日輪神域 (nearby allies get weakness/wither resistance)
        if (blade.specialEffect() == SpecialEffectType.NICHIRIN_SHINIKI) {
            for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), 8, 5, 8)) {
                if (e instanceof Player ally) {
                    ally.removePotionEffect(PotionEffectType.WEAKNESS);
                    ally.removePotionEffect(PotionEffectType.WITHER);
                }
            }
        }
        // Void Edge Unique Mechanic: 深淵の眼 (staring at enemy within 16m accumulates erosion)
        if (blade == BladeType.INF_VOID_EDGE) {
            var hit = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getEyeLocation().getDirection().normalize(), 16.0, 0.7,
                    e -> e instanceof LivingEntity l && l != player && l.isValid() && !l.isDead());
            if (hit != null && hit.getHitEntity() instanceof LivingEntity gazed) {
                applyErosion(gazed, state, 12, blade, extraDamage);
                gazed.getWorld().spawnParticle(Particle.PORTAL, gazed.getEyeLocation(), 4, 0.2, 0.2, 0.2, 0.02);
            }
        }
        // Singularity SE: 重力支配 (slows nearby enemy projectiles)
        if (blade == BladeType.INF_SINGULARITY) {
            for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), 7.0, 5.0, 7.0)) {
                if (e instanceof Projectile proj && !player.equals(proj.getShooter())) {
                    proj.setVelocity(proj.getVelocity().multiply(0.55));
                }
            }
        }
    }

    /**
     * Builds the ActionBar HUD tailored to Mechanical Blades, Infinity Blades, or Standard Ranks.
     */
    public Component buildHud(Player player, BladeType blade, ItemStack held, PlayerCombatState state) {
        CombatRank rank = CombatRank.fromScore(state.rankScore);
        if (blade.isSlimefunMech()) {
            float charge = BladeEnergyService.currentCharge(held);
            String mode = (rank == CombatRank.SSS && charge >= blade.maxEnergyCharge() * 0.8f) ? "OVERDRIVE" : (state.mechHeat >= 85 ? "OVERHEAT" : "ACTIVE");
            return Component.text("⚡" + (int) charge + "/" + (int) blade.maxEnergyCharge() + "J", NamedTextColor.AQUA)
                    .append(Component.text(" | 熱量 " + (int) state.mechHeat + "%", state.mechHeat >= 85 ? NamedTextColor.RED : NamedTextColor.GOLD))
                    .append(Component.text(" | " + mode, NamedTextColor.GREEN))
                    .append(Component.text(" | " + rank.label(), NamedTextColor.YELLOW));
        }
        if (blade == BladeType.INF_ETERNITY) {
            TranscendentRank tr = isUnlocked(player, blade) ? TranscendentRank.fromScore(state.rankScore) : TranscendentRank.NONE;
            String rankLabel = tr != TranscendentRank.NONE ? tr.label() : rank.label();
            return Component.text("✦ " + rankLabel + " (" + state.rankScore + "pt)", NamedTextColor.LIGHT_PURPLE)
                    .append(Component.text(" | " + state.activeLaw.code(), NamedTextColor.GOLD));
        }
        if (blade == BladeType.INF_MATRIX) {
            return Component.text("[MATRIX OS] 戦闘評価 " + rank.label(), NamedTextColor.AQUA)
                    .append(Component.text(" | ⚡" + (int) BladeEnergyService.currentCharge(held) + "J", NamedTextColor.YELLOW));
        }
        return Component.text("戦闘評価 " + rank.label(), rank.ordinal() >= CombatRank.S.ordinal() ? NamedTextColor.GOLD : NamedTextColor.AQUA)
                .append(Component.text("  " + state.rankScore + "pt", NamedTextColor.GRAY));
    }

    private boolean isUndead(EntityType type) {
        return switch (type) {
            case ZOMBIE, SKELETON, WITHER_SKELETON, WITHER, PHANTOM, DROWNED, HUSK, STRAY, ZOMBIFIED_PIGLIN, ZOGLIN, ZOMBIE_VILLAGER, BOGGED -> true;
            default -> false;
        };
    }
}
