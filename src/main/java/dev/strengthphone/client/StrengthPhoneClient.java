package dev.strengthphone.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class StrengthPhoneClient implements ClientModInitializer {
    private static KeyBinding openPhoneKey;

    @Override
    public void onInitializeClient() {
        openPhoneKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.strengthphone.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                new net.minecraft.client.option.KeyBinding.Category(net.minecraft.util.Identifier.of("strengthphone", "general"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPhoneKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new PhoneScreen());
                }
            }
        });
    }
}
