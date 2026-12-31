package dev.betterf3.utilities;

import net.minecraft.core.Direction;

import java.util.Locale;

public final class FormatUtils {
    private FormatUtils() {
    }

    public static String formatBytesMb(long bytes) {
        return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    public static String formatBytesWholeMb(long bytes) {
        return (bytes / (1024L * 1024L)) + " MB";
    }

    public static String formatDouble(double value, int decimals) {
        return switch (decimals) {
            case 0 -> String.format(Locale.ROOT, "%.0f", value);
            case 1 -> String.format(Locale.ROOT, "%.1f", value);
            case 2 -> String.format(Locale.ROOT, "%.2f", value);
            default -> String.format(Locale.ROOT, "%.3f", value);
        };
    }

    public static String formatCoord(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }

    public static String formatAngle(float angle) {
        return String.format(Locale.ROOT, "%.1f", angle);
    }

    public static String directionAxisHint(Direction direction) {
        return switch (direction) {
            case NORTH -> "Towards negative Z";
            case SOUTH -> "Towards positive Z";
            case WEST -> "Towards negative X";
            case EAST -> "Towards positive X";
            case UP -> "Towards positive Y";
            case DOWN -> "Towards negative Y";
        };
    }

    public static String formatPercent(double value) {
        return String.format(Locale.ROOT, "%.1f%%", value);
    }

    public static String safeString(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
