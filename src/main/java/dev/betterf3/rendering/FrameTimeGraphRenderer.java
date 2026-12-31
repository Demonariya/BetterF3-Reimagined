package dev.betterf3.rendering;

import dev.betterf3.utilities.ColorUtils;
import dev.betterf3.utilities.PerformanceTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Lightweight frame-time sparkline graph drawn directly beneath the FPS module.
 */
public final class FrameTimeGraphRenderer {
    private static final int GRAPH_HEIGHT = 18;
    private static final float MAX_MS_SCALE = 50.0F; // 20 FPS ceiling for graph scale

    private FrameTimeGraphRenderer() {
    }

    public static int getGraphHeight() {
        return GRAPH_HEIGHT + 2;
    }

    public static void render(GuiGraphicsExtractor graphics, int x, int y, int width,
                              PerformanceTracker tracker, int bgRgb, float bgOpacity) {
        int count = tracker.getSampleCount();
        if (count <= 0 || width <= 4) {
            return;
        }
        int bgColor = ColorUtils.withAlpha(bgRgb, Math.max(0.2F, bgOpacity));
        graphics.fill(x, y, x + width, y + GRAPH_HEIGHT, bgColor);

        int bars = Math.min(count, width);
        int startSample = count - bars;
        for (int i = 0; i < bars; i++) {
            float ms = tracker.getSampleChronological(startSample + i);
            float ratio = Math.clamp(ms / MAX_MS_SCALE, 0.05F, 1.0F);
            int barHeight = Math.max(1, Math.round(ratio * (GRAPH_HEIGHT - 2)));
            int barColor;
            if (ms <= 16.7F) {
                barColor = 0xCC55FF55; // >= 60 FPS
            } else if (ms <= 33.4F) {
                barColor = 0xCCFFFF55; // 30-60 FPS
            } else {
                barColor = 0xCCFF5555; // < 30 FPS
            }
            int bx = x + i;
            graphics.fill(bx, y + GRAPH_HEIGHT - barHeight, bx + 1, y + GRAPH_HEIGHT, barColor);
        }
    }
}
