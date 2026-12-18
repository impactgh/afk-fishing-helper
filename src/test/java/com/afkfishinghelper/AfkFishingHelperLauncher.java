package com.afkfishinghelper;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Dev-mode launcher for this plugin only. */
public class AfkFishingHelperLauncher {
    public static void main(String[] args) throws Exception {
        ExternalPluginManager.loadBuiltin(AfkFishingHelperPlugin.class);
        RuneLite.main(args);
    }
}
