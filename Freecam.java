package primal.basefinder.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Freecam {
    public static boolean active;
    public static Vec3d pos = Vec3d.ZERO;
    public static float yaw, pitch;
    private static ClientPlayerEntity owner;
    private static ClientWorld world;
    private static boolean culling;
    private static long last;

    public static void tick(MinecraftClient client) {
        boolean wanted = Modules.FREECAM.enabled && client.player != null && client.player.isAlive();
        if (active && (client.player != owner || client.world != world || !wanted)) {
            stop(client);
        } else if (!active && wanted) {
            owner = client.player;
            world = client.world;
            pos = owner.getEyePos();
            yaw = owner.getYaw();
            pitch = owner.getPitch();
            culling = client.chunkCullingEnabled;
            client.chunkCullingEnabled = false;
            last = System.nanoTime();
            active = true;
        }
    }

    public static void stop(MinecraftClient client) {
        Modules.FREECAM.enabled = false;
        if (!active) return;
        active = false;
        client.chunkCullingEnabled = culling;
        owner = null;
        world = null;
    }

    public static void look(double dx, double dy) {
        float s = (float) (0.15 * Modules.FREECAM.value("Sensitivity"));
        yaw += (float) dx * s;
        pitch = MathHelper.clamp(pitch + (float) dy * s, -90, 90);
    }

    /** Called once per frame from the camera. */
    public static void move() {
        MinecraftClient client = MinecraftClient.getInstance();
        long now = System.nanoTime();
        double seconds = Math.min((now - last) / 1.0e9, 0.1);
        last = now;
        if (client.currentScreen != null) return;
        GameOptions o = client.options;
        double forward = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double side = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
        double up = (o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0);
        double rad = Math.toRadians(yaw);
        double speed = Modules.FREECAM.value("Camera speed") * seconds
                * (o.sprintKey.isPressed() ? Modules.FREECAM.value("Sprint boost") : 1);
        pos = pos.add((-Math.sin(rad) * forward + Math.cos(rad) * side) * speed, up * speed,
                (Math.cos(rad) * forward + Math.sin(rad) * side) * speed);
    }
}
