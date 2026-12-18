package com.afkfishinghelper;

/**
 * Reads the cargo hold fill that the Sailing plugin (LlemonDuck) stores in the RuneLite profile.
 *
 * <p>Key: {@code sailing.cargoHoldInventory_<boatSlot>}, value: {@code itemId:count;itemId:count}.
 * The sum of the counts is the number of used slots, matching the Sailing plugin's overlay. This is
 * not a public API, so the format could change.
 */
final class SailingCargo {
    static final String CONFIG_GROUP = "sailing";
    private static final String KEY_PREFIX = "cargoHoldInventory_";

    private SailingCargo() {}

    static String configKey(int boatSlot) {
        return KEY_PREFIX + boatSlot;
    }

    /** @return used slots, or -1 when nothing is stored or the value cannot be parsed. */
    static int parseUsed(String stored) {
        if (stored == null) {
            return -1;
        }
        if (stored.isBlank()) {
            return 0;
        }
        int total = 0;
        try {
            for (String pair : stored.split(";")) {
                String[] kv = pair.split(":");
                if (kv.length != 2) {
                    return -1;
                }
                total += Integer.parseInt(kv[1].trim());
            }
        } catch (NumberFormatException e) {
            return -1;
        }
        return total;
    }
}
