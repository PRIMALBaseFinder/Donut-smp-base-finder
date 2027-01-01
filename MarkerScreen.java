package primal.basefinder.gui;

import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.BlockPos;
import primal.basefinder.config.Config;
import primal.basefinder.config.Marker;

public class MarkerScreen extends PrimalScreen {
    MarkerScreen(Screen parent) { super("Base Markers", parent); }

    @Override
    protected void init() {
        super.init();
        if (client.player == null) return;
        button("+ Marker here", width / 2 - 60, height - 34, 120, b -> {
            Marker m = new Marker();
            BlockPos p = client.player.getBlockPos();
            m.x = p.getX();
            m.y = p.getY();
            m.z = p.getZ();
            m.world = Config.worldId();
            m.dimension = client.world.getRegistryKey().getValue().toString();
            Config.MARKERS.add(m);
            Config.saveMarkers();
            client.setScreen(new MarkerEditScreen(m, this));
        });
        List<Marker> markers = Config.visibleMarkers();
        for (int i = 0; i < markers.size(); i++) {
            Marker m = markers.get(i);
            int y = rowY(i);
            if (y < 0 || y > height - 60) continue;
            int distance = (int) Math.sqrt(client.player.getBlockPos().getSquaredDistance(m.x, m.y, m.z));
            button(m.name + "  " + m.x + " " + m.y + " " + m.z + "  " + distance + "m", width / 2 - 150, y, 255,
                    b -> client.setScreen(new MarkerEditScreen(m, this)));
            button("Del", width / 2 + 110, y, 40, b -> {
                Config.MARKERS.remove(m);
                Config.saveMarkers();
                clearAndInit();
            });
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        if (Config.visibleMarkers().isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "No markers here yet", width / 2, 70, 0xFF888888);
        }
    }
}
