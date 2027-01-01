package primal.basefinder.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import primal.basefinder.hud.Hud;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Setting;

public class HudEditScreen extends PrimalScreen {
    private Module dragging;

    HudEditScreen(Screen parent) { super("Drag HUD elements, Escape when done", parent); }

    @Override
    protected void init() {}

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        for (Module m : Hud.ELEMENTS) {
            if (!m.enabled) continue;
            int x = (int) m.value("X"), y = (int) m.value("Y");
            context.fill(x - 2, y - 2, x + 60, y + 10, 0x60B070FF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : Hud.ELEMENTS) {
            double dx = click.x() - m.value("X"), dy = click.y() - m.value("Y");
            if (m.enabled && dx >= -2 && dx < 60 && dy >= -2 && dy < 10) {
                dragging = m;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging == null) return false;
        set(dragging.settings.get("X"), click.x(), width - 20);
        set(dragging.settings.get("Y"), click.y(), height - 10);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return true;
    }

    private static void set(Setting s, double v, int max) { s.value = (double) Math.round(Math.max(0, Math.min(max, v))); }
}
