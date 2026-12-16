// Java 21 | ViewRay.java | replacement for the ISHODNIK client's MathAngle.rayTrace, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.target;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Does the player's current view ray (eye position, yaw/pitch as the game holds them) pass through
 * the entity's hitbox (bounding box + targeting margin) within `reach` blocks?
 * Coordinates: Minecraft world space, +Y up.
 */
public final class ViewRay {
    private ViewRay() {
    }

    public static boolean hits(ClientPlayerEntity player, Entity entity, double reach) {
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        Box box = entity.getBoundingBox().expand(entity.getTargetingMargin());
        return !Double.isNaN(entry(eye.x, eye.y, eye.z, look.x, look.y, look.z,
                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, reach));
    }

    /** Slab test: distance along the ray to the box (0 if inside), NaN if it misses or is beyond max_t. */
    public static double entry(double ox, double oy, double oz, double dx, double dy, double dz,
                               double min_x, double min_y, double min_z,
                               double max_x, double max_y, double max_z, double max_t) {
        double t_min = 0.0;
        double t_max = max_t;
        double[] origin = {ox, oy, oz};
        double[] dir = {dx, dy, dz};
        double[] lo = {min_x, min_y, min_z};
        double[] hi = {max_x, max_y, max_z};
        for (int axis = 0; axis < 3; axis++) {
            if (!Double.isFinite(origin[axis]) || !Double.isFinite(dir[axis])
                    || !Double.isFinite(lo[axis]) || !Double.isFinite(hi[axis])) return Double.NaN;
            if (Math.abs(dir[axis]) < 1.0E-12) {
                if (origin[axis] < lo[axis] || origin[axis] > hi[axis]) return Double.NaN;
                continue;
            }
            double t1 = (lo[axis] - origin[axis]) / dir[axis];
            double t2 = (hi[axis] - origin[axis]) / dir[axis];
            if (t1 > t2) {
                double swap = t1;
                t1 = t2;
                t2 = swap;
            }
            t_min = Math.max(t_min, t1);
            t_max = Math.min(t_max, t2);
            if (t_min > t_max) return Double.NaN;
        }
        return t_min;
    }
}
