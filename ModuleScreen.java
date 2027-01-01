package primal.basefinder.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import primal.basefinder.BaseFinderClient;
import primal.basefinder.config.Config;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Modules;
import primal.basefinder.modules.Setting;

public class ModuleScreen extends PrimalScreen {
    private static final int[] PALETTE = {0xFFB070FF, 0xFFFFB000, 0xFF40E070, 0xFF40D0FF, 0xFFFF5050,
            0xFFFFFFFF, 0xFFFF70C0, 0xFF141418};
    private static final String[] NAMES = {"Purple", "Gold", "Green", "Cyan", "Red", "White", "Pink", "Dark"};
    private final Module module;
    private int capturing; // 0 none, 1 module key, 2 menu key
    private String message = "";
    private int row;

    ModuleScreen(Module module, Screen parent) {
        super(module.name, parent);
        this.module = module;
    }

    @Override
    protected void init() {
        super.init();
        row = 0;
        for (Setting s : module.settings.values()) {
            if (s.name.equals("X") || s.name.equals("Y")) continue;
            int y = rowY(row++);
            if (y < 0) continue;
            if (s.initial instanceof Double) {
                button("-", width / 2 - 130, y, 20, b -> step(s, -s.step));
                button(s.name + ": " + Math.round((Double) s.value * 10) / 10.0, width / 2 - 107, y, 214, b -> {});
                button("+", width / 2 + 110, y, 20, b -> step(s, s.step));
            } else if (s.initial instanceof String) {
                field(width / 2 - 130, y, 260, (String) s.value, s.name).setChangedListener(t -> s.value = t);
            } else {
                button(describe(s), width / 2 - 130, y, 260, b -> {
                    if (s.value instanceof Boolean on) s.value = !on;
                    else s.value = next((Integer) s.value);
                    b.setMessage(Text.literal(describe(s)));
                });
            }
        }
        if (module.toggleable) {
            add(capturing == 1 ? "Press a key (Delete clears)" : "Keybind: " + keyName(module.key),
                    () -> { capturing = 1; clearAndInit(); });
        }
        if (module == Modules.KEYBINDS) {
            add(capturing == 2 ? "Press a key" : "Menu key: "
                    + BaseFinderClient.menuKey.getBoundKeyLocalizedText().getString(),
                    () -> { capturing = 2; clearAndInit(); });
        }
        if (module == Modules.MARKERS) add("Manage markers", () -> client.setScreen(new MarkerScreen(this)));
        if (module == Modules.STRUCTURES) add("Locate selected", () -> StructureSearch.run(client, t -> message = t));
        if (Hudlike.is(module) || module == Modules.HUD) {
            add("Move HUD elements", () -> client.setScreen(new HudEditScreen(this)));
        }
        if (module == Modules.CONFIG) {
            add("Save now", () -> { Config.save(); message = "Saved"; });
            add("Load from disk", () -> { Config.load(); clearAndInit(); });
            add("Reset settings", () -> { Config.reset(); clearAndInit(); });
        }
    }

    private void add(String label, Runnable action) {
        int y = rowY(row++);
        if (y >= 0) button(label, width / 2 - 130, y, 260, b -> action.run());
    }

    private void step(Setting s, double by) {
        double v = Math.max(s.min, Math.min(s.max, (Double) s.value + by));
        s.value = Math.round(v * 100) / 100.0;
        clearAndInit();
    }

    private static int next(int color) {
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] == color) return PALETTE[(i + 1) % PALETTE.length];
        }
        return PALETTE[0];
    }

    private static String describe(Setting s) {
        if (s.value instanceof Boolean on) return s.name + ": " + (on ? "ON" : "OFF");
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] == (Integer) s.value) return s.name + ": " + NAMES[i];
        }
        return s.name + ": Custom";
    }

    private static String keyName(int key) {
        return key <= 0 ? "none" : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (capturing == 0) return super.keyPressed(input);
        if (!input.isEscape()) {
            if (capturing == 2) {
                BaseFinderClient.menuKey.setBoundKey(InputUtil.fromKeyCode(input));
                KeyBinding.updateKeysByCode();
                client.options.write();
            } else {
                module.key = input.key() == 261 ? 0 : input.key();
                message = conflict(input);
            }
        }
        capturing = 0;
        clearAndInit();
        return true;
    }

    private String conflict(KeyInput input) {
        if (module.key == 0) return "";
        for (Module m : Modules.ALL) {
            if (m != module && m.key == module.key) return "Conflicts with " + m.name;
        }
        for (KeyBinding k : client.options.allKeys) {
            if (k.matchesKey(input)) return "Conflicts with " + Text.translatable(k.getId()).getString();
        }
        return "";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, message.isEmpty() ? module.description : message,
                width / 2, height - 22, 0xFFAAAAAA);
    }
}
