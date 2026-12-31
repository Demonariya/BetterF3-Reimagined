package dev.betterf3.configuration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.betterf3.core.BetterF3Constants;
import dev.betterf3.utilities.ColorUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Root configuration model persisted to config/betterf3.json.
 * Unknown top-level keys are preserved across saves and updates.
 */
public final class BetterF3Config {
    private static final Set<String> KNOWN_KEYS = Set.of(
            "configVersion", "enabled", "autoStart", "hideDebugCrosshair", "hideSidebar",
            "hideBossBar", "autoProfiler", "autoPerformanceGraphs", "respectReducedDebugInfo",
            "textShadow", "fontScale", "lineSpacing", "moduleSpacing",
            "globalBackground", "globalBackgroundColor", "globalBackgroundOpacity",
            "defaultNameColor", "defaultValueColor", "animationsEnabled", "animationSpeed",
            "performanceMode", "updateIntervalMs", "systemUpdateIntervalMs",
            "leftPadding", "rightPadding", "topPadding", "showFpsGraph",
            "leftModules", "rightModules"
    );

    public int configVersion = BetterF3Constants.CONFIG_VERSION;
    public boolean enabled = true;
    public boolean autoStart = false;
    public boolean hideDebugCrosshair = false;
    public boolean hideSidebar = true;
    public boolean hideBossBar = true;
    public boolean autoProfiler = false;
    public boolean autoPerformanceGraphs = false;
    public boolean respectReducedDebugInfo = true;

    public boolean textShadow = true;
    public float fontScale = 1.0F;
    public int lineSpacing = 1;
    public int moduleSpacing = 6;

    public boolean globalBackground = true;
    public int globalBackgroundColor = 0x000000;
    public float globalBackgroundOpacity = 0.45F;

    public int defaultNameColor = 0x55FFFF;
    public int defaultValueColor = 0xFFFFFF;

    public boolean animationsEnabled = true;
    public float animationSpeed = 2.0F;

    public boolean performanceMode = false;
    public int updateIntervalMs = 100;
    public int systemUpdateIntervalMs = 500;

    public int leftPadding = 4;
    public int rightPadding = 4;
    public int topPadding = 4;
    public boolean showFpsGraph = true;

    public final List<ModuleConfig> leftModules = new ArrayList<>();
    public final List<ModuleConfig> rightModules = new ArrayList<>();
    private JsonObject unknownFields = new JsonObject();

    public static BetterF3Config createDefault() {
        BetterF3Config cfg = new BetterF3Config();

        cfg.leftModules.add(makeDefault("minecraft", "minecraft", HudSide.LEFT, 0xA0522D));
        cfg.leftModules.add(makeDefault("fps", "fps", HudSide.LEFT, 0x55FF55));
        cfg.leftModules.add(makeDefault("graphics", "graphics", HudSide.LEFT, 0xFFFF55));
        cfg.leftModules.add(makeDefault("server", "server", HudSide.LEFT, 0x55FFFF));
        cfg.leftModules.add(makeDefault("coordinates", "coordinates", HudSide.LEFT, 0xFFAA00));
        cfg.leftModules.add(makeDefault("location", "location", HudSide.LEFT, 0x00AA00));
        cfg.leftModules.add(makeDefault("chunks", "chunks", HudSide.LEFT, 0x55FF55));
        cfg.leftModules.add(makeDefault("entity", "entity", HudSide.LEFT, 0xFF5555));
        cfg.leftModules.add(makeDefault("sound", "sound", HudSide.LEFT, 0xFF55FF));
        cfg.leftModules.add(makeDefault("misc", "misc", HudSide.LEFT, 0xAAAAAA));

        cfg.rightModules.add(makeDefault("system", "system", HudSide.RIGHT, 0xFFAA00));
        cfg.rightModules.add(makeDefault("target", "target", HudSide.RIGHT, 0x00AAAA));

        return cfg;
    }

    private static ModuleConfig makeDefault(String id, String instanceId, HudSide side, int nameColor) {
        ModuleConfig m = new ModuleConfig(id, instanceId, side);
        m.setNameColor(nameColor);
        m.setValueColor(0xFFFFFF);
        return m;
    }

