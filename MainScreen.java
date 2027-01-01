package primal.basefinder.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import primal.basefinder.modules.Category;
import primal.basefinder.modules.Modules;

public class MainScreen extends PrimalScreen {
    public MainScreen() { super("PRIMAL BASEFINDER  0.3.0  -  1.21.11", null); }

    @Override
    protected void init() {
        super.init();
        for (Category c : Category.values()) {
            int i = c.ordinal();
            int x = i < 3 ? width / 2 - 154 + i * 104 : width / 2 - 102 + (i - 3) * 104;
            PixelButton card = addDrawableChild(new PixelButton(x, i < 3 ? 56 : 116, 100, 56,
                    Text.literal(c.title), b -> client.setScreen(new CategoryScreen(c, this))));
            card.card = c;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        long on = Modules.ALL.stream().filter(m -> m.toggleable && m.enabled).count();
        context.drawCenteredTextWithShadow(textRenderer,
                "FPS " + client.getCurrentFps() + "  |  " + on + " enabled  |  Ready", width / 2, height - 22,
                0xFFAAAAB4);
    }
}
