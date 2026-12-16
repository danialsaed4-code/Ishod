// Java 21 | TargetFinder.java | port of ISHODNIK target/TargetFinder, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.target;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Set;

public final class TargetFinder {
    /** Entity under the vanilla crosshair, if it is one of the selected types and still valid. */
    public Entity get_cross_target(MinecraftClient client, Set<TargetType> types) {
        if (client.crosshairTarget instanceof EntityHitResult hit) {
            Entity entity = hit.getEntity();
            if (entity != client.player && has_access_target(entity, types)) return entity;
        }
        return null;
    }

    public boolean has_access_target(Entity entity, Set<TargetType> types) {
        if (entity == null || entity.isRemoved() || !entity.isAlive()) return false;
        for (TargetType type : types) {
            if (matches(entity, type)) return true;
        }
        return false;
    }

    // MOB excludes animals here so that every toggle is independent (in the original, MobEntity also matched animals).
    private static boolean matches(Entity entity, TargetType type) {
        return switch (type) {
            case PLAYER -> entity instanceof PlayerEntity player && !player.isSpectator();
            case MOB -> entity instanceof MobEntity && !(entity instanceof AnimalEntity);
            case ANIMAL -> entity instanceof AnimalEntity;
            case STAND -> entity instanceof ArmorStandEntity;
        };
    }
}
