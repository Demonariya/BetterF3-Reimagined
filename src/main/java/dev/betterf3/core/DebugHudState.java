package dev.betterf3.core;

import dev.betterf3.modules.ModuleRegistry;
import dev.betterf3.utilities.PerformanceTracker;

/**
 * Tracks runtime state of the BetterF3 debug HUD without mixing state into render code.
 */
public final class DebugHudState {
    private boolean hudVisible;
    private boolean worldJoinedOnce;
    private boolean dirty = true;
    private float animationProgress;
    private long lastFrameNanos;
    private boolean profilerAutoTriggered;
    private boolean chartsAutoTriggered;

    public boolean isHudVisible() {
        return this.hudVisible;
    }

    public void setHudVisible(boolean visible) {
        if (this.hudVisible != visible) {
            this.hudVisible = visible;
            this.dirty = true;
        }
    }

    public boolean isWorldJoinedOnce() {
        return this.worldJoinedOnce;
    }

    public void markWorldJoined() {
        this.worldJoinedOnce = true;
        this.profilerAutoTriggered = false;
        this.chartsAutoTriggered = false;
        this.dirty = true;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void clearDirty() {
        this.dirty = false;
    }

    public float getAnimationProgress() {
        return this.animationProgress;
    }

    public void setAnimationProgress(float animationProgress) {
        this.animationProgress = Math.max(0.0F, Math.min(1.0F, animationProgress));
    }

    public long getLastFrameNanos() {
        return this.lastFrameNanos;
    }

    public void setLastFrameNanos(long lastFrameNanos) {
        this.lastFrameNanos = lastFrameNanos;
    }

    public boolean isProfilerAutoTriggered() {
        return this.profilerAutoTriggered;
    }

    public void setProfilerAutoTriggered(boolean profilerAutoTriggered) {
        this.profilerAutoTriggered = profilerAutoTriggered;
    }

    public boolean isChartsAutoTriggered() {
        return this.chartsAutoTriggered;
    }

    public void setChartsAutoTriggered(boolean chartsAutoTriggered) {
        this.chartsAutoTriggered = chartsAutoTriggered;
    }

    public void resetOnDisconnect(ModuleRegistry registry, PerformanceTracker tracker) {
        this.hudVisible = false;
        this.worldJoinedOnce = false;
        this.profilerAutoTriggered = false;
        this.chartsAutoTriggered = false;
        this.animationProgress = 0.0F;
        this.lastFrameNanos = 0L;
        this.dirty = true;
        registry.clearAllCaches();
        tracker.reset();
    }
}
