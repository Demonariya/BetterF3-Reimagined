package dev.betterf3.modules;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.configuration.ModuleConfig;
import dev.betterf3.utilities.CachedLine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable base class providing interval-gated updates, dirty-state line caching,
 * custom ordering, visibility toggles, and RGB name/value formatting.
 */
public abstract class BaseModule implements DebugModule {
    protected final String id;
    protected final String defaultDisplayName;
    protected final HudSide defaultSide;
    protected final int baseUpdateIntervalMs;

    protected ModuleConfig config;
    protected final List<DebugLine> lines = new ArrayList<>();
    protected final Map<String, DebugLine> lineByKey = new LinkedHashMap<>();

    private final List<CachedLine> cachedLines = new ArrayList<>();
    private long lastUpdateMillis;
    private boolean cacheDirty = true;
    private boolean lastReducedDebug;
    private int lastNameColor;
    private int lastValueColor;
    private String lastCustomName;

    protected BaseModule(String id, String defaultDisplayName, HudSide defaultSide, int baseUpdateIntervalMs) {
        this.id = id;
        this.defaultDisplayName = defaultDisplayName;
        this.defaultSide = defaultSide;
        this.baseUpdateIntervalMs = Math.max(16, baseUpdateIntervalMs);
        this.config = new ModuleConfig(id, id, defaultSide);
        defineLines();
        syncLineOrderDefaults();
    }

    protected abstract void defineLines();

    protected abstract void collectData(Minecraft client);

    protected DebugLine registerLine(String key, String label, boolean reducedDebugSafe) {
        DebugLine line = new DebugLine(key, label, reducedDebugSafe);
        this.lines.add(line);
        this.lineByKey.put(key, line);
        return line;
    }

    protected void setLineValue(String key, String value) {
        DebugLine line = this.lineByKey.get(key);
        if (line != null && !line.getValue().equals(value)) {
            line.setValue(value);
            this.cacheDirty = true;
        }
    }

    private void syncLineOrderDefaults() {
        if (this.config.getLineOrder().isEmpty()) {
            for (DebugLine line : this.lines) {
                this.config.getLineOrder().add(line.getKey());
            }
        } else {
            for (DebugLine line : this.lines) {
                if (!this.config.getLineOrder().contains(line.getKey())) {
                    this.config.getLineOrder().add(line.getKey());
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public String getInstanceId() {
        return this.config.getInstanceId();
    }

    @Override
    public String getDisplayName() {
        String custom = this.config.getCustomName();
        return (custom != null && !custom.isBlank()) ? custom : this.defaultDisplayName;
    }

    @Override
    public HudSide getDefaultSide() {
        return this.defaultSide;
    }

    @Override
    public boolean isEnabled() {
        return this.config.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.config.setEnabled(enabled);
        this.cacheDirty = true;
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
        return false;
    }

    @Override
    public List<DebugLine> getDefinedLines() {
        return this.lines;
    }

    @Override
    public void invalidateCache() {
        this.cacheDirty = true;
        this.lastUpdateMillis = 0L;
    }

    @Override
    public void updateData(Minecraft client, long nowMillis, BetterF3Config globalConfig) {
        if (!this.config.isEnabled()) {
            return;
        }
        int interval = Math.max(this.baseUpdateIntervalMs, globalConfig.updateIntervalMs);
        if (globalConfig.performanceMode) {
            interval = Math.max(interval * 2, 250);
        }
        if (this.lastUpdateMillis != 0L && (nowMillis - this.lastUpdateMillis) < interval) {
            return;
        }
        this.lastUpdateMillis = nowMillis;
        collectData(client);
    }

    @Override
    public List<CachedLine> getRenderLines(Font font, BetterF3Config globalConfig, boolean reducedDebugInfo) {
        int nameColor = this.config.getNameColor();
        int valueColor = this.config.getValueColor();
        String currentName = getDisplayName();

        if (!this.cacheDirty
                && this.lastReducedDebug == reducedDebugInfo
                && this.lastNameColor == nameColor
                && this.lastValueColor == valueColor
                && currentName.equals(this.lastCustomName)) {
            return this.cachedLines;
        }

        this.lastReducedDebug = reducedDebugInfo;
        this.lastNameColor = nameColor;
        this.lastValueColor = valueColor;
        this.lastCustomName = currentName;
        this.cacheDirty = false;
        this.cachedLines.clear();

        syncLineOrderDefaults();
        for (String key : this.config.getLineOrder()) {
            DebugLine line = this.lineByKey.get(key);
            if (line == null) {
                continue;
            }
            if (!this.config.isLineEnabled(key)) {
                continue;
            }
            if (reducedDebugInfo && !line.isReducedDebugSafe()) {
                continue;
            }
            String value = line.getValue();
            if (value.isEmpty() && !line.isHeaderOnly()) {
                continue;
            }

            MutableComponent comp;
            if (line.isHeaderOnly()) {
                comp = Component.literal("[" + currentName + "]")
                        .withStyle(style -> style.withColor(nameColor));
            } else {
                String labelText = line.getLabel();
                if (labelText.isEmpty()) {
                    comp = Component.literal(value)
                            .withStyle(style -> style.withColor(valueColor));
                } else {
                    comp = Component.literal(labelText + ": ")
                            .withStyle(style -> style.withColor(nameColor))
                            .append(Component.literal(value)
                                    .withStyle(style -> style.withColor(valueColor)));
                }
            }
            int width = font.width(comp);
            this.cachedLines.add(new CachedLine(key, comp, width));
        }

        return this.cachedLines;
    }

    @Override
    public ModuleConfig serializeConfig() {
        return this.config;
    }

    @Override
    public void applyConfig(ModuleConfig config) {
        if (config != null) {
            this.config = config;
            syncLineOrderDefaults();
            invalidateCache();
        }
    }
}
