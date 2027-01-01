package primal.basefinder.rendering;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import primal.basefinder.config.Config;
import primal.basefinder.config.Marker;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Modules;

public final class WorldHighlights {
    private record Mark(Box box, int color, String label) {}

    private static final List<Mark> storage = new ArrayList<>();
    private static List<Mark> blocks = new ArrayList<>();
    private static List<Mark> building = new ArrayList<>();
    private static final ArrayDeque<ChunkPos> queue = new ArrayDeque<>();
    public static BlockPos nearest;
    private static BlockPos bestSoFar;
    private static ClientWorld world;
    private static int ticks;

    public static void clear() {
        storage.clear();
        blocks.clear();
        building.clear();
        queue.clear();
        nearest = null;
        world = null;
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) return;
        if (client.world != world) {
            clear();
            world = client.world;
        }
        if (ticks++ % (int) Modules.PERFORMANCE.value("Scan interval (ticks)") == 0) {
            scanStorage(client);
            if (queue.isEmpty()) startBlockPass(client);
        }
        for (int i = 0; i < 4 && !queue.isEmpty(); i++) scanChunk(client, queue.poll());
        try (var scope = client.newGizmoScope()) {
            draw(client);
        }
    }

    private static List<WorldChunk> chunks(MinecraftClient client, double range) {
        List<WorldChunk> out = new ArrayList<>();
        ChunkPos c = client.player.getChunkPos();
        int r = (int) Math.ceil(range / 16);
        for (int x = c.x - r; x <= c.x + r; x++) {
            for (int z = c.z - r; z <= c.z + r; z++) {
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(x, z);
                if (chunk != null) out.add(chunk);
            }
        }
        return out;
    }

    private static void scanStorage(MinecraftClient client) {
        storage.clear();
        Module m = Modules.STORAGE;
        if (!m.enabled && !Modules.CHEST.enabled && !Modules.ENDER.enabled) return;
        double range = m.value("Range");
        for (WorldChunk chunk : chunks(client, range)) {
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                BlockPos p = be.getPos();
                if (!p.isWithinDistance(client.player.getBlockPos(), range)) continue;
                String type;
                boolean show;
                if (be instanceof TrappedChestBlockEntity) {
                    type = "Trapped";
                    show = m.enabled && m.flag("Trapped chests") || Modules.CHEST.enabled;
                } else if (be instanceof ChestBlockEntity) {
                    type = "Chest";
                    show = m.enabled && m.flag("Chests") || Modules.CHEST.enabled;
                } else if (be instanceof EnderChestBlockEntity) {
                    type = "Ender";
                    show = m.enabled && m.flag("Ender chests") || Modules.ENDER.enabled;
                } else if (be instanceof BarrelBlockEntity) {
                    type = "Barrel";
                    show = m.enabled && m.flag("Barrels");
                } else continue;
                if (!show) continue;
                Box box = new Box(p);
                BlockState state = be.getCachedState();
                if (be instanceof ChestBlockEntity && state.contains(ChestBlock.CHEST_TYPE)
                        && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
                    if (state.get(ChestBlock.CHEST_TYPE) == ChestType.RIGHT) continue;
                    box = box.union(new Box(p.offset(ChestBlock.getFacing(state))));
                }
                storage.add(new Mark(box, m.argb(type + " colour"), m.flag("Labels") ? type : null));
            }
        }
    }

    private static Set<String> ids(Module m) {
        Set<String> out = new HashSet<>();
        if (!m.enabled) return out;
        Arrays.stream(m.string("Blocks").split(",")).map(s -> s.trim().toLowerCase()).filter(s -> !s.isEmpty())
                .forEach(s -> out.add(s.contains(":") ? s : "minecraft:" + s));
        return out;
    }

    private static void startBlockPass(MinecraftClient client) {
        blocks = building;
        building = new ArrayList<>();
        nearest = bestSoFar;
        bestSoFar = null;
        if (!Modules.FINDER.enabled && !Modules.BLOCKS.enabled) {
            blocks.clear();
            nearest = null;
            return;
        }
        double r = Math.max(Modules.FINDER.enabled ? Modules.FINDER.value("Radius") : 0,
                Modules.BLOCKS.enabled ? Modules.BLOCKS.value("Radius") : 0);
        chunks(client, r).forEach(c -> queue.add(c.getPos()));
    }

    private static void scanChunk(MinecraftClient client, ChunkPos cp) {
        WorldChunk chunk = client.world.getChunkManager().getWorldChunk(cp.x, cp.z);
        if (chunk == null) return;
        Set<String> find = ids(Modules.FINDER), esp = ids(Modules.BLOCKS);
        BlockPos me = client.player.getBlockPos();
        int max = (int) Modules.PERFORMANCE.value("Max boxes");
        ChunkSection[] sections = chunk.getSectionArray();
        for (int i = 0; i < sections.length; i++) {
            ChunkSection s = sections[i];
            if (s.isEmpty() || !s.hasAny(state -> {
                String id = Registries.BLOCK.getId(state.getBlock()).toString();
                return find.contains(id) || esp.contains(id);
            })) continue;
            int baseY = (client.world.getBottomSectionCoord() + i) * 16;
            for (int n = 0; n < 4096 && building.size() < max; n++) {
                int x = n & 15, z = n >> 4 & 15, y = n >> 8;
                String id = Registries.BLOCK.getId(s.getBlockState(x, y, z).getBlock()).toString();
                boolean f = find.contains(id), e = esp.contains(id);
                if (!f && !e) continue;
                BlockPos p = new BlockPos(cp.getStartX() + x, baseY + y, cp.getStartZ() + z);
                Module m = f && p.isWithinDistance(me, Modules.FINDER.value("Radius")) ? Modules.FINDER
                        : e && p.isWithinDistance(me, Modules.BLOCKS.value("Radius")) ? Modules.BLOCKS : null;
                if (m == null) continue;
                building.add(new Mark(new Box(p), m.argb("Colour"), null));
                if (m == Modules.FINDER && (bestSoFar == null
                        || p.getSquaredDistance(me) < bestSoFar.getSquaredDistance(me))) bestSoFar = p;
            }
        }
    }

    private static void box(Box box, int color, float width) {
        var drawn = GizmoDrawing.box(box, DrawStyle.stroked(color, width));
        if (Modules.VISUAL.flag("Through walls")) drawn.ignoreOcclusion();
    }

    private static void draw(MinecraftClient client) {
        float width = (float) Modules.SEARCH.value("Line width");
        double limit = Modules.SEARCH.value("Visual distance");
        int left = (int) Modules.PERFORMANCE.value("Max boxes");
        for (List<Mark> list : List.of(storage, blocks)) {
            for (Mark mark : list) {
                if (mark.box.getCenter().distanceTo(client.player.getEyePos()) > limit || left-- <= 0) continue;
                box(mark.box, mark.color, width);
                if (mark.label != null) {
                    GizmoDrawing.blockLabel(mark.label, BlockPos.ofFloored(mark.box.getCenter()), 0,
                            mark.color, 0.6f).ignoreOcclusion();
                }
            }
        }
        Module e = Modules.ENTITIES;
        if (e.enabled) {
            for (Entity entity : client.world.getEntities()) {
                if (entity == client.player || entity.isInvisible()
                        || entity.distanceTo(client.player) > e.value("Range")) continue;
                String kind = entity instanceof PlayerEntity ? "Player" : entity instanceof MobEntity ? "Mob" : "Other";
                if (!e.flag(kind.equals("Other") ? "Other" : kind + "s")) continue;
                box(entity.getBoundingBox(), e.argb(kind + " colour"), width);
            }
        }
        if (Modules.OUTLINE.enabled && client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            box(new Box(hit.getBlockPos()).expand(0.003), Modules.OUTLINE.argb("Colour"),
                    (float) Modules.OUTLINE.value("Thickness"));
        }
        if (Modules.MARKERS.enabled && Modules.MARKERS.flag("In-world labels")) {
            for (Marker m : Config.visibleMarkers()) {
                BlockPos p = new BlockPos(m.x, m.y, m.z);
                if (!p.isWithinDistance(client.player.getBlockPos(), limit)) continue;
                box(new Box(p), m.color, width);
                GizmoDrawing.blockLabel(m.name, p, 0, m.color, 0.8f).ignoreOcclusion();
            }
        }
    }
}
