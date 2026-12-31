package dev.betterf3.utilities;

import net.minecraft.network.chat.Component;

/**
 * Immutable cached line used during rendering to prevent per-frame Component/String allocations.
 */
public record CachedLine(String key, Component component, int cachedWidth) {
}
