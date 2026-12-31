package dev.betterf3.modules;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.configuration.ModuleConfig;
import dev.betterf3.utilities.CachedLine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

import java.util.List;

/**
 * Common interface implemented by every BetterF3 Reimagined debug module.
 * Data collection is strictly separated from rendering.
 */
public interface DebugModule {
    String getId();

    String getInstanceId();

    String getDisplayName();

    HudSide getDefaultSide();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    ModuleConfig getConfig();

    boolean supportsDuplication();

    boolean isSpacer();

    /**
     * Collects fresh live data from Minecraft / JVM when the update interval elapses.
     */
    void updateData(Minecraft client, long nowMillis, BetterF3Config globalConfig);

    /**
     * Returns cached, formatted Component lines ready for zero-allocation rendering.
     */
    List<CachedLine> getRenderLines(Font font, BetterF3Config globalConfig, boolean reducedDebugInfo);

    /**
     * Returns all logical line definitions (used by ModuleEditorScreen).
     */
    List<DebugLine> getDefinedLines();

    void invalidateCache();

    ModuleConfig serializeConfig();

    void applyConfig(ModuleConfig config);
}
