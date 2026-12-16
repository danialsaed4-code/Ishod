// Java 21 | SprintControl.java | port of ISHODNIK sprint/SprintControl, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.sprint;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Drops sprint for a crit and gives it back afterwards.
 * Timeline (same as the original): request in tick N -> sprint off in N and N+1 -> restored in N+2.
 * `blocking()` is read by ClientPlayerEntityMixin so the game cannot restart sprint inside those ticks.
 * The original tracked the server's sprint state from outgoing packets; here the attack runs at the end
 * of the tick, after the player's own packets were sent, so ClientPlayerEntity#isSprinting is that state.
 */
public final class SprintControl {
    private int reset_ticks;
    private boolean blocking;
    private boolean restore_pending;

    public boolean blocking() {
        return blocking;
    }

    /** Start of every client tick, before any request of this tick. */
    public void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            reset();
            return;
        }
        if (reset_ticks > 0) {
            player.setSprinting(false);
            blocking = true;
            reset_ticks--;
        } else {
            blocking = false;
            if (restore_pending) {
                restore_pending = false;
                if (client.options.forwardKey.isPressed() && !player.isSneaking() && !player.isUsingItem()) {
                    player.setSprinting(true);
                }
            }
        }
    }

    public void request_reset(ClientPlayerEntity player) {
        reset_ticks = 1;
        blocking = true;
        restore_pending = true;
        player.setSprinting(false);
    }

    /** Module disabled, screen opened, world left: forget everything, give nothing back. */
    public void reset() {
        reset_ticks = 0;
        blocking = false;
        restore_pending = false;
    }
}
