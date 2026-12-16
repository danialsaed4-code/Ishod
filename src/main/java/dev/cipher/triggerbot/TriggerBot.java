// Java 21 | TriggerBot.java | module: port of ISHODNIK TriggerBot.onTick, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot;

import dev.cipher.triggerbot.clicker.TriggerClicker;
import dev.cipher.triggerbot.sprint.SprintControl;
import dev.cipher.triggerbot.target.TargetFinder;
import dev.cipher.triggerbot.target.TargetType;
import dev.cipher.triggerbot.target.ViewRay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;

import java.util.EnumSet;
import java.util.Set;

public final class TriggerBot {
    /** Read by ClientPlayerEntityMixin: the game may not restart sprint while this is true. */
    public static boolean block_sprint;
    /** Shown in the HUD. */
    public static String state = "";

    /** Start predicting a little before the vanilla 3.0 reach so the crit does not start late. */
    private static final double PREDICT_REACH = 3.2;

    private static final TargetFinder FINDER = new TargetFinder();
    private static final SprintControl SPRINT = new SprintControl();
    private static final TriggerClicker CLICKER = new TriggerClicker(SPRINT);
    private static boolean active_last_tick;
    private static String last_hit = "";

    private TriggerBot() {
    }

    /** START_CLIENT_TICK: sprint bookkeeping and prediction. */
    public static void before_tick(MinecraftClient client) {
        try {
            if (!usable(client)) {
                idle();
                return;
            }
            active_last_tick = true;
            TBConfig config = TBConfig.get();
            ClientPlayerEntity player = client.player;

            SPRINT.tick(client);
            CLICKER.update_critical_settings(config.onlyCritical, config.smartCritical);

            Set<TargetType> types = selected_types(config);
            for (Entity entity : client.world.getEntities()) {
                if (entity == player || !FINDER.has_access_target(entity, types)) continue;
                if (ViewRay.hits(player, entity, PREDICT_REACH)) {
                    CLICKER.predict_critical(client);
                    break;
                }
            }
            block_sprint = SPRINT.blocking();
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    /** END_CLIENT_TICK: the attack, after this tick's movement and packets. */
    public static void after_tick(MinecraftClient client) {
        try {
            boolean server_sprint = client.player != null && client.player.isSprinting();
            if (client.player != null) CLICKER.update_fall(client.player);
            if (!usable(client)) {
                idle();
                return;
            }
            TBConfig config = TBConfig.get();
            Entity target = FINDER.get_cross_target(client, selected_types(config));
            if (target != null && CLICKER.on_attack_entity(client, target, server_sprint)) {
                last_hit = config.onlyCritical ? "крит" : "удар";
            }
            block_sprint = SPRINT.blocking();
            state = (config.onlyCritical ? (config.smartCritical ? "умные криты" : "только криты") : "все удары")
                    + (target == null ? " | нет цели" : "")
                    + (last_hit.isEmpty() ? "" : " | был " + last_hit);
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    private static boolean usable(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        return TBConfig.get().enabled
                && player != null
                && client.world != null
                && client.interactionManager != null
                && client.getNetworkHandler() != null
                && client.currentScreen == null
                && !client.isPaused()
                && player.isAlive()
                && !player.isSpectator();
    }

    /** Disabled, paused, in a menu, dead or disconnected: nothing is held and nothing is remembered. */
    private static void idle() {
        if (active_last_tick) {
            SPRINT.reset();
            CLICKER.reset();
            active_last_tick = false;
        }
        block_sprint = false;
        state = "";
        last_hit = "";
    }

    private static void fail(RuntimeException error) {
        System.err.println("[triggerbot] " + error);
        SPRINT.reset();
        block_sprint = false;
    }

    private static Set<TargetType> selected_types(TBConfig config) {
        EnumSet<TargetType> types = EnumSet.noneOf(TargetType.class);
        if (config.attackPlayers) types.add(TargetType.PLAYER);
        if (config.attackMobs) types.add(TargetType.MOB);
        if (config.attackAnimals) types.add(TargetType.ANIMAL);
        if (config.attackStands) types.add(TargetType.STAND);
        return types;
    }
}
