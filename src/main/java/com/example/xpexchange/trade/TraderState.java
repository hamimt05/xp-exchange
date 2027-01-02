package com.example.xpexchange.trade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;

/**
 * Per-villager stock, saved with the entity so it survives restarts and is shared by all players.
 * Stock refills {@link #RESTOCK_TICKS} after the first sale since the last refill.
 */
public final class TraderState {
    /** 10 minutes. Becomes a config option in Phase 5. */
    public static final long RESTOCK_TICKS = 12000;
    /** Trader XP needed for levels 1 to 5. */
    private static final int[] LEVEL_XP = {0, 10, 70, 150, 250};

    private static final String ROOT = "xpexchange";
    private static final String USED = "used";
    private static final String STARTED = "restock_started";

    public static int used(Villager villager, Identifier offer) {
        CompoundTag root = villager.getPersistentData().getCompoundOrEmpty(ROOT);
        if (due(villager, root)) {
            return 0;
        }
        return root.getCompoundOrEmpty(USED).getIntOr(offer.toString(), 0);
    }

    public static int remaining(Villager villager, Identifier offer, int maxUses) {
        return Math.max(0, maxUses - used(villager, offer));
    }

    static void addUses(Villager villager, Identifier offer, int sales) {
        CompoundTag root = villager.getPersistentData().getCompoundOrEmpty(ROOT);
        CompoundTag used = root.getCompoundOrEmpty(USED);
        if (due(villager, root)) {
            used = new CompoundTag();
        }
        if (used.isEmpty()) {
            root.putLong(STARTED, villager.level().getGameTime());
        }
        used.putInt(offer.toString(), used.getIntOr(offer.toString(), 0) + sales);
        root.put(USED, used);
        villager.getPersistentData().put(ROOT, root);
    }

    private static boolean due(Villager villager, CompoundTag root) {
        return villager.level().getGameTime() - root.getLongOr(STARTED, 0L) >= RESTOCK_TICKS;
    }

    /** Level for this much trader XP. */
    public static int levelFor(int xp) {
        int level = 1;
        while (level < LEVEL_XP.length && xp >= LEVEL_XP[level]) {
            level++;
        }
        return level;
    }

    /** XP needed for the level after this one, or 0 at Master. */
    public static int nextLevelXp(int level) {
        return level >= 1 && level < LEVEL_XP.length ? LEVEL_XP[level] : 0;
    }

    private TraderState() {}
}
