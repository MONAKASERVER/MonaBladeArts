package net.monacraft.bladearts;

import org.bukkit.NamespacedKey;

public record BladeKeys(
        NamespacedKey id,
        NamespacedKey kills,
        NamespacedKey refine,
        NamespacedKey souls,
        NamespacedKey broken,
        NamespacedKey bladeUuid,
        NamespacedKey createdAt,
        NamespacedKey evolutionHistory,
        NamespacedKey originalOwner,
        NamespacedKey rankScore,
        NamespacedKey lastRankUpdate
) {
    public BladeKeys(MonaBladeArtsPlugin plugin) {
        this(
                new NamespacedKey(plugin, "blade_id"),
                new NamespacedKey(plugin, "kills"),
                new NamespacedKey(plugin, "refine"),
                new NamespacedKey(plugin, "souls"),
                new NamespacedKey(plugin, "broken"),
                new NamespacedKey(plugin, "blade_uuid"),
                new NamespacedKey(plugin, "created_at"),
                new NamespacedKey(plugin, "evolution_history"),
                new NamespacedKey(plugin, "original_owner"),
                new NamespacedKey(plugin, "rank_score"),
                new NamespacedKey(plugin, "last_rank_update")
        );
    }
}
