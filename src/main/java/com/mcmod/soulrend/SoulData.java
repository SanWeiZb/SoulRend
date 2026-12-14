package com.mcmod.soulrend;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Reads and writes the per-ItemStack bookkeeping that makes a Soul Rend Blade
 * special. All access goes through here so that the NBT keys stay consistent.
 */
public final class SoulData {
    public static final String TAG_SOULS = "Souls";
    public static final String TAG_NOVA_READY_AT = "NovaReadyAt";

    private SoulData() {
    }

    public static int getSouls(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return 0;
        }
        return SoulMath.clampSouls(stack.getTagCompound().getInteger(TAG_SOULS), ModConfig.SOUL_CAP);
    }

    public static void setSouls(ItemStack stack, int souls) {
        if (stack == null) {
            return;
        }
        getOrCreateTag(stack).setInteger(TAG_SOULS, SoulMath.clampSouls(souls, ModConfig.SOUL_CAP));
    }

    /**
     * @return the number of souls that were actually added, taking the cap into account
     */
    public static int addSouls(ItemStack stack, int amount) {
        int before = getSouls(stack);
        int after = SoulMath.clampSouls(before + Math.max(0, amount), ModConfig.SOUL_CAP);
        if (after != before) {
            setSouls(stack, after);
        }
        return after - before;
    }

    public static boolean consumeSouls(ItemStack stack, int amount) {
        int have = getSouls(stack);
        if (amount < 0 || have < amount) {
            return false;
        }
        setSouls(stack, have - amount);
        return true;
    }

    public static long getNovaReadyAt(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return 0L;
        }
        return stack.getTagCompound().getLong(TAG_NOVA_READY_AT);
    }

    public static void setNovaReadyAt(ItemStack stack, long worldTime) {
        if (stack == null) {
            return;
        }
        getOrCreateTag(stack).setLong(TAG_NOVA_READY_AT, worldTime);
    }

    private static NBTTagCompound getOrCreateTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        return tag;
    }
}
