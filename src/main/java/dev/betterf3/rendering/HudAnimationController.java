package dev.betterf3.rendering;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.core.DebugHudState;

/**
 * Smooth ease-out cubic open/close animation controller without frame drops.
 */
public final class HudAnimationController {
    private final DebugHudState state;

    public HudAnimationController(DebugHudState state) {
        this.state = state;
    }

    public float updateAndGetProgress(boolean targetVisible, BetterF3Config config) {
        if (!config.animationsEnabled) {
            float p = targetVisible ? 1.0F : 0.0F;
            this.state.setAnimationProgress(p);
            this.state.setLastFrameNanos(System.nanoTime());
            return p;
        }

        long now = System.nanoTime();
        long prev = this.state.getLastFrameNanos();
        this.state.setLastFrameNanos(now);
        float dtSeconds = prev == 0L ? 0.016F : Math.min(0.1F, (now - prev) / 1_000_000_000.0F);
        float step = dtSeconds * Math.max(0.25F, config.animationSpeed) * 2.5F;

        float current = this.state.getAnimationProgress();
        float next = targetVisible ? Math.min(1.0F, current + step) : Math.max(0.0F, current - step);
        this.state.setAnimationProgress(next);
        return easeOutCubic(next);
    }

    public static float easeOutCubic(float t) {
        float inv = 1.0F - Math.clamp(t, 0.0F, 1.0F);
        return 1.0F - (inv * inv * inv);
    }
}
