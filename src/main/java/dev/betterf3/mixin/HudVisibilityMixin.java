package dev.betterf3.mixin;

import dev.betterf3.core.BetterF3Client;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optionally hides the scoreboard sidebar and boss bar while the BetterF3 HUD is visible.
 */
@Mixin(Gui.class)
public abstract class HudVisibilityMixin {
    @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true, require = 0)
    private void betterf3$hideSidebar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod != null && mod.getConfig().enabled && mod.getConfig().hideSidebar && mod.getHudState().isHudVisible()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractBossOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private void betterf3$hideBossBar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod != null && mod.getConfig().enabled && mod.getConfig().hideBossBar && mod.getHudState().isHudVisible()) {
            ci.cancel();
        }
    }
}
