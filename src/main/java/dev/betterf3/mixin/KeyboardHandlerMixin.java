package dev.betterf3.mixin;

import dev.betterf3.input.DebugKeybindHandler;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts F3 + M to open the BetterF3 configuration screen without interfering
 * with any vanilla F3 debug keyboard shortcuts.
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true, require = 0)
    private void betterf3$handleConfigChord(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event != null && DebugKeybindHandler.handleDebugChord(event.key())) {
            cir.setReturnValue(true);
        }
    }
}
