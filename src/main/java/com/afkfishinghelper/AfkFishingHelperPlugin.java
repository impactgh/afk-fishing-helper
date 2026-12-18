package com.afkfishinghelper;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.AnimationID;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
        name = "AFK Fishing Helper",
        description = "Discord alert when boat fishing stops, with inventory and cargo hold status",
        tags = {"sailing", "fishing", "afk", "discord", "notification", "cargo"})
public class AfkFishingHelperPlugin extends Plugin {
    private static final int INVENTORY_SIZE = 28;

    @Inject
    private Client client;

    @Inject
    private AfkFishingHelperConfig config;

    @Inject
    private ConfigManager configManager;

    @Inject
    private DiscordWebhook discord;

    private final FishingSession session = new FishingSession();
    private int lastFishingXp = -1;

    @Provides
    AfkFishingHelperConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(AfkFishingHelperConfig.class);
    }

    @Override
    protected void shutDown() {
        session.reset();
        lastFishingXp = -1;
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event) {
        if (event.getGameState() != GameState.LOGGED_IN) {
            session.reset();
            lastFishingXp = -1;
        }
    }

    @Subscribe
    public void onStatChanged(StatChanged event) {
        if (event.getSkill() != Skill.FISHING) {
            return;
        }
        int xp = event.getXp();
        // The first event after login only reports current XP, it is not a catch.
        if (lastFishingXp != -1 && xp > lastFishingXp && isOnBoat()) {
            session.onFishingXp();
        }
        lastFishingXp = xp;
    }

    @Subscribe
    public void onGameTick(GameTick event) {
        Player player = client.getLocalPlayer();
        if (player == null) {
            return;
        }
        if (!isOnBoat()) {
            session.reset();
            return;
        }

        boolean idle = player.getAnimation() == AnimationID.IDLE;
        if (!session.onTick(idle, config.idleTicks())) {
            return;
        }

        int used = usedInventorySlots();
        boolean full = used >= INVENTORY_SIZE;
        if (!full && !config.alertWhenNotFull()) {
            return;
        }
        sendAlert(used, full);
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event) {
        if (!AfkFishingHelperConfig.GROUP.equals(event.getGroup())
                || !AfkFishingHelperConfig.KEY_SEND_TEST.equals(event.getKey())
                || !"true".equals(event.getNewValue())) {
            return;
        }
        configManager.setConfiguration(AfkFishingHelperConfig.GROUP, AfkFishingHelperConfig.KEY_SEND_TEST, false);
        discord.send(
                config.webhookUrl(),
                config.mentionUserId(),
                "Test message",
                "AFK Fishing Helper is connected to this channel.",
                DiscordWebhook.COLOR_INFO,
                new ArrayList<>());
    }

    private void sendAlert(int usedInventory, boolean inventoryFull) {
        int cargoUsed = cargoUsed();
        int cargoCapacity = Math.max(0, config.cargoCapacity());
        boolean cargoFull = cargoCapacity > 0 && cargoUsed >= cargoCapacity;

        String title;
        String description;
        int color;
        if (inventoryFull && cargoFull) {
            title = "Cargo hold full: return to port";
            description = "Fishing stopped. Inventory and cargo hold are both full.";
            color = DiscordWebhook.COLOR_ALERT;
        } else if (inventoryFull) {
            title = "Inventory full: deposit your fish";
            description = "Fishing stopped. Deposit into the cargo hold and resume.";
            color = DiscordWebhook.COLOR_WARN;
        } else {
            title = "Fishing stopped";
            description = "You went idle with " + (INVENTORY_SIZE - usedInventory)
                    + " free inventory slots. Out of bait or interrupted?";
            color = DiscordWebhook.COLOR_WARN;
        }

        List<DiscordWebhook.Field> fields = new ArrayList<>();
        fields.add(new DiscordWebhook.Field("Inventory", usedInventory + "/" + INVENTORY_SIZE));
        fields.add(new DiscordWebhook.Field("Cargo hold", formatCargo(cargoUsed, cargoCapacity)));
        if (cargoCapacity > 0 && cargoUsed >= 0) {
            fields.add(new DiscordWebhook.Field("Hold space left", String.valueOf(Math.max(0, cargoCapacity - cargoUsed))));
        }

        log.debug("Sending alert: {}", title);
        discord.send(config.webhookUrl(), config.mentionUserId(), title, description, color, fields);
    }

    private static String formatCargo(int used, int capacity) {
        if (used < 0) {
            return "unknown (is the Sailing plugin on?)";
        }
        return capacity > 0 ? used + "/" + capacity : used + " used";
    }

    private boolean isOnBoat() {
        Player player = client.getLocalPlayer();
        return player != null && !player.getWorldView().isTopLevel();
    }

    private int usedInventorySlots() {
        ItemContainer inventory = client.getItemContainer(InventoryID.INV);
        if (inventory == null) {
            return 0;
        }
        int count = 0;
        for (Item item : inventory.getItems()) {
            if (item != null && item.getId() != -1) {
                count++;
            }
        }
        return count;
    }

    /** @return used cargo slots as tracked by the Sailing plugin, or -1 if unavailable. */
    private int cargoUsed() {
        if (configManager.getRSProfileKey() == null) {
            return -1;
        }
        int boatSlot = client.getVarbitValue(VarbitID.SAILING_LAST_PERSONAL_BOAT_BOARDED) - 1;
        if (boatSlot < 0) {
            return -1;
        }
        String stored = configManager.getRSProfileConfiguration(
                SailingCargo.CONFIG_GROUP, SailingCargo.configKey(boatSlot));
        return SailingCargo.parseUsed(stored);
    }
}
