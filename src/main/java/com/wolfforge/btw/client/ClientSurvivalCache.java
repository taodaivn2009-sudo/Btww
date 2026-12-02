package com.wolfforge.btw.client;

public final class ClientSurvivalCache {
    private static volatile int gloomTicks = 0;
    private static volatile float moveMultiplier = 1.0f;
    private static volatile float mineMultiplier = 1.0f;

    private ClientSurvivalCache() {}

    public static void update(int gloom, float moveMult, float mineMult) {
        gloomTicks = Math.max(0, gloom);
        moveMultiplier = moveMult;
        mineMultiplier = mineMult;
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
}
