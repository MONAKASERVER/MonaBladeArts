package net.monacraft.bladearts.slimefun;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.core.attributes.Rechargeable;
import net.monacraft.bladearts.item.BladeType;
import org.bukkit.inventory.ItemStack;

/**
 * Runtime bridge for Slimefun Rechargeable energy consumption & lore synchronization.
 */
public final class BladeEnergyService {
    private BladeEnergyService() {}

    /**
     * Attempts to consume Slimefun Joules from a Rechargeable blade.
     *
     * @return true if the blade is rechargeable and had sufficient charge (consumed), false otherwise.
     */
    public static boolean consume(ItemStack stack, float cost) {
        if (stack == null || cost <= 0f) return false;
        try {
            SlimefunItem sf = SlimefunItem.getByItem(stack);
            if (sf instanceof Rechargeable rechargeable) {
                return rechargeable.removeItemCharge(stack, cost);
            }
        } catch (LinkageError | RuntimeException ignored) {
        }
        return false;
    }

    public static void recharge(ItemStack stack, float amount) {
        if (stack == null || amount <= 0f) return;
        try {
            SlimefunItem sf = SlimefunItem.getByItem(stack);
            if (sf instanceof Rechargeable rechargeable) {
                rechargeable.addItemCharge(stack, amount);
            }
        } catch (LinkageError | RuntimeException ignored) {
        }
    }

    public static float currentCharge(ItemStack stack) {
        if (stack == null) return 0f;
        try {
            SlimefunItem sf = SlimefunItem.getByItem(stack);
            if (sf instanceof Rechargeable rechargeable) {
                return rechargeable.getItemCharge(stack);
            }
        } catch (LinkageError | RuntimeException ignored) {
        }
        return 0f;
    }

    public static void syncChargeLore(ItemStack stack, BladeType type) {
        if (stack == null || type == null || !type.isRechargeable()) return;
        try {
            SlimefunItem sf = SlimefunItem.getByItem(stack);
            if (sf instanceof Rechargeable rechargeable) {
                rechargeable.setItemCharge(stack, rechargeable.getItemCharge(stack));
            }
        } catch (LinkageError | RuntimeException ignored) {
        }
    }
}
