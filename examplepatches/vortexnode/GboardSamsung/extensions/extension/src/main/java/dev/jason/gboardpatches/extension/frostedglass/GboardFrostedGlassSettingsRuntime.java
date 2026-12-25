package dev.jason.gboardpatches.extension.frostedglass;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettings;

public final class GboardFrostedGlassSettingsRuntime {
    private GboardFrostedGlassSettingsRuntime() {}

    private static SharedPreferences prefs() {
        try {
            return GboardFlagRuntimeContext.preferencesOrNull();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isFrostedExplicitlyEnabled(SharedPreferences p) {
        return GboardFrostedGlassSettings.readEnabled(p);
    }

    private static boolean isLiquidGlassEnabled(SharedPreferences p) {
        return p != null && GboardLiquidGlassSettings.readEnabled(p);
    }

    public static boolean isEnabled() {
        try {
            SharedPreferences p = prefs();
            return isFrostedExplicitlyEnabled(p) || isLiquidGlassEnabled(p);
        } catch (Throwable ignored) {
            return GboardFrostedGlassSettings.DEFAULT_ENABLED;
        }
    }

    public static int blurRadiusPx() {
        try {
            SharedPreferences p = prefs();
            if (isLiquidGlassEnabled(p)) {
                int frost = GboardLiquidGlassSettings.readFrost(p);
                if (frost <= 0) {
                    return 0;
                }
                return GboardFrostedGlassSettings.blurStrengthToRadiusPx(frost);
            }
            int strength = isFrostedExplicitlyEnabled(p)
                    ? GboardFrostedGlassSettings.readBlurStrength(p)
                    : GboardFrostedGlassSettings.DEFAULT_BLUR_STRENGTH;
            return GboardFrostedGlassSettings.blurStrengthToRadiusPx(strength);
        } catch (Throwable ignored) {
            return GboardFrostedGlassSettings.blurStrengthToRadiusPx(
                    GboardFrostedGlassSettings.DEFAULT_BLUR_STRENGTH);
        }
    }

    public static int customOpacityPercent() {
        try {
            SharedPreferences p = prefs();
            if (isLiquidGlassEnabled(p)) {
                int density = GboardLiquidGlassSettings.readBackdropOpacity(p);
                return Math.round(density * 240f / 100f);
            }
            if (isFrostedExplicitlyEnabled(p)) {
                if (GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(
                        GboardFrostedGlassSettings.readTransparencyMode(p))) {
                    return Math.round((100 - GboardFrostedGlassSettings.readCustomOpacity(p)) * 255f / 100f);
                }
                return -1;
            }
        } catch (Throwable ignored) {
            // Fall through to theme transparency mode when preferences are unavailable.
        }
        return -1;
    }

    /** Key background alpha 0-255, or -1 to follow the theme. */
    public static int customKeyOpacity() {
        try {
            SharedPreferences p = prefs();
            if (isLiquidGlassEnabled(p)) {
                return 0;
            }
            if (isFrostedExplicitlyEnabled(p)) {
                if (GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(
                        GboardFrostedGlassSettings.readKeyTransparencyMode(p))) {
                    return Math.round((100 - GboardFrostedGlassSettings.readKeyCustomOpacity(p)) * 255f / 100f);
                }
                return -1;
            }
        } catch (Throwable ignored) {
            // Fall through to theme key transparency when preferences are unavailable.
        }
        return -1;
    }

    public static boolean isSeamlessNavBarEnabled() {
        try {
            SharedPreferences p = prefs();
            if (isLiquidGlassEnabled(p)) {
                return true;
            }
            return p != null && GboardFrostedGlassSettings.readSeamlessNavBarEnabled(p);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isLiquidGlassActive() {
        try {
            return isLiquidGlassEnabled(prefs());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isAmoledBlackEnabled() {
        try {
            SharedPreferences p = prefs();
            if (isLiquidGlassEnabled(p)) {
                return false;
            }
            return p != null && GboardFrostedGlassSettings.readAmoledBlackEnabled(p);
        } catch (Throwable ignored) {
            return GboardFrostedGlassSettings.DEFAULT_AMOLED_BLACK_ENABLED;
        }
    }
}
