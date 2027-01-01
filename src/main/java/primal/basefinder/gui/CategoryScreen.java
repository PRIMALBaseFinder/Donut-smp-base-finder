package primal.basefinder.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import primal.basefinder.config.Config;
import primal.basefinder.modules.Category;
import primal.basefinder.modules.Module;

public class CategoryScreen extends PrimalScreen {
    private final Category category;

    public CategoryScreen(Category category) {
        super(category.title);
        this.category = category;
    }

    @Override
    protected void init() {
        super.init();
        button("< MAIN MENU", width / 2 - 150, 20, 85, b -> client.setScreen(new MainScreen()));
        int y = 52;
        for (Module m : Module.ALL) {
            if (m.category != category) continue;
            button(label(m), width / 2 - 100, y, 200, b -> {
                m.enabled = !m.enabled;
                Config.save();
                b.setMessage(net.minecraft.text.Text.literal(label(m)));
            });
            y += 24;
        }
    }

    private static String label(Module m) { return m.name + ": " + (m.enabled ? "ON" : "OFF"); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        if (Module.ALL.stream().noneMatch(m -> m.category == category)) {
            context.drawCenteredTextWithShadow(textRenderer, "Not built yet", width / 2, 70, 0xFF888888);
        }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.isEscape()) {
            client.setScreen(new MainScreen());
            return true;
        }
        return super.keyPressed(input);
    }
}
