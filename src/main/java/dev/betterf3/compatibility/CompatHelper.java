package dev.betterf3.compatibility;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Safe runtime compatibility helpers for optional integrations and mod loader metadata.
 */
public final class CompatHelper {
    private CompatHelper() {
    }

    public static String getFabricLoaderVersion() {
        return FabricLoader.getInstance()
                .getModContainer("fabricloader")
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    public static int getLoadedModCount() {
        return FabricLoader.getInstance().getAllMods().size();
    }

    public static boolean isModMenuLoaded() {
        return FabricLoader.getInstance().isModLoaded("modmenu");
    }
}
