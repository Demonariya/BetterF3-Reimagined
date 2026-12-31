package dev.betterf3.configuration.gui;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.configuration.ModuleConfig;
import dev.betterf3.core.BetterF3Client;
import dev.betterf3.modules.DebugLine;
import dev.betterf3.modules.DebugModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Per-module editor supporting enable/disable, side toggle, custom name,
 * HEX/RGB name & value colors, per-line visibility toggles, line reordering,
 * font scale, spacing, shadow, background opacity, duplicate, and remove.
 */
public final class ModuleEditorScreen extends Screen {
    private final Screen parent;
    private final BetterF3Client mod;
    private final DebugModule module;
    private ColorPickerWidget nameColorPicker;
    private ColorPickerWidget valueColorPicker;
    private EditBox nameBox;

    public ModuleEditorScreen(Screen parent, BetterF3Client mod, DebugModule module) {
        super(Component.literal("Edit Module: " + module.getDisplayName()));
        this.parent = parent;
        this.mod = mod;
        this.module = module;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        ModuleConfig cfg = this.module.getConfig();
        int leftX = 20;
        int colW = Math.min(240, this.width / 2 - 30);
        int y = 36;

        this.nameBox = new EditBox(this.font, leftX, y, colW, 18, Component.literal("Custom Name"));
        this.nameBox.setValue(cfg.getCustomName() == null ? this.module.getDisplayName() : cfg.getCustomName());
        this.nameBox.setResponder(val -> {
            cfg.setCustomName(val);
            this.module.invalidateCache();
        });
        this.addRenderableWidget(this.nameBox);
        y += 24;

        this.addRenderableWidget(Button.builder(
                        Component.literal("Enabled: " + (cfg.isEnabled() ? "ON" : "OFF")),
                        btn -> {
                            cfg.setEnabled(!cfg.isEnabled());
                            this.module.invalidateCache();
                            this.rebuildWidgets();
                        })
                .bounds(leftX, y, colW / 2 - 2, 18)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.literal("Side: " + cfg.getSide().name()),
                        btn -> {
                            HudSide next = cfg.getSide().opposite();
                            this.mod.getModuleRegistry().moveModuleSide(this.module, next);
                            this.rebuildWidgets();
                        })
                .bounds(leftX + colW / 2 + 2, y, colW / 2 - 2, 18)
                .build());
        y += 24;

        this.nameColorPicker = new ColorPickerWidget("Name Color", cfg.getNameColor(), rgb -> {
            cfg.setNameColor(rgb);
            this.module.invalidateCache();
        });
        this.addRenderableWidget(this.nameColorPicker.createHexBox(this.font, leftX + 24, y, colW / 2 - 26, 18));

        this.valueColorPicker = new ColorPickerWidget("Value Color", cfg.getValueColor(), rgb -> {
            cfg.setValueColor(rgb);
            this.module.invalidateCache();
        });
        this.addRenderableWidget(this.valueColorPicker.createHexBox(this.font, leftX + colW / 2 + 26, y, colW / 2 - 26, 18));
        y += 24;

