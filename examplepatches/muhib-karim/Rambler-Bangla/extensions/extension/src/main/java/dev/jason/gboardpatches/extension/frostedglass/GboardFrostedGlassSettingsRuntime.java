package dev.jason.gboardpatches.extension.frostedglass;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

public final class GboardFrostedGlassSettingsRuntime {
    private GboardFrostedGlassSettingsRuntime() {}
    private static SharedPreferences prefs() { try { return GboardFlagRuntimeContext.preferencesOrNull(); } catch (Throwable ignored) { return null; } }
    public static boolean isEnabled() { try { return GboardFrostedGlassSettings.readEnabled(prefs()); } catch (Throwable ignored) { return GboardFrostedGlassSettings.DEFAULT_ENABLED; } }
    public static int blurRadiusPx() {
        try { return GboardFrostedGlassSettings.blurStrengthToRadiusPx(GboardFrostedGlassSettings.readBlurStrength(prefs())); }
        catch (Throwable ignored) { return GboardFrostedGlassSettings.blurStrengthToRadiusPx(GboardFrostedGlassSettings.DEFAULT_BLUR_STRENGTH); }
    }
    public static int customOpacityPercent() { return modeOpacity(GboardFrostedGlassSettings.readTransparencyMode(prefs()), GboardFrostedGlassSettings.readCustomOpacity(prefs())); }
    public static int customOpacityPercent(boolean isDark) {
        try {
            SharedPreferences p = prefs();
            if (!isDark && GboardFrostedGlassSettings.readDayOverrideEnabled(p))
                return modeOpacity(GboardFrostedGlassSettings.readDayTransparencyMode(p), GboardFrostedGlassSettings.readDayCustomOpacity(p));
        } catch (Throwable ignored) {}
        return customOpacityPercent();
    }
    public static int customKeyOpacity() { return modeOpacity(GboardFrostedGlassSettings.readKeyTransparencyMode(prefs()), GboardFrostedGlassSettings.readKeyCustomOpacity(prefs())); }
    public static int customKeyOpacity(boolean isDark) {
        try {
            SharedPreferences p = prefs();
            if (!isDark && GboardFrostedGlassSettings.readDayOverrideEnabled(p))
                return modeOpacity(GboardFrostedGlassSettings.readDayKeyTransparencyMode(p), GboardFrostedGlassSettings.readDayKeyCustomOpacity(p));
        } catch (Throwable ignored) {}
        return customKeyOpacity();
    }
    public static boolean isSeamlessNavBarEnabled() { try { SharedPreferences p = prefs(); return p != null && GboardFrostedGlassSettings.readSeamlessNavBarEnabled(p); } catch (Throwable ignored) { return false; } }
    private static int modeOpacity(String mode, int opacity) {
        try { return GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(mode) ? Math.round((100 - opacity) * 255f / 100f) : -1; }
        catch (Throwable ignored) { return -1; }
    }
}
