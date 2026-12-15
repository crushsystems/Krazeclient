package me.permaban.cc;

import me.permaban.cc.module.ClickGuiScreen;
import me.permaban.cc.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KrazeClient implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        MODULES.init();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.krazeclient.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (guiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            MODULES.tick();
        });
    }
}
