package primal.basefinder.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;
import primal.basefinder.modules.Category;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Modules;

public class CategoryScreen extends PrimalScreen {
    private final Category category;

    public CategoryScreen(Category category, Screen parent) {
        super(category.title, parent);
        this.category = category;
    }

    @Override
    protected void init() {
        super.init();
        int i = 0;
        for (Module m : Modules.ALL) {
            if (m.category != category) continue;
            int y = rowY(i++);
            if (y < 0) continue;
            PixelButton row = button(m.name, width / 2 - 150, y, 262, b2 -> {
                if (!m.toggleable) client.setScreen(new ModuleScreen(m, this));
                m.toggle();
            });
            if (m.toggleable) row.toggle = () -> m.enabled;
            row.setTooltip(Tooltip.of(Text.literal(m.description)));
            button("...", width / 2 + 116, y, 34, b2 -> client.setScreen(new ModuleScreen(m, this)));
        }
    }
}
