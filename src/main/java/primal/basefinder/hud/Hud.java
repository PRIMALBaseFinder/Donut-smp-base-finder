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

public final class Hud {
    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) return;
        BlockPos pos = client.player.getBlockPos();
        List<String> lines = new ArrayList<>();
        if (Module.LOGO.enabled) lines.add("PRIMAL");
        if (Module.FPS.enabled) lines.add("FPS " + client.getCurrentFps());
        if (Module.COORDS.enabled) lines.add("XYZ " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (Module.BIOME.enabled) lines.add("Biome " + client.world.getBiome(pos).getKey()
                .map(k -> k.getValue().getPath()).orElse("unknown"));
        if (Module.DIMENSION.enabled) lines.add("Dimension " + client.world.getRegistryKey().getValue().getPath());
        if (Module.BLOCK.enabled && client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos p = hit.getBlockPos();
            lines.add(Registries.BLOCK.getId(client.world.getBlockState(p).getBlock()).getPath()
                    + " @ " + p.getX() + " " + p.getY() + " " + p.getZ());
        }
        for (int i = 0; i < lines.size(); i++) {
            context.drawTextWithShadow(client.textRenderer, lines.get(i), 4, 4 + i * 10,
                    i == 0 && Module.LOGO.enabled ? 0xFFB070FF : 0xFFFFFFFF);
        }
    }
}
