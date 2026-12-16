// Java 21 | AttackCritical.java | port of ISHODNIK clicker/AttackCritical, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.clicker;

import dev.cipher.triggerbot.sprint.SprintControl;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityPose;

public final class AttackCritical {
    private final SprintControl sprint;

    public AttackCritical(SprintControl sprint) {
        this.sprint = sprint;
    }

    public void pre_critical(ClientPlayerEntity player) {
        if (player.isSprinting()) sprint.request_reset(player);
    }

    /**
     * True while the server still sees the player sprinting (gliding and water do not count).
     * server_sprint is ClientPlayerEntity#isSprinting read at the end of the tick, before this class
     * changes anything: the player's own packets for this tick are already out, so it is what the server knows.
     */
    public boolean is_sprinting(ClientPlayerEntity player, boolean server_sprint) {
        return server_sprint
                && player.getPose() != EntityPose.FALL_FLYING
                && !player.isTouchingWater();
    }
}
