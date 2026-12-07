package net.monacraft.bladearts.combat;

import net.monacraft.bladearts.item.InfinityLaw;
import org.bukkit.entity.EntityType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerCombatState {
    public int comboStep;
    public long lastAttackTick;
    public long lastActionTick;
    public long lastSummonedSwordTick;
    public long lastSpecialTick;
    public long lastSpiralTick;
    public long lastSuperSaTick;
    public long sneakStartedTick;
    public long lastJustGuardTick;
    public long lastJustGuardEmpoweredTick;
    public long lastDamagedTick;
    public long lunarCounterUntilTick;
    public long stealthEmpoweredUntilTick;
    public long lastFutureDodgeTick;
    public int rankScore;
    public long lastRankGainTick;
    public boolean drawn;
    public UUID lockedTargetId;

    // Blade-specific gauges & modes
    public double mechHeat;                 // 0..100 (%)
    public double mechInertia;              // 0..100 (%)
    public int rubyCrystals;                // 0..10 (血晶生成)
    public int thunderCharge;               // 0..100 (蓄雷機構)
    public double bloodLust;                // 0..100 (妖刀の渇望)
    public double singularityMass;          // 0..100 (質量蓄積)
    public double matterPredationBonus;     // 0..0.45 (物質捕食)
    public int alchemicalMode;              // 0=破壊, 1=防御, 2=修復 (万象錬成)
    public int omegaEmcTier;                // 0..3 (65k / 262k / 1M / 4M EMC)
    public InfinityLaw activeLaw = InfinityLaw.SPACE;
    public long abyssDomainUntilTick;
    public long lastCausalityDamageTick;
    public double lastCausalityDamage;
    public UUID lastHitTargetId;

    // Anti-exploit EMC refund tracking (recovered can never exceed spent)
    public long emcSpentTotal;
    public long emcRecoveredTotal;

    // Matrix Combat OS adaptive learning
    public final Map<EntityType, Integer> matrixAnalysis = new EnumMap<>(EntityType.class);

    // Bounded per-target combat marks
    public final Map<UUID, Integer> sakuraMarks = new HashMap<>();
    public final Map<UUID, Integer> frostBuild = new HashMap<>();
    public final Map<UUID, Integer> armorBreak = new HashMap<>();
    public final Map<UUID, Integer> erosion = new HashMap<>();
    public final Map<UUID, Integer> burnStacks = new HashMap<>();
    public final Set<UUID> rubyEmbedded = new HashSet<>();
    public final Set<UUID> crimsonCores = new HashSet<>();
    public final Map<UUID, Double> bloodMoonRecorded = new HashMap<>();
}
