package primal.basefinder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import primal.basefinder.config.Config;
import primal.basefinder.gui.MainScreen;
import primal.basefinder.hud.Hud;

public class BaseFinderClient implements ClientModInitializer {
    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.primalbasefinder.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N,
                KeyBinding.Category.create(Identifier.of("primalbasefinder", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MainScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.of("primalbasefinder", "hud"), (context, tick) -> Hud.render(context));
    }
}
