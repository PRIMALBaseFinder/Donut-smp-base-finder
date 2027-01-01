package primal.basefinder.hud;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Modules;
import primal.basefinder.rendering.WorldHighlights;

public final class Hud {
    public static final List<Module> ELEMENTS = List.of(Modules.LOGO, Modules.FPS, Modules.COORDS, Modules.BIOME,
            Modules.DIMENSION, Modules.BLOCK_INFO, Modules.WORLD_INFO, Modules.ENABLED);

    public static List<String> lines(Module m) {
        MinecraftClient c = MinecraftClient.getInstance();
        List<String> out = new ArrayList<>();
        BlockPos p = c.player.getBlockPos();
        if (m == Modules.LOGO) out.add("PRIMAL");
        else if (m == Modules.FPS) out.add("FPS " + c.getCurrentFps());
        else if (m == Modules.COORDS) out.add("XYZ " + p.getX() + " " + p.getY() + " " + p.getZ());
        else if (m == Modules.BIOME) out.add("Biome " + c.world.getBiome(p).getKey()
                .map(k -> k.getValue().getPath()).orElse("unknown"));
        else if (m == Modules.DIMENSION) out.add("Dimension " + c.world.getRegistryKey().getValue().getPath());
        else if (m == Modules.BLOCK_INFO) {
            if (c.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos b = hit.getBlockPos();
                var block = c.world.getBlockState(b).getBlock();
                out.add(block.getName().getString() + " (" + Registries.BLOCK.getId(block).getPath() + ")");
                out.add("at " + b.getX() + " " + b.getY() + " " + b.getZ());
            }
        } else if (m == Modules.WORLD_INFO) {
            out.add("Day " + c.world.getTimeOfDay() / 24000);
            out.add(c.world.isRaining() ? "Raining" : "Clear");
        } else if (m == Modules.ENABLED) {
            Modules.ALL.stream().filter(x -> x.toggleable && x.enabled && !ELEMENTS.contains(x))
                    .forEach(x -> out.add(x.name));
            if (Modules.FINDER.enabled && Modules.FINDER.flag("Coordinates") && WorldHighlights.nearest != null) {
                BlockPos n = WorldHighlights.nearest;
                out.add("Nearest: " + n.getX() + " " + n.getY() + " " + n.getZ());
            }
        }
        return out;
    }

    public static void render(DrawContext context) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null || c.options.hudHidden) return;
        float scale = (float) Modules.HUD.value("Text scale");
        for (Module m : ELEMENTS) {
            if (!m.enabled) continue;
            List<String> lines = lines(m);
            context.getMatrices().pushMatrix();
            context.getMatrices().translate((float) m.value("X"), (float) m.value("Y"));
            context.getMatrices().scale(scale, scale);
            int color = m == Modules.LOGO ? Modules.GUI.argb("Accent colour") : Modules.HUD.argb("Text colour");
            if (Modules.HUD.flag("Background") && !lines.isEmpty()) {
                int w = lines.stream().mapToInt(c.textRenderer::getWidth).max().orElse(0);
                context.fill(-3, -2, w + 3, lines.size() * 10, 0x90101014);
                context.fill(-3, -2, -2, lines.size() * 10, Modules.GUI.argb("Accent colour"));
            }
            for (int i = 0; i < lines.size(); i++) {
                context.drawText(c.textRenderer, lines.get(i), 0, i * 10, color, Modules.HUD.flag("Text shadow"));
            }
            context.getMatrices().popMatrix();
        }
    }
}
