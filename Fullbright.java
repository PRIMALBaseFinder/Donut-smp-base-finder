package primal.basefinder.modules;

import net.minecraft.client.MinecraftClient;
import primal.basefinder.mixin.SimpleOptionAccessor;

public final class Fullbright {
    private static Double previous;

    public static void tick(MinecraftClient client) {
        if (!Modules.FULLBRIGHT.enabled) {
            restore(client);
            return;
        }
        if (previous == null) previous = client.options.getGamma().getValue();
        set(client, Modules.FULLBRIGHT.value("Brightness"));
    }

    public static void restore(MinecraftClient client) {
        if (previous == null) return;
        set(client, previous);
        previous = null;
    }

    private static void set(MinecraftClient client, Double v) {
        ((SimpleOptionAccessor) (Object) client.options.getGamma()).primal$setValue(v);
    }
}
