package com.afkfishinghelper;

/**
 * Tracks one stretch of fishing and decides when it has stopped.
 *
 * <p>A session starts when a fishing XP drop is seen. After that, the player standing idle for the
 * configured number of consecutive ticks triggers exactly one alert. The next XP drop re-arms it.
 */
final class FishingSession {
    private boolean active;
    private boolean alerted;
    private int idleTicks;

    void onFishingXp() {
        active = true;
        alerted = false;
        idleTicks = 0;
    }

    void reset() {
        active = false;
        alerted = false;
        idleTicks = 0;
    }

    /** @return true once, on the tick the idle threshold is first reached. */
    boolean onTick(boolean idle, int thresholdTicks) {
        if (!active || alerted) {
            return false;
        }
        if (!idle) {
            idleTicks = 0;
            return false;
        }
        idleTicks++;
        if (idleTicks >= Math.max(1, thresholdTicks)) {
            alerted = true;
            return true;
        }
        return false;
    }

    int idleTicks() {
        return idleTicks;
    }
}
