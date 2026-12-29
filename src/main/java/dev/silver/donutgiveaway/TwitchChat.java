package dev.silver.donutgiveaway;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TwitchChat {
    private static final Pattern JOIN_COMMAND =
            Pattern.compile("(?i)^!join\\s+([A-Za-z0-9_]{3,16})\\s*$");

    private final AtomicBoolean requested = new AtomicBoolean(false);
    private volatile SSLSocket socket;
    private volatile String status = "Disconnected";
    private volatile String error = "";
    private volatile Thread worker;

    public synchronized void connect() {
        if (requested.get()) {
            status = "Already connecting or connected";
            return;
        }

        GiveawayConfig.load();
        if (!GiveawayConfig.isConfigured()) {
            status = "Config incomplete";
            error = "Fill in " + GiveawayConfig.getFile().getFileName()
                    + " (channel, bot_username, oauth_token).";
            return;
        }

        requested.set(true);
        status = "Connecting...";
        error = "";
        worker = new Thread(this::connectionLoop, "DonutGiveaway-Twitch");
        worker.setDaemon(true);
        worker.start();
    }

    public synchronized void disconnect() {
        requested.set(false);
        status = "Disconnecting...";
        closeSocket();
        Thread current = worker;
        if (current != null) current.interrupt();
    }

    public boolean isConnected() {
        return "Connected".equals(status);
    }

    public String getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    private void connectionLoop() {
        int attempt = 0;
        while (requested.get()) {
            try {
                connectOnce();
                attempt = 0;
            } catch (Exception exception) {
                if (!requested.get()) break;
                error = friendlyError(exception);
                status = "Reconnecting...";
                closeSocket();
                long waitMs = Math.min(30_000L, 2_000L * (1L << Math.min(attempt, 4)));
                attempt++;
                try {
                    Thread.sleep(waitMs);
                } catch (InterruptedException ignored) {
                    if (!requested.get()) break;
                }
            }
        }

        closeSocket();
        status = "Disconnected";
    }

    private void connectOnce() throws IOException {
        SSLSocket activeSocket = (SSLSocket) SSLSocketFactory.getDefault()
                .createSocket("irc.chat.twitch.tv", 6697);
        socket = activeSocket;
        activeSocket.setSoTimeout(60_000);

        try (BufferedWriter output = new BufferedWriter(new OutputStreamWriter(
                     activeSocket.getOutputStream(), StandardCharsets.UTF_8));
             BufferedReader input = new BufferedReader(new InputStreamReader(
                     activeSocket.getInputStream(), StandardCharsets.UTF_8))) {

            // Twitch IRC requires PASS before NICK.
            send(output, "PASS oauth:" + GiveawayConfig.oauthToken);
            send(output, "NICK " + GiveawayConfig.botUsername.toLowerCase(Locale.ROOT));
            send(output, "CAP REQ :twitch.tv/tags twitch.tv/commands");
            send(output, "JOIN #" + GiveawayConfig.channel.toLowerCase(Locale.ROOT));
            status = "Authenticating...";

            while (requested.get() && !activeSocket.isClosed()) {
                final String line;
                try {
                    line = input.readLine();
                } catch (SocketTimeoutException timeout) {
                    // A quiet chat is normal. Twitch will send PING keepalives.
                    continue;
                }

                if (line == null) {
                    throw new IOException("Twitch closed the connection.");
                }

                if (line.startsWith("PING")) {
                    String payload = line.length() > 5 ? line.substring(5) : ":tmi.twitch.tv";
                    send(output, "PONG " + payload);
                    continue;
                }

                if (line.contains("Login authentication failed")
                        || line.contains("Improperly formatted auth")) {
                    throw new IOException("Twitch rejected the token or bot username. Check the config.");
                }

                if (line.contains(" 001 ")) {
                    status = "Connected";
                    error = "";
                    GiveawayManager.setConnectionEvent("Connected to #" + GiveawayConfig.channel);
                    continue;
                }

                if (line.contains(" NOTICE ")) {
                    String notice = extractTrailingText(line);
                    if (!notice.isBlank()) {
                        error = notice;
                    }
                    continue;
                }

                int commandIndex = line.indexOf(" PRIVMSG ");
                if (commandIndex < 0) continue;

                int textIndex = line.indexOf(" :", commandIndex);
                if (textIndex < 0) continue;

                String message = line.substring(textIndex + 2).trim();
                Matcher matcher = JOIN_COMMAND.matcher(message);
                if (!matcher.matches()) continue;

                GiveawayManager.JoinResult result = GiveawayManager.add(matcher.group(1));
                if (result.accepted()) {
                    // Keep the in-game chat quiet; the GUI's live count and event line update.
                }
            }
        } finally {
            if (socket == activeSocket) socket = null;
        }

        if (requested.get()) {
            throw new IOException("Twitch connection ended.");
        }
    }

    private static String extractTrailingText(String line) {
        int split = line.indexOf(" :");
        return split >= 0 ? line.substring(split + 2).trim() : "";
    }

    private static void send(BufferedWriter output, String line) throws IOException {
        output.write(line);
        output.write("\r\n");
        output.flush();
    }

    private String friendlyError(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) return "Connection failed. Retrying.";
        return message;
    }

    private void closeSocket() {
        SSLSocket current = socket;
        socket = null;
        if (current != null) {
            try {
                current.close();
            } catch (IOException ignored) {
            }
        }
    }
}
