package com.wolfforge.btw.common;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class BtwConfig {
    // Progression Ages
    public static boolean age1StoneEnabled = true;
    public static boolean age2PotteryEnabled = true;
    public static boolean age3MechanicalEnabled = true;
    public static boolean age4SteelEnabled = true;

    // Age 1: Hardcore Survival & World Rules
    public static boolean noPunchTrees = true;
    public static boolean hardcoreWoodYield = true;
    public static boolean hardcoreStrata = true;
    public static boolean hardcoreSpawn = true;
    public static int hardcoreSpawnRadius = 1500;
    public static boolean hardcoreSleep = true;
    public static boolean hardcoreTorchesBurnOut = true;
    public static int torchBurnoutTicks = 24000;
    public static boolean hardcoreHealing = true;
    public static int hungerPenaltyThreshold = 12;
    public static int healthPenaltyThreshold = 10;
    public static boolean gloomEnabled = true;
    public static float gloomBuildRate = 1.00f;
    public static boolean hardcoreBuckets = true;
    public static boolean hardcoreBuoyancy = true;
    public static boolean hardcoreArmorWeight = true;
    public static float barkDropChance = 0.85f;
    public static boolean hardcoreRecipeOverhaul = true;

    // Age 2: Pottery, Fire, Farming & Husbandry
    public static int campfireFuelTicks = 3600;
    public static int campfireCookTicks = 300;
    public static int kilnCookTicks = 800;
    public static int crucibleSmeltTicks = 1200;
    public static int millStoneGrindTicks = 200;
    public static float cropGrowthMultiplier = 0.35f;
    public static int wolfDungIntervalTicks = 4800;
    public static boolean hardcoreAnimals = true;
    public static boolean hardcoreMobAI = true;

    // Age 3 & 4: Mechanical Power & Endgame
    public static int windmillTorque = 120;
    public static int waterWheelTorque = 80;
    public static int maxAxleChainLength = 3;
    public static boolean axleOverloadSnap = true;
    public static int stokedFireDurationTicks = 1200;
    public static boolean hardcoreBeacons = true;
    public static boolean hardcoreVillagers = true;

    private BtwConfig() {}

    public static void load(File configFile) {
        Configuration cfg = new Configuration(configFile);
        try {
            cfg.load();
            noPunchTrees = cfg.getBoolean("noPunchTrees", "survival", noPunchTrees, "Prevent harvesting logs with bare hands");
            hardcoreWoodYield = cfg.getBoolean("hardcoreWoodYield", "survival", hardcoreWoodYield, "Logs require proper axes/saws and yield bark, sawdust, and stumps");
            hardcoreStrata = cfg.getBoolean("hardcoreStrata", "survival", hardcoreStrata, "Deep stone strata (Y<48 and Y<24) require higher tier pickaxes");
            hardcoreSpawn = cfg.getBoolean("hardcoreSpawn", "survival", hardcoreSpawn, "Randomize player respawn coordinates on death");
            hardcoreSpawnRadius = cfg.getInt("hardcoreSpawnRadius", "survival", hardcoreSpawnRadius, 100, 10000, "Hardcore spawn scatter radius in blocks");
            hardcoreSleep = cfg.getBoolean("hardcoreSleep", "survival", hardcoreSleep, "Beds do not skip night or set spawn point");
            hardcoreTorchesBurnOut = cfg.getBoolean("hardcoreTorchesBurnOut", "survival", hardcoreTorchesBurnOut, "Vanilla torches eventually burn out unless replaced with Nethercoal Torches");
            torchBurnoutTicks = cfg.getInt("torchBurnoutTicks", "survival", torchBurnoutTicks, 1200, 144000, "Average ticks before an exposed vanilla torch burns out");
            hardcoreHealing = cfg.getBoolean("hardcoreHealing", "survival", hardcoreHealing, "Disable fast vanilla food healing; slow recovery requires high food");
            hungerPenaltyThreshold = cfg.getInt("hungerPenaltyThreshold", "survival", hungerPenaltyThreshold, 2, 20, "Food level below which hunger penalties apply");
            healthPenaltyThreshold = cfg.getInt("healthPenaltyThreshold", "survival", healthPenaltyThreshold, 2, 20, "Health below which injury penalties apply");
            gloomEnabled = cfg.getBoolean("gloomEnabled", "survival", gloomEnabled, "Enable darkness Gloom fear, blindness, and dread damage");
            gloomBuildRate = cfg.getFloat("gloomBuildRate", "survival", gloomBuildRate, 0.25f, 3.0f, "Multiplier for Gloom buildup speed");
            hardcoreBuckets = cfg.getBoolean("hardcoreBuckets", "survival", hardcoreBuckets, "Prevent picking up infinite water source blocks with buckets");
            hardcoreBuoyancy = cfg.getBoolean("hardcoreBuoyancy", "survival", hardcoreBuoyancy, "Wood/hemp items float on water while heavy ores/metal sink");
            hardcoreArmorWeight = cfg.getBoolean("hardcoreArmorWeight", "survival", hardcoreArmorWeight, "Heavy metal armor slows swimming and increases hunger drain");
            barkDropChance = cfg.getFloat("barkDropChance", "survival", barkDropChance, 0.0f, 1.0f, "Chance to drop tree bark when chopping logs");
            hardcoreRecipeOverhaul = cfg.getBoolean("hardcoreRecipeOverhaul", "survival", hardcoreRecipeOverhaul, "Replace vanilla shortcut recipes (logs->2 planks, dough->bread, unlit torches)");

            campfireFuelTicks = cfg.getInt("campfireFuelTicks", "progression", campfireFuelTicks, 600, 24000, "Initial fuel ticks when lighting a campfire");
            campfireCookTicks = cfg.getInt("campfireCookTicks", "progression", campfireCookTicks, 60, 2400, "Ticks to cook food on a lit campfire");
            kilnCookTicks = cfg.getInt("kilnCookTicks", "progression", kilnCookTicks, 100, 12000, "Ticks to fire pottery inside a stoked Kiln");
            crucibleSmeltTicks = cfg.getInt("crucibleSmeltTicks", "progression", crucibleSmeltTicks, 100, 12000, "Ticks to smelt Soulforged Steel in a stoked Crucible");
            millStoneGrindTicks = cfg.getInt("millStoneGrindTicks", "progression", millStoneGrindTicks, 40, 2400, "Ticks to grind an item in a powered Mill Stone");
            cropGrowthMultiplier = cfg.getFloat("cropGrowthMultiplier", "world", cropGrowthMultiplier, 0.05f, 1.0f, "Probability multiplier allowing vanilla crops to grow");
            wolfDungIntervalTicks = cfg.getInt("wolfDungIntervalTicks", "world", wolfDungIntervalTicks, 600, 36000, "Average ticks between tamed wolf dung drops");
            hardcoreAnimals = cfg.getBoolean("hardcoreAnimals", "world", hardcoreAnimals, "Animals flee when attacked and cows kick back");
            hardcoreMobAI = cfg.getBoolean("hardcoreMobAI", "world", hardcoreMobAI, "Enable aggressive BTW-style mob perception and spider web attacks");

            windmillTorque = cfg.getInt("windmillTorque", "mechanical", windmillTorque, 40, 400, "Base mechanical torque output of a Windmill");
            waterWheelTorque = cfg.getInt("waterWheelTorque", "mechanical", waterWheelTorque, 20, 300, "Base mechanical torque output of a Water Wheel");
            maxAxleChainLength = cfg.getInt("maxAxleChainLength", "mechanical", maxAxleChainLength, 1, 8, "Maximum consecutive wooden axles before snapping (classic BTW = 3)");
            axleOverloadSnap = cfg.getBoolean("axleOverloadSnap", "mechanical", axleOverloadSnap, "Snap wooden axles during storms or overload");
            stokedFireDurationTicks = cfg.getInt("stokedFireDurationTicks", "mechanical", stokedFireDurationTicks, 200, 12000, "Ticks a Hibachi stays stoked after Bellows pulse");
            hardcoreBeacons = cfg.getBoolean("hardcoreBeacons", "endgame", hardcoreBeacons, "Enable BTW Companion Cube & Soulforged Steel beacon buffs");
            hardcoreVillagers = cfg.getBoolean("hardcoreVillagers", "endgame", hardcoreVillagers, "Inject BTW progression trades into villager interactions");
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }
}
