package primal.basefinder.gui;

import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;
import primal.basefinder.modules.Modules;

final class StructureSearch {
    static void run(MinecraftClient client, Consumer<String> status) {
        IntegratedServer server = client.getServer();
        if (server == null || client.player == null) {
            status.accept("Servers do not send structure data");
            return;
        }
        Map<String, TagKey<Structure>> tags = Map.of("Village", StructureTags.VILLAGE,
                "Mineshaft", StructureTags.MINESHAFT, "Shipwreck", StructureTags.SHIPWRECK,
                "Ruined portal", StructureTags.RUINED_PORTAL, "Ocean ruin", StructureTags.OCEAN_RUIN);
        BlockPos from = client.player.getBlockPos();
        var dimension = client.world.getRegistryKey();
        status.accept("Searching...");
        server.execute(() -> {
            ServerWorld world = server.getWorld(dimension);
            if (world == null) return;
            tags.forEach((name, tag) -> {
                if (!Modules.STRUCTURES.flag(name)) return;
                BlockPos p = world.locateStructure(tag, from, 50, false);
                String text = p == null ? name + ": none nearby" : name + " at " + p.getX() + " " + p.getZ()
                        + " (" + (int) Math.hypot(p.getX() - from.getX(), p.getZ() - from.getZ()) + "m)";
                client.execute(() -> {
                    status.accept(text);
                    if (client.player != null) client.player.sendMessage(net.minecraft.text.Text.literal(text), false);
                });
            });
        });
    }
}
