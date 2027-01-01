package primal.basefinder.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import primal.basefinder.BaseFinderClient;
import primal.basefinder.config.Config;
import primal.basefinder.modules.Modules;

abstract class PrimalScreen extends Screen {
    private final Screen parent;
    private final long opened = System.currentTimeMillis();
    protected int scroll;

    PrimalScreen(String title, Screen parent) {
        super(Text.literal(title));
        this.parent = parent;
    }

    PixelButton button(String label, int x, int y, int w, Consumer<PixelButton> action) {
        return addDrawableChild(new PixelButton(x, y, w, 20, Text.literal(label), action));
    }

    TextFieldWidget field(int x, int y, int w, String text, String hint) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, x, y, w, 20, Text.literal(hint));
        f.setMaxLength(256);
        f.setText(text);
        return addDrawableChild(f);
    }

    private int rows;

    /** Rows outside the panel are skipped; the mouse wheel changes which are shown. */
    int rowY(int index) {
        rows = Math.max(rows, index + 1);
        int y = 56 + (index - scroll) * 24;
        return index >= scroll && y <= height - 52 ? y : -1;
    }

    @Override
    protected void init() {
        button("X", width / 2 + 135, 18, 20, b -> client.setScreen(null));
        if (parent != null) button("< MAIN MENU", width / 2 - 155, 18, 85, b -> client.setScreen(new MainScreen()));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        float fade = Modules.GUI.flag("Animations")
                ? Math.min(1f, (System.currentTimeMillis() - opened) / 160f) : 1f;
        int alpha = (int) (255 * fade * Modules.GUI.value("Opacity"));
        int accent = Modules.GUI.argb("Accent colour");
        int base = Modules.GUI.argb("Background colour") & 0xFFFFFF;
        int left = width / 2 - 165, right = left + 330, bottom = height - 8;
        context.fill(0, 0, width, height, (int) (120 * fade) << 24);
        context.fill(left - 3, 7, right + 3, bottom + 3, alpha << 24);
        context.fill(left - 2, 8, right + 2, bottom + 2, alpha << 24 | accent & 0xFFFFFF);
        context.fill(left, 10, right, bottom, alpha << 24 | base);
        for (int y = 48; y < bottom - 4; y += 8) {
            for (int x = left + 4 + (y / 8 % 2) * 4; x < right - 4; x += 8) {
                context.fill(x, y, x + 1, y + 1, 0x18FFFFFF);
            }
        }
        context.fill(left, 10, right, 45, 0x70000000);
        context.fill(left, 45, right, 47, accent);
        if (rows > 0 && scroll > 0) context.drawCenteredTextWithShadow(textRenderer, "^", width / 2, 48, accent);
        if (rows > 0 && 56 + (rows - 1 - scroll) * 24 > height - 52) {
            context.drawCenteredTextWithShadow(textRenderer, "v", width / 2, height - 30, accent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 24, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        int max = Math.max(0, rows - Math.max(1, (height - 108) / 24 + 1));
        int next = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
        if (next != scroll) {
            scroll = next;
            clearAndInit();
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        boolean typing = getFocused() instanceof TextFieldWidget;
        if (!typing && BaseFinderClient.menuKey.matchesKey(input)) {
            client.setScreen(null);
            return true;
        }
        if (input.isEscape() && parent != null) {
            client.setScreen(parent);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() { Config.autosave(); }

    @Override
    public boolean shouldPause() { return false; }
}
