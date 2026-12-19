package com.afkfishinghelper;

/**
 * Tracks one stretch of fishing and decides when it has stopped.
 *
 * <p>A session starts at a fishing XP drop. It then raises exactly one alert, whichever happens first:
 * the player stands idle for the idle threshold, no fishing XP arrives for the catch timeout (a
 * fallback that does not depend on animations), or the caller marks it alerted (inventory full).
 * The next XP drop re-arms it.
 */
final class FishingSession {
    enum Trigger {
        NONE,
        IDLE,
        NO_CATCH
    }

    private boolean active;
    private boolean alerted;
    private int idleTicks;
    private int ticksSinceXp;

    void onFishingXp() {
        active = true;
        alerted = false;
        idleTicks = 0;
        ticksSinceXp = 0;
    }

    void reset() {
        active = false;
        alerted = false;
        idleTicks = 0;
        ticksSinceXp = 0;
    }

    boolean isActive() {
        return active;
    }

    boolean isAlerted() {
        return alerted;
    }

    /** Suppresses further alerts until the next XP drop (used when another path already alerted). */
    void markAlerted() {
        alerted = true;
    }

    /**
     * @param idleThresholdTicks consecutive idle ticks before alerting
     * @param noCatchTicks ticks without fishing XP before alerting, 0 to disable
     */
    Trigger onTick(boolean idle, int idleThresholdTicks, int noCatchTicks) {
        if (!active || alerted) {
            return Trigger.NONE;
        }
        ticksSinceXp++;
        if (idle) {
            idleTicks++;
            if (idleTicks >= Math.max(1, idleThresholdTicks)) {
                alerted = true;
                return Trigger.IDLE;
            }
        } else {
            idleTicks = 0;
        }
        if (noCatchTicks > 0 && ticksSinceXp >= noCatchTicks) {
            alerted = true;
            return Trigger.NO_CATCH;
        }
        return Trigger.NONE;
    }
}
