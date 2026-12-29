package dev.silver.donutgiveaway;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class GiveawayScreen extends Screen {
    private static final TwitchChat TWITCH = new TwitchChat();
    private static final int WATERMELON = 0xFF174B36;
    private static final int GREEN = 0xFF2D8B57;
    private static final int RED = 0xFFE65A62;
    private static final int CREAM = 0xFFFFF1D6;
    private static final int PINK = 0xFFFF8D9B;

    public GiveawayScreen() {
        super(Component.literal("Donut Giveaway"));
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(190, this.width / 2 - 14);
        int gap = 8;
        int left = this.width / 2 - buttonWidth - gap / 2;
        int right = this.width / 2 + gap / 2;
        int y = this.height - 92;

        addRenderableWidget(Button.builder(Component.literal("Connect Twitch"), b -> TWITCH.connect())
                .bounds(left, y, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Disconnect"), b -> TWITCH.disconnect())
                .bounds(right, y, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Start Giveaway"), b -> GiveawayManager.start())
                .bounds(left, y + 25, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close + Pick Winner"), b -> {
                    GiveawayManager.stop();
                    DonutGiveawayClient.notifyInGame(GiveawayManager.pickWinner());
                }).bounds(right, y + 25, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Clear Entries"), b -> GiveawayManager.clear())
                .bounds(left, y + 50, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(right, y + 50, buttonWidth, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int center = this.width / 2;
        graphics.centeredText(this.font, this.title, center, 14, CREAM);
        graphics.centeredText(this.font, Component.literal("WATERMELON GIVEAWAY CONTROL PANEL"),
                center, 29, PINK);

        String connection = "Twitch: " + TWITCH.getStatus() + "  |  #" + GiveawayConfig.channel;
        graphics.centeredText(this.font, Component.literal(connection), center, 47,
                TWITCH.isConnected() ? 0xFF9CFFB3 : 0xFFFFC1A8);

        String state = GiveawayManager.isActive() ? "OPEN" : "CLOSED";
        graphics.centeredText(this.font,
                Component.literal("GIVEAWAY " + state + "     ENTRIES: " + GiveawayManager.count()),
                center, 62, GiveawayManager.isActive() ? 0xFF9CFFB3 : CREAM);

        graphics.centeredText(this.font, Component.literal("Twitch chat command: !join Steve"),
                center, 79, CREAM);

        int listTop = 96;
        int maxRows = Math.max(1, Math.min(7, (this.height - 205) / 12));
        List<String> entries = GiveawayManager.entries();
        graphics.centeredText(this.font, Component.literal("ENTRANTS"), center, listTop, PINK);

        if (entries.isEmpty()) {
            graphics.centeredText(this.font, Component.literal("No entries yet — start the giveaway to accept joins."),
                    center, listTop + 16, CREAM);
        } else {
            int shown = Math.min(entries.size(), maxRows);
            for (int i = 0; i < shown; i++) {
                String row = (i + 1) + ". " + entries.get(i);
                graphics.centeredText(this.font, Component.literal(row), center, listTop + 14 + i * 12, CREAM);
            }
            if (entries.size() > shown) {
                graphics.centeredText(this.font,
                        Component.literal("... and " + (entries.size() - shown) + " more"),
                        center, listTop + 14 + shown * 12, 0xFFFFD18B);
            }
        }

        String event = GiveawayManager.getLastEvent();
        if (event.length() > 72) event = event.substring(0, 69) + "...";
        graphics.centeredText(this.font, Component.literal(event), center, this.height - 111, 0xFFFFD18B);

        if (!TWITCH.getError().isBlank()) {
            String error = TWITCH.getError();
            if (error.length() > 90) error = error.substring(0, 87) + "...";
            graphics.centeredText(this.font, Component.literal(error), center, this.height - 101, RED);
        }
    }
}
