package primal.basefinder.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import primal.basefinder.config.Config;
import primal.basefinder.config.Marker;

public class MarkerEditScreen extends PrimalScreen {
    private static final int[] COLORS = {0xFFB070FF, 0xFFFFB000, 0xFF40E070, 0xFF40D0FF, 0xFFFF5050};
    private final Marker marker;

    MarkerEditScreen(Marker marker, Screen parent) {
        super("Edit Marker", parent);
        this.marker = marker;
    }

    @Override
    protected void init() {
        super.init();
        field(width / 2 - 130, 56, 260, marker.name, "Name").setChangedListener(t -> marker.name = t);
        field(width / 2 - 130, 80, 260, marker.description, "Description")
                .setChangedListener(t -> marker.description = t);
        button("Change colour", width / 2 - 130, 104, 260, b -> {
            int i = 0;
            while (i < COLORS.length && COLORS[i] != marker.color) i++;
            marker.color = COLORS[(i + 1) % COLORS.length];
            b.setMessage(Text.literal("Colour changed").withColor(marker.color));
        });
        button("Done", width / 2 - 60, 132, 120, b -> client.setScreen(new MarkerScreen(new MainScreen())));
    }

    @Override
    public void removed() { Config.saveMarkers(); }
}
