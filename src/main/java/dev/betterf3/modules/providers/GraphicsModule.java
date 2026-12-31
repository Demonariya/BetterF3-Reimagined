package dev.betterf3.modules.providers;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import net.minecraft.client.Minecraft;

import java.util.Locale;

public final class GraphicsModule extends BaseModule {
    public GraphicsModule() {
        super("graphics", "Graphics", HudSide.LEFT, 500);
    }

    @Override
    protected void defineLines() {
        registerLine("api", "Graphics API", true);
        registerLine("renderer", "GPU Renderer", true);
        registerLine("resolution", "Display", true);
        registerLine("graphics_mode", "Graphics Preset", true);
        registerLine("render_dist", "Render Distance", true);
        registerLine("sim_dist", "Simulation Distance", true);
        registerLine("clouds", "Clouds", true);
        registerLine("vsync", "VSync", true);
        registerLine("gui_scale", "GUI Scale", true);
    }

    @Override
    protected void collectData(Minecraft client) {
        Window window = client.getWindow();
        setLineValue("resolution", window.getWidth() + "x" + window.getHeight());
        setLineValue("gui_scale", String.valueOf(client.options.guiScale().get()));
        setLineValue("render_dist", client.options.renderDistance().get() + " chunks");
        setLineValue("sim_dist", client.options.simulationDistance().get() + " chunks");
        setLineValue("clouds", String.valueOf(client.options.cloudStatus().get()));
        setLineValue("vsync", client.options.enableVsync().get() ? "ON" : "OFF");

        String rawPreset = client.options.graphicsPreset().get().getSerializedName();
        String formattedPreset = rawPreset.isEmpty()
                ? "Unknown"
                : rawPreset.substring(0, 1).toUpperCase(Locale.ROOT) + rawPreset.substring(1);
        setLineValue("graphics_mode", formattedPreset);

        try {
            var device = RenderSystem.getDevice();
            if (device != null && device.getDeviceInfo() != null) {
                var info = device.getDeviceInfo();
                setLineValue("api", info.backendName() + " " + info.driverInfo());
                setLineValue("renderer", info.name());
            } else {
                setLineValue("api", "Unavailable");
                setLineValue("renderer", "Unavailable");
            }
        } catch (Throwable ignored) {
            setLineValue("api", "Unavailable");
            setLineValue("renderer", "Unavailable");
        }
    }
}
