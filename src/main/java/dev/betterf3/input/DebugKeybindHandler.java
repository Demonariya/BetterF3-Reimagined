package dev.betterf3.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.betterf3.core.BetterF3Client;
import net.minecraft.client.Minecraft;

/**
 * Handles BetterF3-specific F3 chord shortcuts while preserving all vanilla F3 combinations.
 */
public final class DebugKeybindHandler {
    private DebugKeybindHandler() {
    }

    /**
     * @return true if BetterF3 consumed the debug chord (F3 + M).
     */
    public static boolean handleDebugChord(int keyCode) {
        if (keyCode == InputConstants.KEY_M) {
            BetterF3Client mod = BetterF3Client.getInstance();
            if (mod != null) {
                Minecraft client = Minecraft.getInstance();
                mod.openConfigScreen(client.gui.screen());
                return true;
            }
        }
        return false;
    }
}
