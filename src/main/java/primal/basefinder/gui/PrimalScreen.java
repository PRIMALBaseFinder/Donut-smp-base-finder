package primal.basefinder.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import primal.basefinder.BaseFinderClient;

abstract class PrimalScreen extends Screen {
    PrimalScreen(String title) { super(Text.literal(title)); }

    void button(String label, int x, int y, int w, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), action).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        button("X", width / 2 + 130, 20, 20, b -> close());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 160;
        context.fill(left, 10, left + 320, height - 10, 0xF0141418);
        context.fill(left, 10, left + 320, 12, 0xFF8B4FD8);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 26, 0xFFFFFFFF);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (BaseFinderClient.menuKey.matchesKey(input)) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }
}
