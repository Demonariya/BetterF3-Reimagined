package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import net.minecraft.client.Minecraft;

public final class SoundModule extends BaseModule {
    public SoundModule() {
        super("sound", "Sound", HudSide.LEFT, 250);
    }

    @Override
    protected void defineLines() {
        registerLine("engine", "Sound Channels", true);
        registerLine("cache", "Sound Cache", false);
        registerLine("mood", "Ambient Mood", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        if (client.getSoundManager() != null) {
            String channels = client.getSoundManager().getChannelDebugString();
            setLineValue("engine", (channels != null && !channels.isBlank()) ? channels : "Active");
            String cache = client.getSoundManager().getSoundCacheDebugStats();
            setLineValue("cache", (cache != null && !cache.isBlank()) ? cache : "");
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
