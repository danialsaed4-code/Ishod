// Java 21 | CooldownClicker.java | port of ISHODNIK clicker/CooldownClicker, Minecraft 1.21.4 Yarn
package dev.cipher.triggerbot.clicker;

import net.minecraft.client.network.ClientPlayerEntity;

import java.util.function.LongSupplier;

public final class CooldownClicker {
    private static final long MIN_GAP_MS = 230;
    private static final float READY = 0.92F;

    private final LongSupplier clock;
    private long last_click_time;

    public CooldownClicker() {
        this(System::currentTimeMillis);
    }

    CooldownClicker(LongSupplier clock) {
        this.clock = clock;
        this.last_click_time = clock.getAsLong();
    }

    public boolean is_cooldown_passed(ClientPlayerEntity player) {
        if (clock.getAsLong() - last_click_time < MIN_GAP_MS) return false;
        float progress = player.getAttackCooldownProgress(1.0F);
        return Float.isFinite(progress) && progress >= READY;
    }

    public void reset_click_time() {
        last_click_time = clock.getAsLong();
    }
}
