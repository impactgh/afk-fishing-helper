package com.afkfishinghelper;

/**
 * Estimates the time until the inventory is full from the average gap between catches since the
 * last deposit. Each fishing XP drop counts as one catch.
 */
final class CatchRate {
    private static final int MIN_CATCHES = 4;

    private long firstCatchMillis;
    private long lastCatchMillis;
    private int catches;

    void reset() {
        catches = 0;
    }

    void onCatch(long nowMillis) {
        if (catches == 0) {
            firstCatchMillis = nowMillis;
        }
        lastCatchMillis = nowMillis;
        catches++;
    }

    /** @return estimated millis until {@code freeSlots} more catches, or -1 if there is too little data. */
    long etaMillis(int freeSlots) {
        if (catches < MIN_CATCHES) {
            return -1;
        }
        double averageGap = (double) (lastCatchMillis - firstCatchMillis) / (catches - 1);
        return Math.round(averageGap * Math.max(0, freeSlots));
    }

    static String format(long millis) {
        long totalSeconds = Math.max(0, millis / 1000);
        return (totalSeconds / 60) + "m " + String.format("%02d", totalSeconds % 60) + "s";
    }
}
