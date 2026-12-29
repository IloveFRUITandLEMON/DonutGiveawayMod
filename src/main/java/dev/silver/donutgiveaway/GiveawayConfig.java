package dev.silver.donutgiveaway;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class GiveawayConfig {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("donutgiveaway.properties");

    public static volatile String channel = "1_of_s1lver";
    public static volatile String botUsername = "";
    public static volatile String oauthToken = "";

    private GiveawayConfig() {}

    public static synchronized void load() {
        if (!Files.exists(FILE)) {
            saveTemplate();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            channel = cleanChannel(properties.getProperty("channel", "1_of_s1lver"));
            botUsername = properties.getProperty("bot_username", "").trim().toLowerCase();
            oauthToken = properties.getProperty("oauth_token", "").trim()
                    .replaceFirst("(?i)^oauth:", "");
        } catch (IOException exception) {
            DonutGiveawayClient.notifyInGame("Couldn't read config: " + exception.getMessage());
        }
    }

    private static String cleanChannel(String value) {
        return value == null ? "" : value.trim().replaceFirst("^#", "").toLowerCase();
    }

    private static void saveTemplate() {
        try {
            Files.createDirectories(FILE.getParent());
            String template = """
                    # Donut Giveaway Twitch settings
                    # Twitch IRC authentication requires chat:read and chat:edit scopes.
                    # Keep this file private. Never send your token to anyone.
                    channel=1_of_s1lver
                    bot_username=
                    oauth_token=
                    """;
            Files.writeString(FILE, template);
        } catch (IOException exception) {
            DonutGiveawayClient.notifyInGame("Couldn't create config: " + exception.getMessage());
        }
    }

    public static boolean isConfigured() {
        return !channel.isBlank()
                && channel.matches("[a-z0-9_]{1,25}")
                && !botUsername.isBlank()
                && botUsername.matches("[a-z0-9_]{1,25}")
                && !oauthToken.isBlank();
    }

    public static Path getFile() {
        return FILE;
    }
}
