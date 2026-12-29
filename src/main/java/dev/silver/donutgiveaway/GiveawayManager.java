package dev.silver.donutgiveaway;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class GiveawayManager {
    private static final Map<String, String> ENTRIES = new LinkedHashMap<>();
    private static boolean active;
    private static String lastEvent = "Set up Twitch, connect, then start a giveaway.";

    private GiveawayManager() {}

    public static synchronized boolean isActive() {
        return active;
    }

    public static synchronized int count() {
        return ENTRIES.size();
    }

    public static synchronized List<String> entries() {
        return Collections.unmodifiableList(new ArrayList<>(ENTRIES.values()));
    }

    public static synchronized String getLastEvent() {
        return lastEvent;
    }

    public static synchronized void setConnectionEvent(String message) {
        lastEvent = message;
    }

    public static synchronized void start() {
        ENTRIES.clear();
        active = true;
        lastEvent = "Giveaway is OPEN. Viewers can type !join Steve.";
    }

    public static synchronized void stop() {
        active = false;
        lastEvent = "Entries closed. " + ENTRIES.size() + " total entr"
                + (ENTRIES.size() == 1 ? "y." : "ies.");
    }

    public static synchronized void clear() {
        ENTRIES.clear();
        lastEvent = "Entry list cleared.";
    }

    public static synchronized JoinResult add(String username) {
        if (!active) {
            lastEvent = "A viewer tried to join, but the giveaway is closed.";
            return new JoinResult(false, false, "Giveaway is closed.");
        }

        if (username == null || !username.matches("[A-Za-z0-9_]{3,16}")) {
            lastEvent = "Rejected an invalid Minecraft username.";
            return new JoinResult(false, false, "Invalid Java username.");
        }

        String key = username.toLowerCase(Locale.ROOT);
        if (ENTRIES.containsKey(key)) {
            lastEvent = username + " was already entered.";
            return new JoinResult(false, true, "That Minecraft username is already entered.");
        }

        ENTRIES.put(key, username);
        lastEvent = username + " entered successfully. Entries: " + ENTRIES.size();
        return new JoinResult(true, false, "Entry accepted.");
    }

    public static synchronized String pickWinner() {
        active = false;
        if (ENTRIES.isEmpty()) {
            lastEvent = "No entries were received.";
            return lastEvent;
        }

        List<String> values = new ArrayList<>(ENTRIES.values());
        String winner = values.get(ThreadLocalRandom.current().nextInt(values.size()));
        lastEvent = "WINNER: " + winner + " (" + values.size() + " entries)";
        return lastEvent;
    }

    public record JoinResult(boolean accepted, boolean duplicate, String message) {}
}
