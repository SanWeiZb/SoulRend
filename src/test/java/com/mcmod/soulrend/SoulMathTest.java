package com.mcmod.soulrend;

/**
 * Zero-dependency test runner for the balance math. Run it with:
 *     gradlew.bat soulMathTest
 */
public final class SoulMathTest {
    private static int checks = 0;

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }

    private static void checkClose(double actual, double expected, String message) {
        checks++;
        if (Math.abs(actual - expected) > 1.0E-9D) {
            throw new AssertionError("FAILED: " + message + " (expected " + expected + ", got " + actual + ")");
        }
    }

    public static void main(String[] args) {
        check(SoulMath.clampSouls(-5, 100) == 0, "negative souls clamp to 0");
        check(SoulMath.clampSouls(0, 100) == 0, "zero souls stay 0");
        check(SoulMath.clampSouls(57, 100) == 57, "souls below cap are unchanged");
        check(SoulMath.clampSouls(100, 100) == 100, "souls at cap are unchanged");
        check(SoulMath.clampSouls(150, 100) == 100, "souls above cap clamp to cap");
        check(SoulMath.clampSouls(10, 0) == 0, "a zero cap allows no souls");
        check(SoulMath.clampSouls(10, -3) == 0, "a negative cap is treated as zero");

        checkClose(SoulMath.bonusDamage(0, 0.04D, 100), 0.0D, "no souls means no bonus");
        checkClose(SoulMath.bonusDamage(50, 0.04D, 100), 2.0D, "50 souls give +2.0");
        checkClose(SoulMath.bonusDamage(100, 0.04D, 100), 4.0D, "100 souls give +4.0");
        checkClose(SoulMath.bonusDamage(250, 0.04D, 100), 4.0D, "bonus is capped at the soul cap");
        checkClose(SoulMath.bonusDamage(-20, 0.04D, 100), 0.0D, "negative souls never subtract damage");
        checkClose(SoulMath.bonusDamage(50, -1.0D, 100), 0.0D, "negative bonus is treated as zero");

        checkClose(SoulMath.dropChance(0.2D, 0.04D, 0), 0.2D, "base drop chance without looting");
        checkClose(SoulMath.dropChance(0.2D, 0.04D, 3), 0.32D, "Looting III adds 12%");
        checkClose(SoulMath.dropChance(0.9D, 0.1D, 5), 1.0D, "drop chance never exceeds 100%");
        checkClose(SoulMath.dropChance(-0.5D, 0.04D, 0), 0.0D, "negative drop chance clamps to 0");
        checkClose(SoulMath.dropChance(0.2D, 0.04D, -4), 0.2D, "negative looting never lowers the chance");

        System.out.println("SoulMathTest: " + checks + " checks passed.");
    }
}