    public JsonObject toJson() {
        JsonObject root = this.unknownFields.deepCopy();
        root.addProperty("configVersion", this.configVersion);
        root.addProperty("enabled", this.enabled);
        root.addProperty("autoStart", this.autoStart);
        root.addProperty("hideDebugCrosshair", this.hideDebugCrosshair);
        root.addProperty("hideSidebar", this.hideSidebar);
        root.addProperty("hideBossBar", this.hideBossBar);
        root.addProperty("autoProfiler", this.autoProfiler);
        root.addProperty("autoPerformanceGraphs", this.autoPerformanceGraphs);
        root.addProperty("respectReducedDebugInfo", this.respectReducedDebugInfo);

        root.addProperty("textShadow", this.textShadow);
        root.addProperty("fontScale", Math.clamp(this.fontScale, 0.5F, 2.5F));
        root.addProperty("lineSpacing", Math.clamp(this.lineSpacing, 0, 12));
        root.addProperty("moduleSpacing", Math.clamp(this.moduleSpacing, 0, 32));

        root.addProperty("globalBackground", this.globalBackground);
        root.addProperty("globalBackgroundColor", ColorUtils.toHexRgb(this.globalBackgroundColor));
        root.addProperty("globalBackgroundOpacity", Math.clamp(this.globalBackgroundOpacity, 0.0F, 1.0F));

        root.addProperty("defaultNameColor", ColorUtils.toHexRgb(this.defaultNameColor));
        root.addProperty("defaultValueColor", ColorUtils.toHexRgb(this.defaultValueColor));

        root.addProperty("animationsEnabled", this.animationsEnabled);
        root.addProperty("animationSpeed", Math.clamp(this.animationSpeed, 0.25F, 10.0F));

        root.addProperty("performanceMode", this.performanceMode);
        root.addProperty("updateIntervalMs", Math.clamp(this.updateIntervalMs, 16, 2000));
        root.addProperty("systemUpdateIntervalMs", Math.clamp(this.systemUpdateIntervalMs, 100, 5000));

        root.addProperty("leftPadding", Math.clamp(this.leftPadding, 0, 64));
        root.addProperty("rightPadding", Math.clamp(this.rightPadding, 0, 64));
        root.addProperty("topPadding", Math.clamp(this.topPadding, 0, 64));
        root.addProperty("showFpsGraph", this.showFpsGraph);

        JsonArray leftArr = new JsonArray();
        for (ModuleConfig m : this.leftModules) {
            leftArr.add(m.toJson());
        }
        root.add("leftModules", leftArr);

        JsonArray rightArr = new JsonArray();
        for (ModuleConfig m : this.rightModules) {
            rightArr.add(m.toJson());
        }
        root.add("rightModules", rightArr);
        return root;
    }

