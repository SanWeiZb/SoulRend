package com.mcmod.soulrend;

/**
 * Small, Minecraft-independent math helpers used by the mod.
 * Keeping these separate makes the balance rules easy to unit test.
 */
public final class SoulMath {
    private SoulMath() {
    }

    public static int clampSouls(int souls, int cap) {
        int safeCap = Math.max(0, cap);
        if (souls < 0) {
            return 0;
        }
        if (souls > safeCap) {
            return safeCap;
        }
        return souls;
    }

    public static double bonusDamage(int souls, double perSoul, int cap) {
        return clampSouls(souls, cap) * Math.max(0.0D, perSoul);
    }

    public static double dropChance(double baseChance, double lootingBonus, int lootingLevel) {
        double chance = baseChance + Math.max(0, lootingLevel) * Math.max(0.0D, lootingBonus);
        if (chance < 0.0D) {
            return 0.0D;
        }
        if (chance > 1.0D) {
            return 1.0D;
        }
        return chance;
    }
}
