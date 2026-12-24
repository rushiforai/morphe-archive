package fr.josselinonduty.snapchat.filter;

import fr.josselinonduty.snapchat.Prefs;

/**
 * One-tap Snapchat-wide theme presets. Each preset combines the four global client-side theme
 * channels (window overlay tint, full-window RenderEffect color matrix, activity window background
 * and system bar colors) so a single selection restyles every Snapchat activity consistently.
 * Preset 0 falls back to the individual Global Snapchat controls.
 */
public final class AppTheme {
    public static final int OFF = 0;
    public static final int AMOLED = 1;
    public static final int SEPIA = 2;
    public static final int MIDNIGHT = 3;
    public static final int EMERALD = 4;
    public static final int ROSE = 5;
    public static final int CYBERPUNK = 6;
    public static final int MONO = 7;

    private AppTheme() {}

    public static int preset() {
        int p = Prefs.getInt(Prefs.APP_THEME, OFF);
        return (p >= OFF && p <= MONO) ? p : OFF;
    }

    public static String name(int preset) {
        switch (preset) {
            case AMOLED: return "AMOLED Noir";
            case SEPIA: return "Warm Sepia";
            case MIDNIGHT: return "Midnight Blue";
            case EMERALD: return "Emerald";
            case ROSE: return "Rose Quartz";
            case CYBERPUNK: return "Cyberpunk";
            case MONO: return "Mono Ink";
            default: return "Off";
        }
    }

    /** Overlay tint painted over each Snapchat activity decor view (non-interactive). */
    public static int overlayColor(int preset) {
        switch (preset) {
            case AMOLED: return 0x16000000;
            case SEPIA: return 0x1CFF9D4D;
            case MIDNIGHT: return 0x1C6BB5FF;
            case EMERALD: return 0x1C57D98B;
            case ROSE: return 0x1CFF6FAE;
            case CYBERPUNK: return 0x1C9D4DFF;
            default: return 0;
        }
    }

    /** Activity window background color (behind content, insets and transition surfaces). */
    public static int windowBg(int preset) {
        switch (preset) {
            case AMOLED: return 0xFF000000;
            case SEPIA: return 0xFF1A140E;
            case MIDNIGHT: return 0xFF0A1226;
            case EMERALD: return 0xFF0D1A12;
            case ROSE: return 0xFF1E1018;
            case CYBERPUNK: return 0xFF0C0618;
            case MONO: return 0xFF000000;
            default: return 0;
        }
    }

    /** Status and navigation bar color. */
    public static int chrome(int preset) {
        switch (preset) {
            case AMOLED: return 0xFF000000;
            case SEPIA: return 0xFF1A140E;
            case MIDNIGHT: return 0xFF0A1226;
            case EMERALD: return 0xFF0D1A12;
            case ROSE: return 0xFF1E1018;
            case CYBERPUNK: return 0xFF120A26;
            case MONO: return 0xFF000000;
            default: return 0;
        }
    }

    /** RenderEffect ColorMatrix channels (5x4 rows) for the full-window color grade, or null. */
    public static float[] matrix(int preset) {
        switch (preset) {
            case AMOLED:
                return new float[]{
                        0.84f, 0f, 0f, 0f, 0f,
                        0f, 0.84f, 0f, 0f, 0f,
                        0f, 0f, 0.86f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            case SEPIA:
                return new float[]{
                        0.393f, 0.769f, 0.189f, 0f, 0f,
                        0.349f, 0.686f, 0.168f, 0f, 0f,
                        0.272f, 0.534f, 0.131f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            case MIDNIGHT:
                return new float[]{
                        0.78f, 0f, 0f, 0f, 0f,
                        0f, 0.90f, 0f, 0f, 0f,
                        0f, 0f, 1.10f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            case EMERALD:
                return new float[]{
                        0.86f, 0f, 0f, 0f, 0f,
                        0f, 1.02f, 0f, 0f, 0f,
                        0f, 0f, 0.86f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            case ROSE:
                return new float[]{
                        1.05f, 0f, 0f, 0f, 0f,
                        0f, 0.90f, 0f, 0f, 0f,
                        0f, 0f, 0.98f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            case CYBERPUNK:
                return new float[]{
                        1.12f, 0f, 0f, 0f, 0f,
                        0f, 0.88f, 0f, 0f, 0f,
                        0f, 0f, 1.18f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            case MONO:
                return new float[]{
                        0.213f, 0.715f, 0.072f, 0f, 0f,
                        0.213f, 0.715f, 0.072f, 0f, 0f,
                        0.213f, 0.715f, 0.072f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f};
            default:
                return null;
        }
    }
}
