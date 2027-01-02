package com.example.xpexchange.trade;

/** Level arithmetic. thresholds holds the trader XP needed for levels 2 to 5. */
public final class Levels {
    public static int levelFor(int xp, int[] thresholds) {
        int level = 1;
        while (level <= thresholds.length && xp >= thresholds[level - 1]) {
            level++;
        }
        return level;
    }

    /** XP needed for the level after this one, or 0 at the top level. */
    public static int nextLevelXp(int level, int[] thresholds) {
        return level >= 1 && level <= thresholds.length ? thresholds[level - 1] : 0;
    }

    private Levels() {}
}
