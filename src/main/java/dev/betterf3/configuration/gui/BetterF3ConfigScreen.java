package dev.betterf3.configuration.gui;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.core.BetterF3Client;
import dev.betterf3.modules.DebugModule;
import dev.betterf3.modules.SpacerModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Modern 10-section BetterF3 Reimagined configuration screen with live HUD preview
 * and button/drag-and-drop module ordering. Uses Minecraft 26.4 GuiGraphicsExtractor API.
 */
public final class BetterF3ConfigScreen extends Screen {
    public enum Tab {
        GENERAL("General"),
        MODULES("Modules"),
        LEFT_LAYOUT("Left HUD"),
        RIGHT_LAYOUT("Right HUD"),
        COLORS("Colors"),
        BACKGROUND("Background"),
        TYPOGRAPHY("Typography"),
        ANIMATIONS("Animations"),
        PERFORMANCE("Performance"),
        RESET("Reset");

        private final String label;

        Tab(String label) {
            this.label = label;
        }

        public String getLabel() {
            return this.label;
        }
    }

    private final Screen parent;
    private final BetterF3Client mod;
    private Tab activeTab = Tab.GENERAL;

    private ColorPickerWidget bgColorPicker;
    private ColorPickerWidget defaultNamePicker;
    private ColorPickerWidget defaultValuePicker;

    public BetterF3ConfigScreen(Screen parent, BetterF3Client mod) {
        super(Component.literal("BetterF3 Reimagined Configuration"));
        this.parent = parent;
        this.mod = mod;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        // Tab strip across the top
        Tab[] tabs = Tab.values();
        int margin = 8;
        int tabW = Math.max(54, (this.width - margin * 2 - (tabs.length - 1) * 2) / tabs.length);
        int tx = margin;
        for (Tab tab : tabs) {
            String prefix = (tab == this.activeTab) ? "> " : "";
            this.addRenderableWidget(Button.builder(
                            Component.literal(prefix + tab.getLabel()),
                            btn -> {
                                this.activeTab = tab;
                                this.rebuildWidgets();
                            })
                    .bounds(tx, 24, tabW, 18)
                    .build());
            tx += tabW + 2;
        }

        int panelX = 16;
        int panelY = 54;
        int panelW = Math.min(280, this.width / 2 - 20);
        BetterF3Config cfg = this.mod.getConfig();

        switch (this.activeTab) {
            case GENERAL -> buildGeneralTab(panelX, panelY, panelW, cfg);
            case MODULES -> buildModulesTab(panelX, panelY, panelW);
            case LEFT_LAYOUT -> buildLayoutTab(panelX, panelY, panelW, HudSide.LEFT);
            case RIGHT_LAYOUT -> buildLayoutTab(panelX, panelY, panelW, HudSide.RIGHT);
            case COLORS -> buildColorsTab(panelX, panelY, panelW, cfg);
            case BACKGROUND -> buildBackgroundTab(panelX, panelY, panelW, cfg);
            case TYPOGRAPHY -> buildTypographyTab(panelX, panelY, panelW, cfg);
            case ANIMATIONS -> buildAnimationsTab(panelX, panelY, panelW, cfg);
            case PERFORMANCE -> buildPerformanceTab(panelX, panelY, panelW, cfg);
            case RESET -> buildResetTab(panelX, panelY, panelW);
        }

        // Footer Save / Done
        this.addRenderableWidget(Button.builder(Component.literal("Save & Close"), btn -> {
                    this.mod.saveConfig();
                    this.minecraft.gui.setScreen(this.parent);
                })
                .bounds(this.width - 116, this.height - 28, 100, 20)
                .build());
    }

    private void buildGeneralTab(int x, int y, int w, BetterF3Config cfg) {
        y = addToggle(x, y, w, "Replace Vanilla F3 HUD", cfg.enabled, v -> cfg.enabled = v);
        y = addToggle(x, y, w, "Auto-Enable F3 on World Join", cfg.autoStart, v -> cfg.autoStart = v);
        y = addToggle(x, y, w, "Hide Debug Crosshair", cfg.hideDebugCrosshair, v -> cfg.hideDebugCrosshair = v);
        y = addToggle(x, y, w, "Hide Scoreboard Sidebar", cfg.hideSidebar, v -> cfg.hideSidebar = v);
        y = addToggle(x, y, w, "Hide Boss Bar While Active", cfg.hideBossBar, v -> cfg.hideBossBar = v);
        y = addToggle(x, y, w, "Auto Profiler Flag", cfg.autoProfiler, v -> cfg.autoProfiler = v);
        y = addToggle(x, y, w, "Auto Performance Graphs", cfg.autoPerformanceGraphs, v -> cfg.autoPerformanceGraphs = v);
        y = addToggle(x, y, w, "Respect Reduced Debug Info", cfg.respectReducedDebugInfo, v -> cfg.respectReducedDebugInfo = v);
        addToggle(x, y, w, "Show FPS Frame-Time Graph", cfg.showFpsGraph, v -> cfg.showFpsGraph = v);
    }

