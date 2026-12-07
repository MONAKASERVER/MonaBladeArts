package net.monacraft.bladearts.combat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Runtime reflection bridge to MonaProjectE's ProjectEDatabase for atomic EMC consumption.
 * Zero compile-time dependency on MonaProjectE.jar; safely no-ops when MonaProjectE is absent.
 */
public final class ProjectEEmcService {
    private Object database;
    private Method balanceMethod;
    private Method transactMethod;
    private boolean initialized;

    private boolean ensureBound() {
        if (initialized) return database != null;
        initialized = true;
        try {
            Plugin pe = Bukkit.getPluginManager().getPlugin("MonaProjectE");
            if (pe == null || !pe.isEnabled()) return false;
            Object db = pe.getClass().getMethod("database").invoke(pe);
            if (db == null) return false;
            Method bal = db.getClass().getMethod("balance", UUID.class);
            Method tx = db.getClass().getMethod("transact", UUID.class, long.class, String.class);
            this.database = db;
            this.balanceMethod = bal;
            this.transactMethod = tx;
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            this.database = null;
            return false;
        }
    }

    /**
     * Atomically deducts EMC from the player's MonaProjectE account and records a ledger entry.
     *
     * @return true if MonaProjectE is active and the player had sufficient EMC (deducted), false otherwise.
     */
    public boolean consume(Player player, long cost, String reason) {
        if (player == null || cost <= 0L || !ensureBound()) return false;
        try {
            long current = (Long) balanceMethod.invoke(database, player.getUniqueId());
            if (current < cost) return false;
            transactMethod.invoke(database, player.getUniqueId(), -cost, reason);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    public boolean credit(Player player, long amount, String reason) {
        if (player == null || amount <= 0L || !ensureBound()) return false;
        try {
            transactMethod.invoke(database, player.getUniqueId(), amount, reason);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    public long balance(Player player) {
        if (player == null || !ensureBound()) return 0L;
        try {
            return (Long) balanceMethod.invoke(database, player.getUniqueId());
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return 0L;
        }
    }

    public void reset() {
        database = null;
        balanceMethod = null;
        transactMethod = null;
        initialized = false;
    }
}
