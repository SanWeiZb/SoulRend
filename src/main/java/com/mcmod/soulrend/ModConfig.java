package com.mcmod.soulrend;

import java.io.File;
import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * All tunable numbers live here. Fields are initialised to their defaults so
 * that they are safe to read even if loading the configuration file fails.
 */
public final class ModConfig {
    private static final Logger LOGGER = LogManager.getLogger(SoulRendMod.MODID);

    private static final String CAT_BLADE = "blade";
    private static final String CAT_NOVA = "nova";
    private static final String CAT_DROPS = "drops";

    public static int SOUL_CAP = 100;
    public static float BONUS_DAMAGE_PER_SOUL = 0.04F;
    public static int LIFESTEAL_SOUL_THRESHOLD = 30;
    public static float LIFESTEAL_HEAL = 1.0F;
    public static int IGNITE_SOUL_THRESHOLD = 60;
    public static int IGNITE_SECONDS = 3;
    public static int SOUL_GAIN_PER_KILL = 1;

    public static int NOVA_SOUL_COST = 10;
    public static float NOVA_DAMAGE = 6.0F;
    public static float NOVA_RADIUS = 5.0F;
    public static int NOVA_COOLDOWN_TICKS = 100;

    public static float SHARD_DROP_CHANCE = 0.2F;
    public static float SHARD_DROP_LOOTING_BONUS = 0.04F;

    private ModConfig() {
    }

    public static void load(File file) {
        Configuration config = new Configuration(file);
        try {
            config.load();
            SOUL_CAP = config.getInt("soulCap", CAT_BLADE, 100, 1, 10000,
                    "Maximum number of souls a Soul Rend Blade can store.");
            BONUS_DAMAGE_PER_SOUL = config.getFloat("bonusDamagePerSoul", CAT_BLADE, 0.04F, 0.0F, 10.0F,
                    "Extra melee damage granted per stored soul.");
            LIFESTEAL_SOUL_THRESHOLD = config.getInt("lifestealSoulThreshold", CAT_BLADE, 30, 1, 10000,
                    "Souls needed to unlock healing on hit.");
            LIFESTEAL_HEAL = config.getFloat("lifestealHeal", CAT_BLADE, 1.0F, 0.0F, 100.0F,
                    "Health restored on hit once the lifesteal tier is unlocked (2.0 = one heart).");
            IGNITE_SOUL_THRESHOLD = config.getInt("igniteSoulThreshold", CAT_BLADE, 60, 1, 10000,
                    "Souls needed to unlock setting targets on fire.");
            IGNITE_SECONDS = config.getInt("igniteSeconds", CAT_BLADE, 3, 0, 60,
                    "Seconds targets burn for once the ignite tier is unlocked.");
            SOUL_GAIN_PER_KILL = config.getInt("soulsPerKill", CAT_BLADE, 1, 1, 1000,
                    "Souls gained for each hostile mob killed with the blade.");

            NOVA_SOUL_COST = config.getInt("soulCost", CAT_NOVA, 10, 0, 10000,
                    "Souls consumed by Soul Nova.");
            NOVA_DAMAGE = config.getFloat("damage", CAT_NOVA, 6.0F, 0.0F, 1000.0F,
                    "Damage dealt by Soul Nova to each nearby hostile mob.");
            NOVA_RADIUS = config.getFloat("radius", CAT_NOVA, 5.0F, 1.0F, 32.0F,
                    "Radius of Soul Nova in blocks.");
            NOVA_COOLDOWN_TICKS = config.getInt("cooldownTicks", CAT_NOVA, 100, 0, 72000,
                    "Cooldown between Soul Nova casts, in ticks (20 ticks = 1 second).");

            SHARD_DROP_CHANCE = config.getFloat("shardDropChance", CAT_DROPS, 0.2F, 0.0F, 1.0F,
                    "Base chance for hostile mobs to drop a Soul Shard.");
            SHARD_DROP_LOOTING_BONUS = config.getFloat("shardLootingBonus", CAT_DROPS, 0.04F, 0.0F, 1.0F,
                    "Extra drop chance per level of Looting on the killing weapon.");
        } catch (Exception exception) {
            LOGGER.error("Could not load the SoulRend configuration; defaults will be used.", exception);
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }
}
