package dev.betterf3.modules;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.configuration.ModuleConfig;
import dev.betterf3.utilities.CachedLine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

import java.util.Collections;
import java.util.List;

/**
 * Empty spacing module that users can insert between modules on either side of the HUD.
 */
public final class SpacerModule implements DebugModule {
    public static final String ID = "spacer";
    private ModuleConfig config;

    public SpacerModule(String instanceId, HudSide side) {
        this.config = new ModuleConfig(ID, instanceId, side);
        this.config.setCustomName("Spacer");
        this.config.setShowBackground(false);
        this.config.setUseGlobalBackground(false);
        this.config.setExtraSpacingAfter(6);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getInstanceId() {
        return this.config.getInstanceId();
    }

    @Override
    public String getDisplayName() {
        String custom = this.config.getCustomName();
        return (custom != null && !custom.isBlank()) ? custom : "Spacer";
    }

    @Override
    public HudSide getDefaultSide() {
        return HudSide.LEFT;
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.config.setEnabled(enabled);
    }

    @Override
    public ModuleConfig getConfig() {
        return this.config;
    }

    @Override
    public boolean supportsDuplication() {
        return true;
    }

    @Override
    public boolean isSpacer() {
        return true;
    }

    @Override
    public void updateData(Minecraft client, long nowMillis, BetterF3Config globalConfig) {
        // No data to collect
    }

    @Override
    public List<CachedLine> getRenderLines(Font font, BetterF3Config globalConfig, boolean reducedDebugInfo) {
        return Collections.emptyList();
    }

    @Override
    public List<DebugLine> getDefinedLines() {
        return Collections.emptyList();
    }

    @Override
    public void invalidateCache() {
        // Nothing cached
    }

    @Override
    public ModuleConfig serializeConfig() {
        return this.config;
    }

    @Override
    public void applyConfig(ModuleConfig config) {
        if (config != null) {
            this.config = config;
        }
    }
}