    private void buildModulesTab(int x, int y, int w) {
        List<String> available = this.mod.getModuleRegistry().getAvailableModuleIds();
        for (int i = 0; i < available.size() && y < this.height - 46; i++) {
            String id = available.get(i);
            this.addRenderableWidget(Button.builder(
                            Component.literal("+ Left: " + id),
                            btn -> {
                                this.mod.getModuleRegistry().addModule(id, HudSide.LEFT);
                                this.mod.saveConfig();
                            })
                    .bounds(x, y, w / 2 - 2, 16)
                    .build());
            this.addRenderableWidget(Button.builder(
                            Component.literal("+ Right: " + id),
                            btn -> {
                                this.mod.getModuleRegistry().addModule(id, HudSide.RIGHT);
                                this.mod.saveConfig();
                            })
                    .bounds(x + w / 2 + 2, y, w / 2 - 2, 16)
                    .build());
            y += 18;
        }
    }

    private void buildLayoutTab(int x, int y, int w, HudSide side) {
        List<DebugModule> list = this.mod.getModuleRegistry().getModulesForSide(side);
        this.addRenderableWidget(Button.builder(Component.literal("+ Add Spacer"), btn -> {
                    this.mod.getModuleRegistry().addModule(SpacerModule.ID, side);
                    this.rebuildWidgets();
                })
                .bounds(x, y, w, 18)
                .build());
        y += 22;

        for (int i = 0; i < list.size() && y < this.height - 44; i++) {
            final int idx = i;
            DebugModule m = list.get(i);
            int nameW = w - 108;

            this.addRenderableWidget(Button.builder(
                            Component.literal((m.isEnabled() ? "[x] " : "[ ] ") + m.getDisplayName()),
                            btn -> this.minecraft.gui.setScreen(new ModuleEditorScreen(this, this.mod, m)))
                    .bounds(x, y, nameW, 18)
                    .build());

            this.addRenderableWidget(Button.builder(Component.literal("^"), btn -> {
                        if (idx > 0) {
                            this.mod.getModuleRegistry().reorderModule(side, idx, idx - 1);
                            this.rebuildWidgets();
                        }
                    })
                    .bounds(x + nameW + 2, y, 18, 18)
                    .build());

            this.addRenderableWidget(Button.builder(Component.literal("v"), btn -> {
                        if (idx < list.size() - 1) {
                            this.mod.getModuleRegistry().reorderModule(side, idx, idx + 1);
                            this.rebuildWidgets();
                        }
                    })
                    .bounds(x + nameW + 22, y, 18, 18)
                    .build());

            this.addRenderableWidget(Button.builder(Component.literal(side == HudSide.LEFT ? "->" : "<-"), btn -> {
                        this.mod.getModuleRegistry().moveModuleSide(m, side.opposite());
                        this.rebuildWidgets();
                    })
                    .bounds(x + nameW + 42, y, 22, 18)
                    .build());

            this.addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
                        this.mod.getModuleRegistry().removeModule(m);
                        this.rebuildWidgets();
                    })
                    .bounds(x + nameW + 66, y, 18, 18)
                    .build());

            y += 20;
        }
    }

    private void buildColorsTab(int x, int y, int w, BetterF3Config cfg) {
        this.defaultNamePicker = new ColorPickerWidget("Default Name Color", cfg.defaultNameColor, rgb -> cfg.defaultNameColor = rgb);
        this.addRenderableWidget(this.defaultNamePicker.createHexBox(this.font, x + 26, y, w - 26, 18));
        y += 26;

        this.defaultValuePicker = new ColorPickerWidget("Default Value Color", cfg.defaultValueColor, rgb -> cfg.defaultValueColor = rgb);
        this.addRenderableWidget(this.defaultValuePicker.createHexBox(this.font, x + 26, y, w - 26, 18));
        y += 28;

        this.addRenderableWidget(Button.builder(Component.literal("Apply Defaults to All Modules"), btn -> {
                    for (DebugModule m : this.mod.getModuleRegistry().getAllActiveModules()) {
                        m.getConfig().setNameColor(cfg.defaultNameColor);
                        m.getConfig().setValueColor(cfg.defaultValueColor);
                        m.invalidateCache();
                    }
                    this.mod.saveConfig();
                })
                .bounds(x, y, w, 20)
                .build());
    }

    private void buildBackgroundTab(int x, int y, int w, BetterF3Config cfg) {
        y = addToggle(x, y, w, "Global Background", cfg.globalBackground, v -> cfg.globalBackground = v);
        this.bgColorPicker = new ColorPickerWidget("Background Color", cfg.globalBackgroundColor, rgb -> cfg.globalBackgroundColor = rgb);
        this.addRenderableWidget(this.bgColorPicker.createHexBox(this.font, x + 26, y, w - 26, 18));
        y += 26;

        this.addRenderableWidget(Button.builder(
                        Component.literal("Opacity: " + Math.round(cfg.globalBackgroundOpacity * 100) + "%"),
                        btn -> {
                            float next = cfg.globalBackgroundOpacity + 0.1F;
                            if (next > 1.01F) next = 0.0F;
                            cfg.globalBackgroundOpacity = Math.clamp(next, 0.0F, 1.0F);
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
    }

    private void buildTypographyTab(int x, int y, int w, BetterF3Config cfg) {
        y = addToggle(x, y, w, "Text Shadows", cfg.textShadow, v -> cfg.textShadow = v);
        this.addRenderableWidget(Button.builder(
                        Component.literal("Font Scale: " + String.format("%.1fx", cfg.fontScale)),
                        btn -> {
                            float next = cfg.fontScale + 0.1F;
                            if (next > 1.8F) next = 0.6F;
                            cfg.fontScale = next;
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
        y += 24;

        this.addRenderableWidget(Button.builder(
                        Component.literal("Line Spacing: " + cfg.lineSpacing + "px"),
                        btn -> {
                            cfg.lineSpacing = (cfg.lineSpacing + 1) % 7;
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
        y += 24;

        this.addRenderableWidget(Button.builder(
                        Component.literal("Module Spacing: " + cfg.moduleSpacing + "px"),
                        btn -> {
                            cfg.moduleSpacing = (cfg.moduleSpacing + 2) % 20;
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
    }

    private void buildAnimationsTab(int x, int y, int w, BetterF3Config cfg) {
        y = addToggle(x, y, w, "Enable Open/Close Animations", cfg.animationsEnabled, v -> cfg.animationsEnabled = v);
        this.addRenderableWidget(Button.builder(
                        Component.literal("Animation Speed: " + String.format("%.1fx", cfg.animationSpeed)),
                        btn -> {
                            float next = cfg.animationSpeed + 0.5F;
                            if (next > 5.0F) next = 0.5F;
                            cfg.animationSpeed = next;
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
    }

    private void buildPerformanceTab(int x, int y, int w, BetterF3Config cfg) {
        y = addToggle(x, y, w, "Low-Overhead Performance Mode", cfg.performanceMode, v -> cfg.performanceMode = v);
        this.addRenderableWidget(Button.builder(
                        Component.literal("Update Interval: " + cfg.updateIntervalMs + " ms"),
                        btn -> {
                            int next = cfg.updateIntervalMs + 50;
                            if (next > 500) next = 50;
                            cfg.updateIntervalMs = next;
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
        y += 24;

        this.addRenderableWidget(Button.builder(
                        Component.literal("System Sample Interval: " + cfg.systemUpdateIntervalMs + " ms"),
                        btn -> {
                            int next = cfg.systemUpdateIntervalMs + 250;
                            if (next > 2000) next = 250;
                            cfg.systemUpdateIntervalMs = next;
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 20)
                .build());
    }

    private void buildResetTab(int x, int y, int w) {
        this.addRenderableWidget(Button.builder(Component.literal("Reset All Settings & Modules to Default"), btn -> {
                    this.mod.resetConfig();
                    this.rebuildWidgets();
                })
                .bounds(x, y, w, 22)
                .build());
    }

    private int addToggle(int x, int y, int w, String label, boolean current, java.util.function.Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(
                        Component.literal(label + ": " + (current ? "ON" : "OFF")),
                        btn -> {
                            setter.accept(!current);
                            this.mod.getHudState().markDirty();
                            this.rebuildWidgets();
                        })
                .bounds(x, y, w, 18)
                .build());
        return y + 21;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);

        int panelX = 16;
        if (this.activeTab == Tab.COLORS) {
            if (this.defaultNamePicker != null) this.defaultNamePicker.renderSwatch(graphics, panelX, 55, 16);
            if (this.defaultValuePicker != null) this.defaultValuePicker.renderSwatch(graphics, panelX, 81, 16);
        } else if (this.activeTab == Tab.BACKGROUND) {
            if (this.bgColorPicker != null) this.bgColorPicker.renderSwatch(graphics, panelX, 76, 16);
        }

        // Live preview pane on the right half
        int previewX = Math.max(panelX + 290, this.width / 2 + 6);
        int previewW = this.width - previewX - 14;
        if (previewW > 110) {
            graphics.text(this.font, Component.literal("Live Preview"), previewX, 46, 0xFFBBBBBB, true);
            this.mod.getRenderer().renderPreview(graphics, this.minecraft, this.mod.getConfig(),
                    previewX, 56, previewW, this.height - 96);
        }
    }

    @Override
    public void onClose() {
        this.mod.saveConfig();
        this.minecraft.gui.setScreen(this.parent);
    }
}
