package dev.strengthphone.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class PhoneScreen extends Screen {
    private enum Page { HOME, MESSAGES, CONTACTS, SETTINGS }
    private Page page = Page.HOME;
    private TextFieldWidget recipient;
    private TextFieldWidget message;
    private String status = "Connected to your Minecraft session";

    private static final int PANEL = 0xF20D1118;
    private static final int PANEL_LIGHT = 0xFF171E29;
    private static final int ACCENT = 0xFF7C9CFF;
    private static final int MUTED = 0xFF9AA7BA;
    private static final int WHITE = 0xFFF4F7FC;

    public PhoneScreen() {
        super(Text.literal("StrengthPhone X"));
    }

    @Override
    protected void init() {
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        clearChildren();
        recipient = null;
        message = null;

        int phoneW = 300;
        int left = (width - phoneW) / 2;
        int top = Math.max(16, (height - 420) / 2);

        if (page == Page.HOME) {
            addRenderableWidget(ButtonWidget.builder(Text.literal("✉  Messages"), b -> {
                page = Page.MESSAGES; rebuildWidgets();
            }).dimensions(left + 24, top + 150, 252, 34).build());
            addRenderableWidget(ButtonWidget.builder(Text.literal("◎  Contacts"), b -> {
                page = Page.CONTACTS; rebuildWidgets();
            }).dimensions(left + 24, top + 192, 120, 34).build());
            addRenderableWidget(ButtonWidget.builder(Text.literal("⚙  Settings"), b -> {
                page = Page.SETTINGS; rebuildWidgets();
            }).dimensions(left + 156, top + 192, 120, 34).build());
        } else {
            addRenderableWidget(ButtonWidget.builder(Text.literal("‹  Home"), b -> {
                page = Page.HOME; rebuildWidgets();
            }).dimensions(left + 18, top + 52, 90, 26).build());

            if (page == Page.MESSAGES) {
                recipient = new TextFieldWidget(textRenderer, left + 24, top + 132, 252, 28,
                        Text.literal("Player username"));
                recipient.setPlaceholder(Text.literal("Player username"));
                recipient.setMaxLength(16);
                addDrawableChild(recipient);

                message = new TextFieldWidget(textRenderer, left + 24, top + 190, 252, 54,
                        Text.literal("Message"));
                message.setPlaceholder(Text.literal("Write a message…"));
                message.setMaxLength(240);
                addDrawableChild(message);

                addRenderableWidget(ButtonWidget.builder(Text.literal("Send via server"), b -> sendMessage())
                        .dimensions(left + 24, top + 258, 252, 32).build());
            }
        }
    }

    private void sendMessage() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || recipient == null || message == null) return;

        String target = recipient.getText().trim();
        String body = message.getText().trim();

        if (!target.matches("[A-Za-z0-9_]{1,16}")) {
            status = "Enter a valid Minecraft username.";
            return;
        }
        if (body.isEmpty()) {
            status = "Write a message first.";
            return;
        }

        // Uses the server's standard /msg command, so it works on vanilla-compatible servers.
        // Incoming messages still arrive through the server's normal chat/private-message system.
        client.player.networkHandler.sendChatCommand("msg " + target + " " + body);
        status = "Message command sent to " + target + ".";
        message.setText("");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int phoneW = 300;
        int phoneH = 420;
        int left = (width - phoneW) / 2;
        int top = Math.max(16, (height - phoneH) / 2);

        // Outer titanium frame and glass body.
        context.fill(left - 4, top - 4, left + phoneW + 4, top + phoneH + 4, 0xFF697486);
        context.fill(left, top, left + phoneW, top + phoneH, PANEL);
        context.fill(left + 1, top + 1, left + phoneW - 1, top + phoneH - 1, 0xFF0B1018);
        context.fill(left + 108, top + 10, left + 192, top + 20, 0xFF020407);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("STRENGTHPHONE X")
                .formatted(Formatting.BOLD, Formatting.WHITE), width / 2, top + 34, WHITE);

        if (page == Page.HOME) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("13:09")
                    .formatted(Formatting.BOLD), width / 2, top + 83, WHITE);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("SATURDAY  •  DECEMBER 26")
                    .formatted(Formatting.GRAY), width / 2, top + 105, MUTED);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("Your world. Your people.")
                    .formatted(Formatting.GRAY), width / 2, top + 130, MUTED);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("APPS")
                    .formatted(Formatting.BOLD), width / 2, top + 226, ACCENT);
        } else {
            String heading = switch (page) {
                case MESSAGES -> "MESSAGES";
                case CONTACTS -> "CONTACTS";
                case SETTINGS -> "SETTINGS";
                default -> "STRENGTHPHONE X";
            };
            context.drawText(textRenderer, Text.literal(heading).formatted(Formatting.BOLD), left + 24, top + 94, WHITE, false);
            if (page == Page.MESSAGES) {
                context.drawText(textRenderer, Text.literal("New message").formatted(Formatting.GRAY), left + 24, top + 116, MUTED, false);
                context.drawText(textRenderer, Text.literal("Private messages use your server's /msg command.")
                        .formatted(Formatting.GRAY), left + 24, top + 164, MUTED, false);
                context.drawText(textRenderer, Text.literal("Keep it respectful. Server rules still apply.")
                        .formatted(Formatting.DARK_GRAY), left + 24, top + 302, MUTED, false);
            } else if (page == Page.CONTACTS) {
                context.drawText(textRenderer, Text.literal("Your contacts will appear here.")
                        .formatted(Formatting.GRAY), left + 24, top + 142, MUTED, false);
            } else if (page == Page.SETTINGS) {
                context.drawText(textRenderer, Text.literal("Appearance  •  Notifications")
                        .formatted(Formatting.GRAY), left + 24, top + 142, MUTED, false);
                context.drawText(textRenderer, Text.literal("More customization is planned.")
                        .formatted(Formatting.DARK_GRAY), left + 24, top + 166, MUTED, false);
            }
        }

        context.fill(left + 18, top + phoneH - 44, left + phoneW - 18, top + phoneH - 43, PANEL_LIGHT);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status).formatted(Formatting.GRAY),
                width / 2, top + phoneH - 30, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
