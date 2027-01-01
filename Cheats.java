package primal.basefinder.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import primal.basefinder.mixin.SimpleOptionAccessor;

/** Player cheats run on the built-in server, so they only work in singleplayer. */
public final class Cheats {
    private static boolean flying, sprinting;
    private static Integer fov;

    public static void tick(MinecraftClient client) {
        zoom(client);
        if (client.player == null) {
            flying = false;
            return;
        }
        boolean sprint = Modules.SPRINT.enabled && !Freecam.active && client.currentScreen == null
                && client.options.forwardKey.isPressed();
        if (sprint || sprinting) client.options.sprintKey.setPressed(sprint);
        sprinting = sprint;

        if (!client.isInSingleplayer()) {
            for (Module m : Modules.SINGLEPLAYER) {
                if (!m.enabled) continue;
                m.enabled = false;
                client.player.sendMessage(Text.literal(m.name + " only works in singleplayer"), true);
            }
            return;
        }
        var server = client.getServer();
        var id = client.player.getUuid();
        boolean fly = Modules.FLY.enabled;
        boolean stopFly = flying && !fly;
        flying = fly;
        server.execute(() -> {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null) return;
            if (fly && !p.getAbilities().allowFlying) {
                p.getAbilities().allowFlying = true;
                p.sendAbilitiesUpdate();
            } else if (stopFly && !p.isCreative() && !p.isSpectator()) {
                p.getAbilities().allowFlying = false;
                p.getAbilities().flying = false;
                p.sendAbilitiesUpdate();
            }
            effect(p, Modules.SPEED, StatusEffects.SPEED);
            effect(p, Modules.JUMP, StatusEffects.JUMP_BOOST);
            effect(p, Modules.HASTE, StatusEffects.HASTE);
            effect(p, Modules.BREATHING, StatusEffects.WATER_BREATHING);
            effect(p, Modules.RESISTANCE, StatusEffects.RESISTANCE);
        });
    }

    private static void effect(ServerPlayerEntity p, Module m, RegistryEntry<StatusEffect> type) {
        if (!m.enabled) return;
        int level = m.settings.containsKey("Level") ? (int) m.value("Level") - 1 : 0;
        p.addStatusEffect(new StatusEffectInstance(type, 40, level, false, false, false));
    }

    private static void zoom(MinecraftClient client) {
        if (Modules.ZOOM.enabled) {
            if (fov == null) fov = client.options.getFov().getValue();
            set(client, (int) Modules.ZOOM.value("Zoom FOV"));
        } else {
            restore(client);
        }
    }

    public static void restore(MinecraftClient client) {
        if (fov == null) return;
        set(client, fov);
        fov = null;
    }

    private static void set(MinecraftClient client, Integer v) {
        ((SimpleOptionAccessor) (Object) client.options.getFov()).primal$setValue(v);
    }
}
