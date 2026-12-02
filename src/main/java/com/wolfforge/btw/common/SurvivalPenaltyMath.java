package com.wolfforge.btw.common;

public final class SurvivalPenaltyMath {
    private SurvivalPenaltyMath() {}

    public static float computeMoveSpeedMultiplier(int hunger, float health) {
        float hungerMult = 1.0f;
        int threshold = BtwConfig.hungerPenaltyThreshold;
        if (hunger <= 0) {
            hungerMult = 0.55f;
        } else if (hunger <= Math.max(2, (int) Math.floor(threshold * 0.35))) {
            hungerMult = 0.72f;
        } else if (hunger <= Math.max(4, (int) Math.floor(threshold * 0.65))) {
            hungerMult = 0.85f;
        } else if (hunger <= threshold) {
            hungerMult = 0.94f;
        }

        float healthMult = 1.0f;
        int hpThreshold = BtwConfig.healthPenaltyThreshold;
        if (health <= 2.0f) {
            healthMult = 0.50f;
        } else if (health <= Math.max(4, (int) Math.floor(hpThreshold * 0.50))) {
            healthMult = 0.70f;
        } else if (health <= hpThreshold) {
            healthMult = 0.86f;
        }

        return Math.min(hungerMult, healthMult);
    }

    public static float computeMiningSpeedMultiplier(int hunger, float health) {
        float hungerMult = 1.0f;
        int threshold = BtwConfig.hungerPenaltyThreshold;
        if (hunger <= 0) {
            hungerMult = 0.45f;
        } else if (hunger <= Math.max(2, (int) Math.floor(threshold * 0.35))) {
            hungerMult = 0.65f;
        } else if (hunger <= Math.max(4, (int) Math.floor(threshold * 0.65))) {
            hungerMult = 0.80f;
        } else if (hunger <= threshold) {
            hungerMult = 0.92f;
        }

        float healthMult = 1.0f;
        int hpThreshold = BtwConfig.healthPenaltyThreshold;
        if (health <= 2.0f) {
            healthMult = 0.40f;
        } else if (health <= Math.max(4, (int) Math.floor(hpThreshold * 0.50))) {
            healthMult = 0.65f;
        } else if (health <= hpThreshold) {
            healthMult = 0.82f;
        }

        return hungerMult * healthMult;
    }

    public static boolean canSprint(int hunger, float health) {
        int hungerCutoff = Math.max(4, (int) Math.floor(BtwConfig.hungerPenaltyThreshold * 0.65));
        int hpCutoff = Math.max(4, (int) Math.floor(BtwConfig.healthPenaltyThreshold * 0.50));
        return hunger > hungerCutoff && health > hpCutoff;
    }

    public static int computeGloomStage(int gloomTicks) {
        if (gloomTicks >= 1620) return 3;
        if (gloomTicks >= 990) return 2;
        if (gloomTicks >= 360) return 1;
        return 0;
    }
}
