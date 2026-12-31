package dev.betterf3.configuration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.betterf3.utilities.ColorUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serializable configuration for a single module instance.
 * Preserves unknown JSON keys across mod updates.
 */
public final class ModuleConfig {
    private String id;
    private String instanceId;
    private String customName;
    private boolean enabled = true;
    private HudSide side = HudSide.LEFT;
    private int nameColor = 0x55FFFF;
    private int valueColor = 0xFFFFFF;
    private boolean useGlobalBackground = true;
    private boolean showBackground = true;
    private float backgroundOpacity = 0.45F;
    private float fontScale = 1.0F;
    private int lineSpacing = 1;
    private int extraSpacingAfter = 0;
    private boolean textShadow = true;
    private final Map<String, Boolean> lineVisibility = new LinkedHashMap<>();
    private final List<String> lineOrder = new ArrayList<>();
    private JsonObject unknownFields = new JsonObject();

    public ModuleConfig(String id, String instanceId, HudSide side) {
        this.id = id;
        this.instanceId = instanceId;
        this.side = side;
    }

    public String getId() {
        return this.id;
    }

    public String getInstanceId() {
        return this.instanceId;
    }

    public String getCustomName() {
        return this.customName;
    }

    public void setCustomName(String customName) {
        this.customName = customName;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public HudSide getSide() {
        return this.side;
    }

    public void setSide(HudSide side) {
        this.side = side == null ? HudSide.LEFT : side;
    }

    public int getNameColor() {
        return this.nameColor;
    }

    public void setNameColor(int nameColor) {
        this.nameColor = nameColor & 0xFFFFFF;
    }

    public int getValueColor() {
        return this.valueColor;
    }

    public void setValueColor(int valueColor) {
        this.valueColor = valueColor & 0xFFFFFF;
    }

    public boolean isUseGlobalBackground() {
        return this.useGlobalBackground;
    }

    public void setUseGlobalBackground(boolean useGlobalBackground) {
        this.useGlobalBackground = useGlobalBackground;
    }

    public boolean isShowBackground() {
        return this.showBackground;
    }

    public void setShowBackground(boolean showBackground) {
        this.showBackground = showBackground;
    }

    public float getBackgroundOpacity() {
        return this.backgroundOpacity;
    }

    public void setBackgroundOpacity(float backgroundOpacity) {
        this.backgroundOpacity = Math.clamp(backgroundOpacity, 0.0F, 1.0F);
    }

    public float getFontScale() {
        return this.fontScale;
    }

    public void setFontScale(float fontScale) {
        this.fontScale = Math.clamp(fontScale, 0.5F, 2.5F);
    }

    public int getLineSpacing() {
        return this.lineSpacing;
    }

    public void setLineSpacing(int lineSpacing) {
        this.lineSpacing = Math.clamp(lineSpacing, 0, 12);
    }

    public int getExtraSpacingAfter() {
        return this.extraSpacingAfter;
    }

    public void setExtraSpacingAfter(int extraSpacingAfter) {
        this.extraSpacingAfter = Math.clamp(extraSpacingAfter, 0, 48);
    }

    public boolean isTextShadow() {
        return this.textShadow;
    }

    public void setTextShadow(boolean textShadow) {
        this.textShadow = textShadow;
    }

    public Map<String, Boolean> getLineVisibility() {
        return this.lineVisibility;
    }

    public boolean isLineEnabled(String lineKey) {
        return this.lineVisibility.getOrDefault(lineKey, Boolean.TRUE);
    }

    public void setLineEnabled(String lineKey, boolean enabled) {
        this.lineVisibility.put(lineKey, enabled);
    }

    public List<String> getLineOrder() {
        return this.lineOrder;
    }

    public ModuleConfig copyWithInstanceId(String newInstanceId) {
        ModuleConfig copy = new ModuleConfig(this.id, newInstanceId, this.side);
        copy.customName = this.customName;
        copy.enabled = this.enabled;
        copy.nameColor = this.nameColor;
        copy.valueColor = this.valueColor;
        copy.useGlobalBackground = this.useGlobalBackground;
        copy.showBackground = this.showBackground;
        copy.backgroundOpacity = this.backgroundOpacity;
        copy.fontScale = this.fontScale;
        copy.lineSpacing = this.lineSpacing;
        copy.extraSpacingAfter = this.extraSpacingAfter;
        copy.textShadow = this.textShadow;
        copy.lineVisibility.putAll(this.lineVisibility);
        copy.lineOrder.addAll(this.lineOrder);
        copy.unknownFields = this.unknownFields.deepCopy();
        return copy;
    }

    public JsonObject toJson() {
        JsonObject obj = this.unknownFields.deepCopy();
        obj.addProperty("id", this.id);
        obj.addProperty("instanceId", this.instanceId);
        if (this.customName != null && !this.customName.isBlank()) {
            obj.addProperty("customName", this.customName);
        } else {
            obj.remove("customName");
        }
        obj.addProperty("enabled", this.enabled);
        obj.addProperty("side", this.side.name());
        obj.addProperty("nameColor", ColorUtils.toHexRgb(this.nameColor));
        obj.addProperty("valueColor", ColorUtils.toHexRgb(this.valueColor));
        obj.addProperty("useGlobalBackground", this.useGlobalBackground);
        obj.addProperty("showBackground", this.showBackground);
        obj.addProperty("backgroundOpacity", this.backgroundOpacity);
        obj.addProperty("fontScale", this.fontScale);
        obj.addProperty("lineSpacing", this.lineSpacing);
        obj.addProperty("extraSpacingAfter", this.extraSpacingAfter);
        obj.addProperty("textShadow", this.textShadow);

        JsonObject linesObj = new JsonObject();
        for (Map.Entry<String, Boolean> entry : this.lineVisibility.entrySet()) {
            linesObj.addProperty(entry.getKey(), entry.getValue());
        }
        obj.add("lineVisibility", linesObj);

        JsonArray orderArr = new JsonArray();
        for (String key : this.lineOrder) {
            orderArr.add(key);
        }
        obj.add("lineOrder", orderArr);
        return obj;
    }

    public static ModuleConfig fromJson(JsonObject obj, HudSide fallbackSide) {
        String id = obj.has("id") ? obj.get("id").getAsString() : "misc";
        String instanceId = obj.has("instanceId") ? obj.get("instanceId").getAsString() : id;
        HudSide side = fallbackSide;
        if (obj.has("side")) {
            try {
                side = HudSide.valueOf(obj.get("side").getAsString().toUpperCase());
            } catch (IllegalArgumentException ignored) {
                side = fallbackSide;
            }
        }
        ModuleConfig cfg = new ModuleConfig(id, instanceId, side);
        if (obj.has("customName") && obj.get("customName").isJsonPrimitive()) {
            cfg.setCustomName(obj.get("customName").getAsString());
        }
        if (obj.has("enabled") && obj.get("enabled").isJsonPrimitive()) {
            cfg.setEnabled(obj.get("enabled").getAsBoolean());
        }
        if (obj.has("nameColor")) {
            cfg.setNameColor(ColorUtils.parseHexRgb(obj.get("nameColor").getAsString(), 0x55FFFF));
        }
        if (obj.has("valueColor")) {
            cfg.setValueColor(ColorUtils.parseHexRgb(obj.get("valueColor").getAsString(), 0xFFFFFF));
        }
        if (obj.has("useGlobalBackground")) {
            cfg.setUseGlobalBackground(obj.get("useGlobalBackground").getAsBoolean());
        }
        if (obj.has("showBackground")) {
            cfg.setShowBackground(obj.get("showBackground").getAsBoolean());
        }
        if (obj.has("backgroundOpacity")) {
            cfg.setBackgroundOpacity(obj.get("backgroundOpacity").getAsFloat());
        }
        if (obj.has("fontScale")) {
            cfg.setFontScale(obj.get("fontScale").getAsFloat());
        }
        if (obj.has("lineSpacing")) {
            cfg.setLineSpacing(obj.get("lineSpacing").getAsInt());
        }
        if (obj.has("extraSpacingAfter")) {
            cfg.setExtraSpacingAfter(obj.get("extraSpacingAfter").getAsInt());
        }
        if (obj.has("textShadow")) {
            cfg.setTextShadow(obj.get("textShadow").getAsBoolean());
        }
        if (obj.has("lineVisibility") && obj.get("lineVisibility").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("lineVisibility").entrySet()) {
                if (e.getValue().isJsonPrimitive()) {
                    cfg.lineVisibility.put(e.getKey(), e.getValue().getAsBoolean());
                }
            }
        }
        if (obj.has("lineOrder") && obj.get("lineOrder").isJsonArray()) {
            for (JsonElement e : obj.getAsJsonArray("lineOrder")) {
                if (e.isJsonPrimitive()) {
                    cfg.lineOrder.add(e.getAsString());
                }
            }
        }

        // Preserve any unknown fields for forward-compatibility
        JsonObject extras = new JsonObject();
        for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
            String k = e.getKey();
            if (!isKnownKey(k)) {
                extras.add(k, e.getValue().deepCopy());
            }
        }
        cfg.unknownFields = extras;
        return cfg;
    }

    private static boolean isKnownKey(String key) {
        return switch (key) {
            case "id", "instanceId", "customName", "enabled", "side", "nameColor", "valueColor",
                 "useGlobalBackground", "showBackground", "backgroundOpacity", "fontScale",
                 "lineSpacing", "extraSpacingAfter", "textShadow", "lineVisibility", "lineOrder" -> true;
            default -> false;
        };
    }
}
