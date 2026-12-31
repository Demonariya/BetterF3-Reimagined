package dev.betterf3.utilities;

public final class ColorUtils {
    private ColorUtils() {
    }

    public static int parseHexRgb(String hex, int fallback) {
        if (hex == null || hex.isBlank()) {
            return fallback;
        }
        String cleaned = hex.trim();
        if (cleaned.startsWith("#")) {
            cleaned = cleaned.substring(1);
        } else if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
            cleaned = cleaned.substring(2);
        }
        if (cleaned.length() != 6 && cleaned.length() != 8) {
            return fallback;
        }
        try {
            long parsed = Long.parseLong(cleaned, 16);
            return (int) (parsed & 0xFFFFFFL);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static String toHexRgb(int rgb) {
        return String.format("#%06X", rgb & 0xFFFFFF);
    }

    public static int withAlpha(int rgb, float opacity) {
        int a = Math.clamp(Math.round(opacity * 255.0F), 0, 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int withAlpha(int rgb, int alpha) {
        int a = Math.clamp(alpha, 0, 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int packRgb(int r, int g, int b) {
        int cr = Math.clamp(r, 0, 255);
        int cg = Math.clamp(g, 0, 255);
        int cb = Math.clamp(b, 0, 255);
        return (cr << 16) | (cg << 8) | cb;
    }

    public static int red(int color) {
        return (color >> 16) & 0xFF;
    }

    public static int green(int color) {
        return (color >> 8) & 0xFF;
    }

    public static int blue(int color) {
        return color & 0xFF;
    }
}
