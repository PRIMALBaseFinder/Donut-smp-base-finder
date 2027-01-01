package primal.basefinder.gui;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import primal.basefinder.modules.Category;
import primal.basefinder.modules.Modules;

public class PixelButton extends ClickableWidget {
    private final Consumer<PixelButton> action;
    BooleanSupplier toggle;
    Category card;
    private float hover;
    private long last = System.currentTimeMillis();

    PixelButton(int x, int y, int w, int h, Text text, Consumer<PixelButton> action) {
        super(x, y, w, h, text);
        this.action = action;
    }

    @Override
    public void onClick(Click click, boolean doubled) { action.accept(this); }

    static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) {
            out |= (int) ((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * t) << s;
        }
        return out;
    }

    /** Square bevelled block with notched corners. */
    static void block(DrawContext c, int x, int y, int w, int h, int face, int edge) {
        c.fill(x + 1, y, x + w - 1, y + h, edge);
        c.fill(x, y + 1, x + w, y + h - 1, edge);
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, face);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, mix(face, 0xFFFFFFFF, 0.18f));
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, mix(face, 0xFF000000, 0.4f));
    }

    @Override
    protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float step = Modules.GUI.flag("Animations") ? (now - last) / 120f : 1f;
        last = now;
        hover = Math.max(0, Math.min(1, hover + (isHovered() ? step : -step)));
        int accent = Modules.GUI.argb("Accent colour");
        boolean on = toggle != null && toggle.getAsBoolean();
        var font = MinecraftClient.getInstance().textRenderer;
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        int face = mix(0xFF26262E, accent, hover * 0.22f + (on ? 0.12f : 0));
        block(c, x, y, w, h, face, mix(0xFF08080A, accent, hover));
        if (card != null) {
            int lift = Math.round(hover * 2);
            c.drawTexture(RenderPipelines.GUI_TEXTURED,
                    Identifier.of("primalbasefinder", "textures/" + card.icon + ".png"),
                    x + w / 2 - 16, y + 7 - lift, 0, 0, 32, 32, 32, 32);
            c.drawCenteredTextWithShadow(font, getMessage(), x + w / 2, y + h - 15, 0xFFFFFFFF);
        } else if (toggle != null) {
            if (on) c.fill(x + 2, y + 2, x + 4, y + h - 3, accent);
            c.drawTextWithShadow(font, getMessage(), x + 9, y + (h - 9) / 2, on ? 0xFFFFFFFF : 0xFFA0A0A8);
            int sx = x + w - 30, sy = y + h / 2 - 6;
            block(c, sx, sy, 24, 12, on ? mix(accent, 0xFF000000, 0.25f) : 0xFF141418, 0xFF08080A);
            block(c, on ? sx + 13 : sx + 1, sy + 1, 10, 10, on ? 0xFFFFFFFF : 0xFF707078, 0xFF08080A);
        } else {
            c.drawCenteredTextWithShadow(font, getMessage(), x + w / 2, y + (h - 9) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }
}
