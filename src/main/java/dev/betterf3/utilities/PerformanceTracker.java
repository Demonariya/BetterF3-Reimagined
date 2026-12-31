package dev.betterf3.utilities;

/**
 * Zero-allocation ring buffer tracking real frame times, FPS (current/avg/min/max),
 * and approximate JVM heap allocation rate (MB/s).
 */
public final class PerformanceTracker {
    private static final long ALLOC_SAMPLE_INTERVAL_NANOS = 1_000_000_000L; // 1.0 s

    private final float[] frameTimesMs;
    private int writeIndex;
    private int sampleCount;
    private long lastSampleNanos;

    private int currentFps;
    private float averageFps;
    private int minFps = Integer.MAX_VALUE;
    private int maxFps;
    private float lastFrameTimeMs;

    private long lastMemSampleNanos;
    private long lastUsedBytes;
    private double allocationRateMbPerSec = -1.0; // -1.0 = still sampling first interval

    public PerformanceTracker(int historySize) {
        int size = Math.max(30, historySize);
        this.frameTimesMs = new float[size];
    }

    public void recordFrame(int minecraftReportedFps) {
        long now = System.nanoTime();
        this.currentFps = Math.max(0, minecraftReportedFps);

        if (this.lastSampleNanos != 0L) {
            long deltaNanos = now - this.lastSampleNanos;
            float ms = deltaNanos / 1_000_000.0F;
            if (ms > 0.0F && ms < 5000.0F) {
                this.lastFrameTimeMs = ms;
                this.frameTimesMs[this.writeIndex] = ms;
                this.writeIndex = (this.writeIndex + 1) % this.frameTimesMs.length;
                if (this.sampleCount < this.frameTimesMs.length) {
                    this.sampleCount++;
                }
                recomputeStats();
            }
        }
        this.lastSampleNanos = now;
        updateAllocationRate(now);
    }

    private void recomputeStats() {
        if (this.sampleCount == 0) {
            return;
        }
        float sumMs = 0.0F;
        float minMs = Float.MAX_VALUE;
        float maxMs = 0.0F;
        for (int i = 0; i < this.sampleCount; i++) {
            float v = this.frameTimesMs[i];
            sumMs += v;
            if (v < minMs) {
                minMs = v;
            }
            if (v > maxMs) {
                maxMs = v;
            }
        }
        float avgMs = sumMs / this.sampleCount;
        this.averageFps = avgMs > 0.0F ? (1000.0F / avgMs) : 0.0F;
        this.maxFps = minMs > 0.0F ? Math.round(1000.0F / minMs) : 0;
        this.minFps = maxMs > 0.0F ? Math.round(1000.0F / maxMs) : 0;
    }

    private void updateAllocationRate(long nowNanos) {
        if (this.lastMemSampleNanos == 0L) {
            Runtime rt = Runtime.getRuntime();
            this.lastUsedBytes = rt.totalMemory() - rt.freeMemory();
            this.lastMemSampleNanos = nowNanos;
            this.allocationRateMbPerSec = -1.0;
            return;
        }
        long elapsedNanos = nowNanos - this.lastMemSampleNanos;
        if (elapsedNanos >= ALLOC_SAMPLE_INTERVAL_NANOS) {
            Runtime rt = Runtime.getRuntime();
            long usedBytes = rt.totalMemory() - rt.freeMemory();
            long deltaBytes = usedBytes - this.lastUsedBytes;
            if (deltaBytes >= 0L) {
                double seconds = elapsedNanos / 1_000_000_000.0;
                this.allocationRateMbPerSec = (deltaBytes / (1024.0 * 1024.0)) / seconds;
            } else {
                // GC reclaimed heap during this window; clear stale rate instead of freezing old spike.
                this.allocationRateMbPerSec = 0.0;
            }
            this.lastUsedBytes = usedBytes;
            this.lastMemSampleNanos = nowNanos;
        }
    }

    public int getCurrentFps() {
        return this.currentFps;
    }

    public float getAverageFps() {
        return this.averageFps;
    }

    public int getMinFps() {
        return this.minFps == Integer.MAX_VALUE ? 0 : this.minFps;
    }

    public int getMaxFps() {
        return this.maxFps;
    }

    public float getLastFrameTimeMs() {
        return this.lastFrameTimeMs;
    }

    public double getAllocationRateMbPerSec() {
        return this.allocationRateMbPerSec;
    }

    public int getSampleCount() {
        return this.sampleCount;
    }

    public float getSampleChronological(int index) {
        if (index < 0 || index >= this.sampleCount) {
            return 0.0F;
        }
        int start = (this.sampleCount < this.frameTimesMs.length) ? 0 : this.writeIndex;
        int pos = (start + index) % this.frameTimesMs.length;
        return this.frameTimesMs[pos];
    }

    public void reset() {
        this.writeIndex = 0;
        this.sampleCount = 0;
        this.lastSampleNanos = 0L;
        this.currentFps = 0;
        this.averageFps = 0.0F;
        this.minFps = Integer.MAX_VALUE;
        this.maxFps = 0;
        this.lastFrameTimeMs = 0.0F;
        this.lastMemSampleNanos = 0L;
        this.lastUsedBytes = 0L;
        this.allocationRateMbPerSec = -1.0;
    }
}