        this.addRenderableWidget(Button.builder(
                        Component.literal("Shadow: " + (cfg.isTextShadow() ? "ON" : "OFF")),
                        btn -> {
                            cfg.setTextShadow(!cfg.isTextShadow());
                            this.rebuildWidgets();
                        })
                .bounds(leftX, y, colW / 2 - 2, 18)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.literal("Scale: " + String.format("%.1fx", cfg.getFontScale())),
                        btn -> {
                            float next = cfg.getFontScale() + 0.1F;
                            if (next > 1.8F) next = 0.7F;
                            cfg.setFontScale(next);
                            this.rebuildWidgets();
                        })
                .bounds(leftX + colW / 2 + 2, y, colW / 2 - 2, 18)
                .build());
        y += 24;

        this.addRenderableWidget(Button.builder(
                        Component.literal("Extra Space: " + cfg.getExtraSpacingAfter() + "px"),
                        btn -> {
                            int next = (cfg.getExtraSpacingAfter() + 2) % 16;
                            cfg.setExtraSpacingAfter(next);
                            this.rebuildWidgets();
                        })
                .bounds(leftX, y, colW, 18)
                .build());
        y += 26;

        // Per-line visibility & order controls
        List<String> order = cfg.getLineOrder();
        for (int i = 0; i < order.size() && y < this.height - 64; i++) {
            final int idx = i;
            String key = order.get(i);
            DebugLine line = findLine(key);
            String label = line != null ? line.getLabel() : key;
            boolean vis = cfg.isLineEnabled(key);

            this.addRenderableWidget(Button.builder(
                            Component.literal((vis ? "[x] " : "[ ] ") + label),
                            btn -> {
                                cfg.setLineEnabled(key, !cfg.isLineEnabled(key));
                                this.module.invalidateCache();
                                this.rebuildWidgets();
                            })
                    .bounds(leftX, y, colW - 44, 16)
                    .build());

            this.addRenderableWidget(Button.builder(Component.literal("^"), btn -> {
                        if (idx > 0) {
                            String moved = order.remove(idx);
                            order.add(idx - 1, moved);
                            this.module.invalidateCache();
                            this.rebuildWidgets();
                        }
                    })
                    .bounds(leftX + colW - 42, y, 20, 16)
                    .build());

            this.addRenderableWidget(Button.builder(Component.literal("v"), btn -> {
                        if (idx < order.size() - 1) {
                            String moved = order.remove(idx);
                            order.add(idx + 1, moved);
                            this.module.invalidateCache();
                            this.rebuildWidgets();
                        }
                    })
                    .bounds(leftX + colW - 20, y, 20, 16)
                    .build());

            y += 18;
        }

        // Bottom actions
        int bottomY = this.height - 28;
        if (this.module.supportsDuplication()) {
            this.addRenderableWidget(Button.builder(Component.literal("Duplicate"), btn -> {
                        this.mod.getModuleRegistry().duplicateModule(this.module);
                        this.mod.saveConfig();
                        this.minecraft.gui.setScreen(this.parent);
                    })
                    .bounds(20, bottomY, 80, 20)
                    .build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Remove"), btn -> {
                    this.mod.getModuleRegistry().removeModule(this.module);
                    this.mod.saveConfig();
                    this.minecraft.gui.setScreen(this.parent);
                })
                .bounds(106, bottomY, 72, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Save & Back"), btn -> {
                    this.mod.saveConfig();
                    this.minecraft.gui.setScreen(this.parent);
                })
                .bounds(this.width - 110, bottomY, 90, 20)
                .build());
    }

    private DebugLine findLine(String key) {
        for (DebugLine l : this.module.getDefinedLines()) {
            if (l.getKey().equals(key)) {
                return l;
            }
        }
        return null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);

        int leftX = 20;
        if (this.nameColorPicker != null) {
            this.nameColorPicker.renderSwatch(graphics, leftX, 86, 16);
        }
        if (this.valueColorPicker != null) {
            int colW = Math.min(240, this.width / 2 - 30);
            this.valueColorPicker.renderSwatch(graphics, leftX + colW / 2 + 4, 86, 16);
        }

        // Live preview on the right half
        int previewX = this.width / 2 + 8;
        int previewW = this.width - previewX - 16;
        if (previewW > 120) {
            graphics.text(this.font, Component.literal("Live HUD Preview"), previewX, 24, 0xFFAAAAAA, true);
            this.mod.getRenderer().renderPreview(graphics, this.minecraft, this.mod.getConfig(),
                    previewX, 36, previewW, this.height - 76);
        }
    }

    @Override
    public void onClose() {
        this.mod.saveConfig();
        this.minecraft.gui.setScreen(this.parent);
    }
}
