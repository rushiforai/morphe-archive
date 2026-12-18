/*
 * Ported from jasonwu1994/Gboard-patches (GPLv3):
 *   https://github.com/jasonwu1994/Gboard-patches
 * Original author: jasonwu1994
 * Adapted for Encarnian Gboard Patches under GNU General Public License v3.0.
 */

package dev.custom.gboardpatches.ui.frostedglass;

import android.content.Context;
import android.os.Build;
import android.os.UserManager;

import dev.custom.gboardpatches.ui.GlideTrailPreferences;

public final class GboardFrostedGlassSettingsRuntime {
    public static final boolean DEFAULT_ENABLED = true;
    public static final int DEFAULT_BLUR_STRENGTH = 20;
    public static final int MIN_BLUR_STRENGTH = 1;
    public static final int MAX_BLUR_STRENGTH = 100;
    public static final int MIN_BLUR_RADIUS_PX = 1;
    public static final int MAX_BLUR_RADIUS_PX = 160;
    public static final boolean DEFAULT_CUSTOM_BG_TRANSPARENCY = true;
    public static final int DEFAULT_BG_TRANSPARENCY = 55;
    public static final boolean DEFAULT_CUSTOM_KEY_TRANSPARENCY = false;
    public static final int DEFAULT_KEY_TRANSPARENCY = 40;
    public static final boolean DEFAULT_SEAMLESS_NAV_BAR = true;

    private GboardFrostedGlassSettingsRuntime() {}

    public static int sanitizeBlurStrength(int value) {
        return Math.max(MIN_BLUR_STRENGTH, Math.min(MAX_BLUR_STRENGTH, value));
    }

    public static int sanitizeTransparency(int value) {
        return Math.max(0, Math.min(100, value));
    }

    public static int blurStrengthToRadiusPx(int value) {
        int strength = sanitizeBlurStrength(value);
        float span = MAX_BLUR_RADIUS_PX - MIN_BLUR_RADIUS_PX;
        float strengthSpan = MAX_BLUR_STRENGTH - MIN_BLUR_STRENGTH;
        return Math.round(MIN_BLUR_RADIUS_PX
                + (strength - MIN_BLUR_STRENGTH) * (span / strengthSpan));
    }

    private static Context resolveContext() {
        return GlideTrailPreferences.resolveProcessContext();
    }

    public static boolean isUserUnlocked(Context context) {
        if (context == null) return false;
        GlideTrailPreferences.rememberContext(context);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true;
        try {
            UserManager userManager = null;
            Object service = context.getSystemService(Context.USER_SERVICE);
            if (service instanceof UserManager manager) userManager = manager;
            if (userManager == null) userManager = context.getSystemService(UserManager.class);
            return userManager == null || userManager.isUserUnlocked();
        } catch (Throwable unavailable) {
            return false;
        }
    }

    public static boolean isEnabled() {
        try {
            Context ctx = resolveContext();
            if (ctx == null || !isUserUnlocked(ctx)) return false;
            return GlideTrailPreferences.getPrefBoolean(
                    ctx, GlideTrailPreferences.PREF_GLASS_ENABLED, DEFAULT_ENABLED);
        } catch (Throwable ignored) {
            return DEFAULT_ENABLED;
        }
    }

    public static int blurRadiusPx() {
        try {
            Context ctx = resolveContext();
            if (ctx == null || !isUserUnlocked(ctx)) {
                return blurStrengthToRadiusPx(DEFAULT_BLUR_STRENGTH);
            }
            int strength = GlideTrailPreferences.getPrefInt(
                    ctx, GlideTrailPreferences.PREF_GLASS_BLUR_STRENGTH, DEFAULT_BLUR_STRENGTH);
            return blurStrengthToRadiusPx(strength);
        } catch (Throwable ignored) {
            return blurStrengthToRadiusPx(DEFAULT_BLUR_STRENGTH);
        }
    }

    /** Surface background alpha 0-255, or -1 to follow the theme. */
    public static int customOpacityPercent() {
        try {
            Context ctx = resolveContext();
            if (ctx == null || !isUserUnlocked(ctx)) return -1;
            boolean custom = GlideTrailPreferences.getPrefBoolean(
                    ctx, GlideTrailPreferences.PREF_GLASS_CUSTOM_BG_TRANSPARENCY, DEFAULT_CUSTOM_BG_TRANSPARENCY);
            if (custom) {
                int transparency = sanitizeTransparency(GlideTrailPreferences.getPrefInt(
                        ctx, GlideTrailPreferences.PREF_GLASS_BG_TRANSPARENCY, DEFAULT_BG_TRANSPARENCY));
                return Math.round((100 - transparency) * 255f / 100f);
            }
        } catch (Throwable ignored) {
            // Fall through to theme transparency mode when preferences are unavailable.
        }
        return -1;
    }

    /** Key background alpha 0-255, or -1 to follow the theme. */
    public static int customKeyOpacity() {
        try {
            Context ctx = resolveContext();
            if (ctx == null || !isUserUnlocked(ctx)) return -1;
            boolean custom = GlideTrailPreferences.getPrefBoolean(
                    ctx, GlideTrailPreferences.PREF_GLASS_CUSTOM_KEY_TRANSPARENCY, DEFAULT_CUSTOM_KEY_TRANSPARENCY);
            if (custom) {
                int transparency = sanitizeTransparency(GlideTrailPreferences.getPrefInt(
                        ctx, GlideTrailPreferences.PREF_GLASS_KEY_TRANSPARENCY, DEFAULT_KEY_TRANSPARENCY));
                return Math.round((100 - transparency) * 255f / 100f);
            }
        } catch (Throwable ignored) {
            // Fall through to theme key transparency when preferences are unavailable.
        }
        return -1;
    }

    public static boolean isSeamlessNavBarEnabled() {
        try {
            Context ctx = resolveContext();
            if (ctx == null || !isUserUnlocked(ctx)) return false;
            return GlideTrailPreferences.getPrefBoolean(
                    ctx, GlideTrailPreferences.PREF_GLASS_SEAMLESS_NAV_BAR, DEFAULT_SEAMLESS_NAV_BAR);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
