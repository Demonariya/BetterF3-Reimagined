package dev.betterf3.mixin;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.core.BetterF3Client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces vanilla F3 debug text overlay with BetterF3 Reimagined while keeping
 * vanilla debug toggles, profiler charts, and keyboard shortcuts intact.
 */
@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("HEAD"), cancellable = true)
    private void betterf3$replaceDebugHud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod == null) {
            return;
        }
        BetterF3Config config = mod.getConfig();
        if (!config.enabled) {
            return;
        }
        boolean visible = this.minecraft.debugEntries.isOverlayVisible();
        mod.getHudState().setHudVisible(visible);
        mod.getRenderer().render(graphics, this.minecraft, config, visible);
        ci.cancel();
    }

    @Inject(method = "render3dCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void betterf3$hideDebugCrosshair(CallbackInfo ci) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod != null && mod.getConfig().enabled && mod.getConfig().hideDebugCrosshair) {
            ci.cancel();
        }
    }
}
