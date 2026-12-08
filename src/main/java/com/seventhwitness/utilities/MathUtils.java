package com.seventhwitness.utilities;

/**
 * Utility math helpers for clamping, interpolation, and distance checks.
 */
public final class MathUtils {
    private MathUtils() {}

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * clamp(t, 0.0f, 1.0f);
    }

    public static String normalizeAnswer(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("\\s+", " ").toUpperCase();
    }
}
