package com.wolfforge.btw.common;

public final class SurvivalPenaltyMath {
    private SurvivalPenaltyMath() {}

    public static int computeHungerStage(int hunger) {
        int threshold = BtwConfig.hungerPenaltyThreshold;
        if (hunger <= 0) return 4; // Dying / Starving
        if (hunger <= Math.max(2, (int) Math.floor(threshold * 0.30))) return 3; // Starving
        if (hunger <= Math.max(4, (int) Math.floor(threshold * 0.55))) return 2; // Famished
        if (hunger <= threshold) return 1; // Peckish / Hungry
        return 0;
    }

    public static int computeInjuryStage(float health) {
        int hpThreshold = BtwConfig.healthPenaltyThreshold;
        if (health <= 2.0f) return 4; // Dying
        if (health <= Math.max(4, (int) Math.floor(hpThreshold * 0.45))) return 3; // Crippled
        if (health <= Math.max(6, (int) Math.floor(hpThreshold * 0.75))) return 2; // Wounded
        if (health <= hpThreshold) return 1; // Hurt
        return 0;
    }

    public static float computeMoveSpeedMultiplier(int hunger, float health) {
        float hungerMult = 1.0f;
        switch (computeHungerStage(hunger)) {
            case 4: hungerMult = 0.50f; break;
            case 3: hungerMult = 0.68f; break;
            case 2: hungerMult = 0.82f; break;
            case 1: hungerMult = 0.94f; break;
            default: break;
        }

        float healthMult = 1.0f;
        switch (computeInjuryStage(health)) {
            case 4: healthMult = 0.45f; break;
            case 3: healthMult = 0.65f; break;
            case 2: healthMult = 0.80f; break;
            case 1: healthMult = 0.90f; break;
            default: break;
        }

        return Math.min(hungerMult, healthMult);
    }

    public static float computeMiningSpeedMultiplier(int hunger, float health) {
        float hungerMult = 1.0f;
        switch (computeHungerStage(hunger)) {
            case 4: hungerMult = 0.40f; break;
            case 3: hungerMult = 0.60f; break;
            case 2: hungerMult = 0.78f; break;
            case 1: hungerMult = 0.92f; break;
            default: break;
        }

        float healthMult = 1.0f;
        switch (computeInjuryStage(health)) {
            case 4: healthMult = 0.38f; break;
            case 3: healthMult = 0.60f; break;
            case 2: healthMult = 0.78f; break;
            case 1: healthMult = 0.88f; break;
            default: break;
        }

        return hungerMult * healthMult;
    }

    public static float computeAttackDamageMultiplier(int hunger, float health) {
        int worst = Math.max(computeHungerStage(hunger), computeInjuryStage(health));
        switch (worst) {
            case 4: return 0.45f;
            case 3: return 0.65f;
            case 2: return 0.80f;
            case 1: return 0.92f;
            default: return 1.0f;
        }
    }

    public static boolean canSprint(int hunger, float health) {
        return computeHungerStage(hunger) < 2 && computeInjuryStage(health) < 2;
    }

    public static boolean canJumpFullHeight(int hunger, float health) {
        return computeHungerStage(hunger) < 3 && computeInjuryStage(health) < 3;
    }

    public static int computeGloomStage(int gloomTicks) {
        if (gloomTicks >= 1620) return 3;
        if (gloomTicks >= 990) return 2;
        if (gloomTicks >= 360) return 1;
        return 0;
    }

    /**
     * BTW 3-Tier Stone Strata hardness multiplier by Y-coordinate.
     * Stratum 0 (Y >= 49): 1.0x
     * Stratum 1 (25 <= Y <= 48): 2.5x (needs Iron+)
     * Stratum 2 (Y <= 24): 5.0x (needs Diamond / Soulforged Steel)
     */
    public static int computeStratumTier(int y) {
        if (y <= 24) return 2;
        if (y <= 48) return 1;
        return 0;
    }

    public static float computeStrataSpeedMultiplier(int y, int harvestLevel) {
        int stratum = computeStratumTier(y);
        if (stratum == 0) return 1.0f;
        if (stratum == 1) {
            if (harvestLevel >= 2) return 0.85f;
            if (harvestLevel == 1) return 0.25f;
            return 0.08f;
        }
        // Stratum 2 (deep bedrock stone)
        if (harvestLevel >= 3) return 0.80f;
        if (harvestLevel == 2) return 0.20f;
        return 0.05f;
    }
}
