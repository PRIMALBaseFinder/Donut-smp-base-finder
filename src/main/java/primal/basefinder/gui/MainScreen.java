package primal.basefinder.gui;

import net.minecraft.client.gui.DrawContext;
import primal.basefinder.modules.Category;
import primal.basefinder.modules.Module;

public class MainScreen extends PrimalScreen {
    public MainScreen() { super("PRIMAL BASEFINDER 0.1.0 | 1.21.11"); }

    @Override
    protected void init() {
        super.init();
        Category[] all = Category.values();
        for (int i = 0; i < all.length; i++) {
            Category c = all[i];
            int x = i == 4 ? width / 2 - 65 : width / 2 - 135 + (i % 2) * 140;
            button(c.title, x, 56 + (i / 2) * 28, 130, b -> client.setScreen(new CategoryScreen(c)));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        long on = Module.ALL.stream().filter(m -> m.enabled).count();
        context.drawCenteredTextWithShadow(textRenderer,
                "FPS " + client.getCurrentFps() + " | Enabled " + on + " | Ready", width / 2, height - 26, 0xFFAAAAAA);
    }
}
