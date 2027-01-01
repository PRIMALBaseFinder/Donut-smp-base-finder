package primal.basefinder;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import primal.basefinder.config.Config;
import primal.basefinder.gui.MainScreen;
import primal.basefinder.modules.Cheats;
import primal.basefinder.hud.Hud;
import primal.basefinder.modules.Freecam;
import primal.basefinder.modules.Fullbright;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Modules;
import primal.basefinder.rendering.WorldHighlights;

public class BaseFinderClient implements ClientModInitializer {
    public static KeyBinding menuKey;
    private final Set<Module> held = new HashSet<>();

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
            for (Module m : Modules.ALL) {
                boolean down = client.currentScreen == null && m.key > 0
                        && InputUtil.isKeyPressed(client.getWindow(), m.key);
                if (!down) held.remove(m);
                else if (held.add(m)) m.toggle();
            }
            Freecam.tick(client);
            Cheats.tick(client);
            Fullbright.tick(client);
            WorldHighlights.tick(client);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            Freecam.stop(client);
            WorldHighlights.clear();
        }));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            Fullbright.restore(client);
            Cheats.restore(client);
            Config.save();
        });
        HudElementRegistry.addLast(Identifier.of("primalbasefinder", "hud"), (context, tick) -> Hud.render(context));
    }
}
