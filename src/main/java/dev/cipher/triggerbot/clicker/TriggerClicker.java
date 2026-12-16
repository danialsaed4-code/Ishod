// Java 21 | TriggerClicker.java | port of ISHODNIK clicker/TriggerClicker, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.clicker;

import dev.cipher.triggerbot.sprint.SprintControl;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.function.LongSupplier;

public final class TriggerClicker {
    private final CooldownClicker cooldown;
    private final AttackCritical attack_critical;
    private final FallTracker fall = new FallTracker();
    private boolean only_critical;
    private boolean smart_critical;

    public TriggerClicker(SprintControl sprint) {
        this(sprint, new CooldownClicker());
    }

    TriggerClicker(SprintControl sprint, LongSupplier clock) {
        this(sprint, new CooldownClicker(clock));
    }

    private TriggerClicker(SprintControl sprint, CooldownClicker cooldown) {
        this.cooldown = cooldown;
        this.attack_critical = new AttackCritical(sprint);
    }

    public void update_critical_settings(boolean only_critical, boolean smart_critical) {
        this.only_critical = only_critical;
        this.smart_critical = smart_critical;
    }

    public void update_fall(ClientPlayerEntity player) {
        fall.update(player);
    }

    public void reset_click_time() {
        cooldown.reset_click_time();
    }

    public void reset() {
        fall.reset();
        cooldown.reset_click_time();
    }

    /** A target is about to come into reach: drop sprint now so the crit is possible when it does. */
    public void predict_critical(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (can_attack(client, player) || has_distance_fix(player)) attack_critical.pre_critical(player);
    }

    /** @return true if attackEntity was called. */
    public boolean on_attack_entity(MinecraftClient client, Entity entity, boolean server_sprint) {
        ClientPlayerEntity player = client.player;
        if (can_attack(client, player) || has_distance_fix(player)) attack_critical.pre_critical(player);

        if (!can_attack(client, player)) return false;
        if (attack_critical.is_sprinting(player, server_sprint)) return false;

        cooldown.reset_click_time();
        client.interactionManager.attackEntity(player, entity);
        player.swingHand(Hand.MAIN_HAND);
        return true;
    }

    private boolean can_attack(MinecraftClient client, ClientPlayerEntity player) {
        if (!cooldown.is_cooldown_passed(player)) return false;

        boolean no_restrict = !has_movement_restrictions(client, player);
        if (smart_critical && only_critical) {
            if (no_restrict) return can_crit(player) || player.isOnGround();
            return true;
        }
        if (only_critical && no_restrict) return can_crit(player);
        return true;
    }

    private boolean has_movement_restrictions(MinecraftClient client, ClientPlayerEntity player) {
        return player.hasStatusEffect(StatusEffects.BLINDNESS)
                || player.hasStatusEffect(StatusEffects.LEVITATION)
                || in_cobweb(client, player)
                || player.isSubmergedInWater()
                || player.isInLava()
                || player.isClimbing()
                || player.getPose() == EntityPose.SWIMMING
                || player.getPose() == EntityPose.FALL_FLYING
                || player.hasVehicle()
                || player.getAbilities().flying;
    }

    private boolean can_crit(ClientPlayerEntity player) {
        return !player.isOnGround() && fall.distance(player) > 0.0;
    }

    private boolean has_distance_fix(ClientPlayerEntity player) {
        return !player.isOnGround() && fall.distance(player) < 0.0001;
    }

    private static boolean in_cobweb(MinecraftClient client, ClientPlayerEntity player) {
        Box box = player.getBoundingBox().expand(-1.0E-3);
        for (int x = (int) Math.floor(box.minX); x <= (int) Math.floor(box.maxX); x++) {
            for (int y = (int) Math.floor(box.minY); y <= (int) Math.floor(box.maxY); y++) {
                for (int z = (int) Math.floor(box.minZ); z <= (int) Math.floor(box.maxZ); z++) {
                    if (client.world.getBlockState(new BlockPos(x, y, z)).isOf(Blocks.COBWEB)) return true;
                }
            }
        }
        return false;
    }
}
