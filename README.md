# AFK Fishing Helper

RuneLite plugin that posts a Discord alert when AFK boat fishing (e.g. anglerfish) stops.

Alerts:
- **Inventory full**: deposit your fish into the cargo hold.
- **Cargo hold full** (inventory also full): return to port.
- **Idle with space left** (optional): out of bait or interrupted.

Each alert shows inventory slots used and the cargo hold fill. The cargo count is read from the
[Sailing plugin](https://github.com/LlemonDuck/sailing)'s saved data, so keep that plugin enabled.

## Setup
1. Discord: channel settings > Integrations > Webhooks > New Webhook > Copy Webhook URL.
2. Plugin settings: paste the URL, set your cargo hold capacity, tick "Send test message".
3. Optional: set "Ping user ID" so alerts ping you. Phone: enable notifications for the channel
   (or rely on the ping) in the Discord mobile app.

## Run
```bash
JAVA_HOME=<jdk11+> ./gradlew run
```
To load it next to other dev plugins, add `AfkFishingHelperPlugin.class` to your launcher's
`ExternalPluginManager.loadBuiltin(...)` call.

A fishing session starts at the first fishing XP drop on a boat. After the configured number of
idle ticks, one alert is sent. The next XP drop re-arms it.
