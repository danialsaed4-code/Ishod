// Java 21 | FallTracker.java | downward movement since leaving the ground, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.clicker;

import net.minecraft.client.network.ClientPlayerEntity;

/**
 * The original reads Entity.fallDistance only. On some clients that field stays 0 while falling
 * (every crit then reads as "still rising"), so the Y movement is tracked as well and the larger value is used.
 */
public final class FallTracker {
    private float tracked;
    private double last_y = Double.NaN;
    private ClientPlayerEntity player;

    /** Once per tick, after the player moved. */
    public void update(ClientPlayerEntity current) {
        if (current != player) {
            player = current;
            tracked = 0.0F;
            last_y = Double.NaN;
        }
        double y = current.getY();
        if (current.isOnGround()) tracked = 0.0F;
        else if (y < last_y) tracked += (float) (last_y - y);
        last_y = y;
    }

    public double distance(ClientPlayerEntity current) {
        return Math.max(tracked, current.fallDistance);
    }

    public void reset() {
        tracked = 0.0F;
        last_y = Double.NaN;
        player = null;
    }
}
