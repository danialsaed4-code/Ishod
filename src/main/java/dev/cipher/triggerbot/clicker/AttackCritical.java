// Java 21 | AttackCritical.java | port of ISHODNIK clicker/AttackCritical, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.clicker;

import dev.cipher.triggerbot.sprint.SprintControl;
import net.minecraft.client.network.ClientPlayerEntity;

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
                && !is_gliding(player)
                && !player.isTouchingWater();
    }

    /**
     * Elytra pose. The Yarn constant name differs between versions (FALL_FLYING is absent in 1.21.4 Yarn),
     * so it is matched by the enum's own name, which is the vanilla literal and does not depend on mappings.
     */
    public static boolean is_gliding(ClientPlayerEntity player) {
        String pose = player.getPose().name();
        return pose.equals("FALL_FLYING") || pose.equals("GLIDING");
    }
}
