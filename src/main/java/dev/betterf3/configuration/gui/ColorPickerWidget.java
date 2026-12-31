package dev.betterf3.configuration.gui;

import dev.betterf3.utilities.ColorUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/**
 * Reusable HEX + RGB swatch helper for the BetterF3 configuration screens.
 */
public final class ColorPickerWidget {
    private final String label;
    private int currentRgb;
    private final IntConsumer onChange;
    private EditBox hexBox;

    public ColorPickerWidget(String label, int initialRgb, IntConsumer onChange) {
        this.label = label;
        this.currentRgb = initialRgb & 0xFFFFFF;
        this.onChange = onChange;
    }

    public EditBox createHexBox(Font font, int x, int y, int width, int height) {
        this.hexBox = new EditBox(font, x, y, width, height, Component.literal(this.label));
        this.hexBox.setMaxLength(7);
        this.hexBox.setValue(ColorUtils.toHexRgb(this.currentRgb));
        this.hexBox.setResponder(text -> {
            int parsed = ColorUtils.parseHexRgb(text, -1);
            if (parsed >= 0 && parsed != this.currentRgb) {
                this.currentRgb = parsed;
                this.onChange.accept(parsed);
            }
        });
        return this.hexBox;
    }

    public int getCurrentRgb() {
        return this.currentRgb;
    }

    public void setRgb(int rgb) {
        this.currentRgb = rgb & 0xFFFFFF;
        if (this.hexBox != null) {
            this.hexBox.setValue(ColorUtils.toHexRgb(this.currentRgb));
        }
        this.onChange.accept(this.currentRgb);
    }

    public void renderSwatch(GuiGraphicsExtractor graphics, int x, int y, int size) {
        graphics.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFFAAAAAA);
        graphics.fill(x, y, x + size, y + size, ColorUtils.withAlpha(this.currentRgb, 255));
    }
}
