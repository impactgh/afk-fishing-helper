package com.afkfishinghelper;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(AfkFishingHelperConfig.GROUP)
public interface AfkFishingHelperConfig extends Config {
    String GROUP = "afkfishinghelper";
    String KEY_SEND_TEST = "sendTest";

    @ConfigSection(
            name = "Discord",
            description = "Where alerts are sent",
            position = 0)
    String discordSection = "discord";

    @ConfigSection(
            name = "Detection",
            description = "When alerts are sent",
            position = 1)
    String detectionSection = "detection";

    @ConfigItem(
            keyName = "webhookUrl",
            name = "Webhook URL",
            description = "Discord channel webhook URL (Channel settings > Integrations > Webhooks)",
            section = discordSection,
            secret = true,
            position = 0)
    default String webhookUrl() {
        return "";
    }

    @ConfigItem(
            keyName = "mentionUserId",
            name = "Ping user ID",
            description = "Optional. Your numeric Discord user ID, so alerts ping you directly "
                    + "(Discord Developer Mode > right-click yourself > Copy User ID)",
            section = discordSection,
            position = 1)
    default String mentionUserId() {
        return "";
    }

    @ConfigItem(
            keyName = KEY_SEND_TEST,
            name = "Send test message",
            description = "Tick to send a test message to the webhook (resets itself)",
            section = discordSection,
            position = 2)
    default boolean sendTest() {
        return false;
    }

    @ConfigItem(
            keyName = "cargoCapacity",
            name = "Cargo hold capacity",
            description = "Total slots in your boat's cargo hold (0 = unknown, only the used count is shown)",
            section = detectionSection,
            position = 0)
    default int cargoCapacity() {
        return 0;
    }

    @ConfigItem(
            keyName = "idleTicks",
            name = "Idle delay (ticks)",
            description = "How many game ticks of standing idle before alerting (1 tick = 0.6s)",
            section = detectionSection,
            position = 1)
    default int idleTicks() {
        return 8;
    }

    @ConfigItem(
            keyName = "noCatchSeconds",
            name = "No-catch timeout (seconds)",
            description = "Alert if no fishing XP arrives for this long, even if idle was not detected (0 = off)",
            section = detectionSection,
            position = 2)
    default int noCatchSeconds() {
        return 180;
    }

    @ConfigItem(
            keyName = "headsUpMinutes",
            name = "Heads-up before full (minutes)",
            description = "Send a heads-up when the inventory is estimated to fill within this many minutes (0 = off)",
            section = detectionSection,
            position = 3)
    default int headsUpMinutes() {
        return 3;
    }

    @ConfigItem(
            keyName = "alertWhenNotFull",
            name = "Alert if idle with space left",
            description = "Also alert if fishing stops while the inventory is not full (e.g. out of bait)",
            section = detectionSection,
            position = 4)
    default boolean alertWhenNotFull() {
        return true;
    }
}
