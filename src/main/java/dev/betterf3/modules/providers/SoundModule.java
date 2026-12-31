package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;

public final class SoundModule extends BaseModule {
    public SoundModule() {
        super("sound", "Sound", HudSide.LEFT, 250);
    }

    @Override
    protected void defineLines() {
        registerLine("engine", "Sound Engine", true);
        registerLine("cache", "Sound Cache", false);
        registerLine("mood", "Ambient Mood", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        if (client.getSoundManager() != null) {
            // SoundManager#getChannelDebugString() was removed in Minecraft 26.4.
            int[] bufferCount = {0};
            long[] totalBytes = {0L};
            client.getSoundManager().getSoundCacheDebugStats((id, size, format) -> {
                bufferCount[0]++;
                totalBytes[0] += size;
            });
            setLineValue("engine", "Active");
            setLineValue("cache", bufferCount[0] + " buffers (" + FormatUtils.formatBytesMb(totalBytes[0]) + ")");
        } else {
            setLineValue("engine", "Unavailable");
            setLineValue("cache", "");
        }

        if (client.player != null) {
            int mood = Math.round(client.player.getCurrentMood() * 100.0F);
            setLineValue("mood", mood + "%");
        } else {
            setLineValue("mood", "");
        }
    }
}
