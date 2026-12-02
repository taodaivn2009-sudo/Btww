package com.wolfforge.btw.common;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class BtwConfig {
    public static boolean age1StoneEnabled = true;
    public static boolean age2PotteryEnabled = true;
    public static boolean age3MechanicalEnabled = true;
    public static boolean age4SteelEnabled = true;

    public static boolean noPunchTrees = true;
    public static boolean hardcoreSpawn = true;
    public static int hardcoreSpawnRadius = 1200;
    public static int hungerPenaltyThreshold = 12;
    public static int healthPenaltyThreshold = 10;
    public static boolean gloomEnabled = true;
    public static float gloomBuildRate = 1.00f;
    public static boolean hardcoreBuckets = true;
    public static float barkDropChance = 0.75f;

    public static int kilnCookTicks = 1200;
    public static int crucibleSmeltTicks = 1600;
    public static int windmillTorque = 120;
    public static int waterWheelTorque = 80;
    public static boolean axleOverloadSnap = true;
    public static float cropGrowthMultiplier = 0.35f;
    public static int wolfDungIntervalTicks = 6000;
    public static boolean hardcoreMobAI = true;

    private BtwConfig() {}

    public static void load(File configFile) {
        Configuration cfg = new Configuration(configFile);
        try {
            cfg.load();
            noPunchTrees = cfg.getBoolean("noPunchTrees", "survival", noPunchTrees, "Prevent harvesting logs with bare hands");
            hardcoreSpawn = cfg.getBoolean("hardcoreSpawn", "survival", hardcoreSpawn, "Randomize player respawn coordinates on death");
            hardcoreSpawnRadius = cfg.getInt("hardcoreSpawnRadius", "survival", hardcoreSpawnRadius, 100, 10000, "Hardcore spawn scatter radius in blocks");
            hungerPenaltyThreshold = cfg.getInt("hungerPenaltyThreshold", "survival", hungerPenaltyThreshold, 2, 20, "Food level below which penalties apply");
            healthPenaltyThreshold = cfg.getInt("healthPenaltyThreshold", "survival", healthPenaltyThreshold, 2, 20, "Health below which injury penalties apply");
            gloomEnabled = cfg.getBoolean("gloomEnabled", "survival", gloomEnabled, "Enable darkness Gloom fear and dread damage");
            gloomBuildRate = cfg.getFloat("gloomBuildRate", "survival", gloomBuildRate, 0.25f, 3.0f, "Multiplier for Gloom buildup speed");
            hardcoreBuckets = cfg.getBoolean("hardcoreBuckets", "survival", hardcoreBuckets, "Prevent picking up infinite water source blocks with buckets");
            barkDropChance = cfg.getFloat("barkDropChance", "survival", barkDropChance, 0.0f, 1.0f, "Chance to drop tree bark when chopping logs");

            kilnCookTicks = cfg.getInt("kilnCookTicks", "progression", kilnCookTicks, 200, 12000, "Ticks required to fire pottery inside a Kiln");
            crucibleSmeltTicks = cfg.getInt("crucibleSmeltTicks", "progression", crucibleSmeltTicks, 200, 12000, "Ticks required to smelt Soulforged Steel in a Crucible");
            windmillTorque = cfg.getInt("windmillTorque", "mechanical", windmillTorque, 40, 400, "Base mechanical torque output of a Windmill");
            waterWheelTorque = cfg.getInt("waterWheelTorque", "mechanical", waterWheelTorque, 20, 300, "Base mechanical torque output of a Water Wheel");
            axleOverloadSnap = cfg.getBoolean("axleOverloadSnap", "mechanical", axleOverloadSnap, "Snap wooden axles during storms or overload");
            cropGrowthMultiplier = cfg.getFloat("cropGrowthMultiplier", "world", cropGrowthMultiplier, 0.05f, 1.0f, "Probability multiplier allowing vanilla crops to grow");
            wolfDungIntervalTicks = cfg.getInt("wolfDungIntervalTicks", "world", wolfDungIntervalTicks, 1200, 36000, "Average ticks between tamed wolf dung drops");
            hardcoreMobAI = cfg.getBoolean("hardcoreMobAI", "world", hardcoreMobAI, "Enable aggressive BTW-style mob perception and behavior");
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }
}
