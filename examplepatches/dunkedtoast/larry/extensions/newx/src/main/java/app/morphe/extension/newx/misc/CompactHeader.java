package app.morphe.extension.newx.misc;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/** Sizes of the top bar in dp. */
public final class CompactHeader {
    private static final String COMPACT = "newx.appearance.compact_header";
    private static final float AVATAR = 30f;
    private static final float AVATAR_PADDING = 8f;
    private static final float LOGO_SCALE = 0.85f;
    private static final float TAB_HEIGHT = 40f;

    private CompactHeader() {
    }

    /** Injection point. */
    public static float avatarSize(float stock) {
        return compact() ? AVATAR : stock;
    }

    /** Injection point. */
    public static float avatarPadding(float stock) {
        return compact() ? AVATAR_PADDING : stock;
    }

    /** Injection point. */
    public static float logoSize(float stock) {
        return compact() ? stock * LOGO_SCALE : stock;
    }

    /** Injection point. */
    public static float tabHeight(float stock) {
        return compact() ? TAB_HEIGHT : stock;
    }

    private static boolean compact() {
        try {
            return SettingsRegistry.getBooleanOrDefault(COMPACT, true);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read " + COMPACT, exception);
            return true;
        }
    }
}
