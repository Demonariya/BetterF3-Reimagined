package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.core.BetterF3Client;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import dev.betterf3.utilities.PerformanceTracker;
import net.minecraft.client.Minecraft;

public final class FpsModule extends BaseModule {
    public FpsModule() {
        super("fps", "FPS", HudSide.LEFT, 50);
    }

    @Override
    protected void defineLines() {
        registerLine("current", "FPS", true);
        registerLine("avg", "Average FPS", true);
        registerLine("minmax", "Min / Max FPS", true);
        registerLine("frametime", "Frame Time", true);
    }

    @Override
    protected void collectData(Minecraft client) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod == null) {
            return;
        }
        PerformanceTracker tracker = mod.getPerformanceTracker();
        setLineValue("current", String.valueOf(client.getFps()));
        setLineValue("avg", FormatUtils.formatDouble(tracker.getAverageFps(), 1));
        setLineValue("minmax", tracker.getMinFps() + " / " + tracker.getMaxFps());
        setLineValue("frametime", FormatUtils.formatDouble(tracker.getLastFrameTimeMs(), 2) + " ms");
    }
}
