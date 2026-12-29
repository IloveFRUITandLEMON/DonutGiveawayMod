# Donut Giveaway — Fabric 26.1.2 (Polished Source)

A client-side Fabric mod for collecting Minecraft Java usernames from your Twitch chat.

**Viewer command:** `!join Steve`  
**Default channel:** `1_of_s1lver`  
**Open panel:** press **K** (changeable in Options → Controls → Key Binds)

## Included
- Watermelon-inspired control panel.
- Twitch connection status and reconnect attempts after unexpected disconnects.
- `!join <MinecraftUsername>` entry parsing.
- Case-insensitive duplicate prevention.
- Java username format validation (3–16 letters, numbers, underscores).
- Live entry count and entrant preview.
- Start, close, clear, and random winner controls.
- Runs client-side; no Donut SMP server installation is required.

## Build requirements
- Minecraft 26.1.2
- Java 25 or newer
- Fabric Loader 0.19.2 or compatible newer 26.1.x loader
- Fabric API 0.146.1+26.1.2 or compatible newer 26.1.x build
- Gradle 9.6+ and a compatible Fabric Loom release

This is a source project, not a compiled JAR. Open it in IntelliJ IDEA 2025.3+ with Java 25 configured as the Gradle JVM, then run `gradle build`. The output JAR will be in `build/libs/`.

## Twitch setup
1. Launch Minecraft once with the mod installed. It creates:
   `.minecraft/config/donutgiveaway.properties`
2. Close Minecraft and open that file.
3. Set `bot_username` to the Twitch account name associated with your token.
4. Set `oauth_token` to a Twitch user access token with both `chat:read` and `chat:edit` scopes for Twitch IRC authentication. The mod itself only reads messages.
5. Keep `channel=1_of_s1lver`, save, and restart Minecraft.
6. Press **K**, then click **Connect Twitch**.

The token is stored locally in a plain-text config file. Treat it like a password. Never share it in chat, screenshots, Discord, or a public folder. Revoke it if it is exposed.

## Running a giveaway
1. Press **K**.
2. Click **Connect Twitch** and wait for the status to say Connected.
3. Click **Start Giveaway**.
4. Viewers type `!join Steve` in Twitch chat.
5. Click **Close + Pick Winner**.

The mod records the Minecraft username supplied by the viewer. Twitch cannot verify that the viewer owns that Minecraft account, so verify the winner in-game before awarding anything.

## Honest testing note
This project has been reviewed and updated for safer connection handling and a more useful UI, but it has **not been compiled or launched against your Minecraft installation in this environment**. Minecraft 26.1.2 requires Java 25; the available build environment here only has Java 21 and no Gradle installation. If your build reports an API mismatch, share the error output (never your Twitch token) and the source can be adjusted.

## Known limitations
- Twitch chat confirmations are displayed in the in-game panel, not posted back into Twitch chat.
- The first version keeps entries in memory only; closing Minecraft clears the current giveaway.
- Entrant preview shows the first few names; the manager still stores all entries.
- This tool collects usernames as typed; it cannot prove account ownership.