    public static BetterF3Config fromJson(JsonObject root) {
        BetterF3Config cfg = new BetterF3Config();
        try {
            if (root.has("configVersion")) cfg.configVersion = root.get("configVersion").getAsInt();
            if (root.has("enabled")) cfg.enabled = root.get("enabled").getAsBoolean();
            if (root.has("autoStart")) cfg.autoStart = root.get("autoStart").getAsBoolean();
            if (root.has("hideDebugCrosshair")) cfg.hideDebugCrosshair = root.get("hideDebugCrosshair").getAsBoolean();
            if (root.has("hideSidebar")) cfg.hideSidebar = root.get("hideSidebar").getAsBoolean();
            if (root.has("hideBossBar")) cfg.hideBossBar = root.get("hideBossBar").getAsBoolean();
            if (root.has("autoProfiler")) cfg.autoProfiler = root.get("autoProfiler").getAsBoolean();
            if (root.has("autoPerformanceGraphs")) cfg.autoPerformanceGraphs = root.get("autoPerformanceGraphs").getAsBoolean();
            if (root.has("respectReducedDebugInfo")) cfg.respectReducedDebugInfo = root.get("respectReducedDebugInfo").getAsBoolean();

            if (root.has("textShadow")) cfg.textShadow = root.get("textShadow").getAsBoolean();
            if (root.has("fontScale")) cfg.fontScale = Math.clamp(root.get("fontScale").getAsFloat(), 0.5F, 2.5F);
            if (root.has("lineSpacing")) cfg.lineSpacing = Math.clamp(root.get("lineSpacing").getAsInt(), 0, 12);
            if (root.has("moduleSpacing")) cfg.moduleSpacing = Math.clamp(root.get("moduleSpacing").getAsInt(), 0, 32);

            if (root.has("globalBackground")) cfg.globalBackground = root.get("globalBackground").getAsBoolean();
            if (root.has("globalBackgroundColor")) {
                cfg.globalBackgroundColor = ColorUtils.parseHexRgb(root.get("globalBackgroundColor").getAsString(), 0x000000);
            }
            if (root.has("globalBackgroundOpacity")) {
                cfg.globalBackgroundOpacity = Math.clamp(root.get("globalBackgroundOpacity").getAsFloat(), 0.0F, 1.0F);
            }
            if (root.has("defaultNameColor")) {
                cfg.defaultNameColor = ColorUtils.parseHexRgb(root.get("defaultNameColor").getAsString(), 0x55FFFF);
            }
            if (root.has("defaultValueColor")) {
                cfg.defaultValueColor = ColorUtils.parseHexRgb(root.get("defaultValueColor").getAsString(), 0xFFFFFF);
            }
            if (root.has("animationsEnabled")) cfg.animationsEnabled = root.get("animationsEnabled").getAsBoolean();
            if (root.has("animationSpeed")) {
                cfg.animationSpeed = Math.clamp(root.get("animationSpeed").getAsFloat(), 0.25F, 10.0F);
            }
            if (root.has("performanceMode")) cfg.performanceMode = root.get("performanceMode").getAsBoolean();
            if (root.has("updateIntervalMs")) {
                cfg.updateIntervalMs = Math.clamp(root.get("updateIntervalMs").getAsInt(), 16, 2000);
            }
            if (root.has("systemUpdateIntervalMs")) {
                cfg.systemUpdateIntervalMs = Math.clamp(root.get("systemUpdateIntervalMs").getAsInt(), 100, 5000);
            }
            if (root.has("leftPadding")) cfg.leftPadding = Math.clamp(root.get("leftPadding").getAsInt(), 0, 64);
            if (root.has("rightPadding")) cfg.rightPadding = Math.clamp(root.get("rightPadding").getAsInt(), 0, 64);
            if (root.has("topPadding")) cfg.topPadding = Math.clamp(root.get("topPadding").getAsInt(), 0, 64);
            if (root.has("showFpsGraph")) cfg.showFpsGraph = root.get("showFpsGraph").getAsBoolean();

            if (root.has("leftModules") && root.get("leftModules").isJsonArray()) {
                for (JsonElement e : root.getAsJsonArray("leftModules")) {
                    if (e.isJsonObject()) {
                        cfg.leftModules.add(ModuleConfig.fromJson(e.getAsJsonObject(), HudSide.LEFT));
                    }
                }
            }
            if (root.has("rightModules") && root.get("rightModules").isJsonArray()) {
                for (JsonElement e : root.getAsJsonArray("rightModules")) {
                    if (e.isJsonObject()) {
                        cfg.rightModules.add(ModuleConfig.fromJson(e.getAsJsonObject(), HudSide.RIGHT));
                    }
                }
            }

            // If user deleted both arrays entirely, seed default modules without wiping other settings
            if (!root.has("leftModules") && !root.has("rightModules")) {
                BetterF3Config defaults = createDefault();
                cfg.leftModules.addAll(defaults.leftModules);
                cfg.rightModules.addAll(defaults.rightModules);
            }

            JsonObject extras = new JsonObject();
            for (Map.Entry<String, JsonElement> e : root.entrySet()) {
                if (!KNOWN_KEYS.contains(e.getKey())) {
                    extras.add(e.getKey(), e.getValue().deepCopy());
                }
            }
            cfg.unknownFields = extras;
        } catch (Exception ignored) {
            return createDefault();
        }
        return cfg;
    }
}
