package dev.betterf3.mixin;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.core.BetterF3Client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Handles auto-starting F3 on world join and clearing caches cleanly on disconnect/world switch.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "setLevel", at = @At("TAIL"), require = 0)
    private void betterf3$onSetLevel(ClientLevel level, CallbackInfo ci) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod == null) {
            return;
        }
        if (level == null) {
            mod.onWorldDisconnect();
            return;
        }
        BetterF3Config cfg = mod.getConfig();
        if (!mod.getHudState().isWorldJoinedOnce()) {
            mod.getHudState().markWorldJoined();
            if (cfg.autoStart && cfg.enabled) {
                Minecraft self = (Minecraft) (Object) this;
                if (!self.debugEntries.isOverlayVisible()) {
                    self.debugEntries.toggleDebugOverlay();
                }
            }
        }
    }

    @Inject(method = "disconnect*", at = @At("HEAD"), require = 0)
    private void betterf3$onDisconnect(CallbackInfo ci) {
        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod != null) {
            mod.onWorldDisconnect();
        }
    }
}
