package com.wolfforge.btw.client;

public final class ClientSurvivalCache {
    private static volatile int gloomTicks = 0;
    private static volatile float moveMultiplier = 1.0f;
    private static volatile float mineMultiplier = 1.0f;
    private static volatile int hungerStage = 0;
    private static volatile int injuryStage = 0;
    private static volatile int armorWeight = 0;

    private ClientSurvivalCache() {}

    public static void update(
        int gloom,
        float moveMult,
        float mineMult,
        int hunger,
        int injury,
        int weight
    ) {
        gloomTicks = Math.max(0, gloom);
        moveMultiplier = moveMult;
        mineMultiplier = mineMult;
        hungerStage = hunger;
        injuryStage = injury;
        armorWeight = weight;
    }

    public static int getGloomTicks() {
        return gloomTicks;
    }

    public static float getMoveMultiplier() {
        return moveMultiplier;
    }

    public static float getMineMultiplier() {
        return mineMultiplier;
    }

    public static int getHungerStage() {
        return hungerStage;
    }

    public static int getInjuryStage() {
        return injuryStage;
    }

    public static int getArmorWeight() {
        return armorWeight;
    }
}
