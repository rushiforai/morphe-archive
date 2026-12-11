/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosIconManager.java
// Java / Android API 26+ / Clean-room 6-preset Adaptive Launcher Icon live switcher for Photos X0R

package app.zaxor.extension.photos;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;

import java.util.Locale;

/**
 * Live launcher icon switcher for Google Photos X0R.
 *
 * <p>The {@code Custom app name & launcher icons} patch declares 6 {@code MAIN/LAUNCHER}
 * {@code <activity-alias>} entries ({@code com.google.android.apps.photos.zaxor.icon.<Alias>}),
 * keeping exactly one enabled at any time. Enables the new alias BEFORE disabling others so
 * shortcuts and launcher pins are preserved, and stays fully compatible with side-by-side Clone
 * installs by deriving {@link ComponentName} from {@code context.getPackageName()}.
 */
@SuppressWarnings("unused")
public final class PhotosIconManager {

    public static final String ALIAS_PREFIX = "com.google.android.apps.photos.zaxor.icon.";

    public static final String[] KEYS = {
            "stock", "prism", "amoled", "emerald", "indigo", "stealth"
    };

    public static final String[] ALIASES = {
            "Stock", "Prism", "Amoled", "Emerald", "Indigo", "Stealth"
    };

    public static final String[] NAMES_EN = {
            "Stock Pinwheel",
            "KazeXor Prism Aperture",
            "AMOLED Pure Black",
            "Emerald Optical",
            "Cyber Indigo",
            "Stealth Gallery"
    };

    public static final String[] NAMES_VI = {
            "Gốc Google Photos",
            "KazeXor Lăng Kính",
            "Đen Tuyền AMOLED",
            "Ngọc Lục Bảo Optical",
            "Cyber Indigo",
            "Thư Viện Ẩn Danh"
    };

    private static volatile int cachedSelected = -1;

    private PhotosIconManager() {
    }

    public static String normalizePresetKey(String raw) {
        if (raw == null) return "stock";
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        for (String key : KEYS) {
            if (key.equals(norm)) return key;
        }
        return "stock";
    }

    public static int indexOfKey(String key) {
        String norm = normalizePresetKey(key);
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(norm)) return i;
        }
        return 0;
    }

    public static String displayName(int preset, boolean vi) {
        String[] list = vi ? NAMES_VI : NAMES_EN;
        return (preset >= 0 && preset < list.length) ? list[preset] : list[0];
    }

    public static ComponentName componentFor(Context ctx, int preset) {
        int idx = (preset >= 0 && preset < ALIASES.length) ? preset : 0;
        String pkg = ctx != null ? ctx.getPackageName() : "com.google.android.apps.photos";
        return new ComponentName(pkg, ALIAS_PREFIX + ALIASES[idx]);
    }

    public static boolean hasDeclaredAliases(Context ctx) {
        if (ctx == null) return false;
        for (int i = 0; i < ALIASES.length; i++) {
            if (aliasInfo(ctx, i) != null) return true;
        }
        return false;
    }

    private static ActivityInfo aliasInfo(Context ctx, int preset) {
        try {
            return ctx.getPackageManager().getActivityInfo(
                    componentFor(ctx, preset),
                    PackageManager.MATCH_DISABLED_COMPONENTS
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isAliasEnabled(PackageManager pm, Context ctx, int preset) {
        try {
            ComponentName cn = componentFor(ctx, preset);
            int state = pm.getComponentEnabledSetting(cn);
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return true;
            if (state != PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) return false;
            ActivityInfo info = aliasInfo(ctx, preset);
            return info != null && info.enabled;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getSelectedIndex(Context ctx) {
        int cached = cachedSelected;
        if (cached >= 0 && cached < KEYS.length) return cached;
        if (ctx == null) return indexOfKey(PhotosSettings.getIconPreset());
        PackageManager pm = ctx.getPackageManager();
        if (pm == null || !hasDeclaredAliases(ctx)) {
            return indexOfKey(PhotosSettings.getIconPreset());
        }
        String saved = PhotosSettings.getIconPreset();
        int found = -1;
        int enabledCount = 0;
        for (int i = 0; i < KEYS.length; i++) {
            if (isAliasEnabled(pm, ctx, i)) {
                enabledCount++;
                if (found < 0 || KEYS[i].equals(saved)) {
                    found = i;
                }
            }
        }
        if (enabledCount == 0) {
            int fallback = indexOfKey(saved);
            if (aliasInfo(ctx, fallback) == null) fallback = 0;
            if (aliasInfo(ctx, fallback) != null) {
                selectPreset(ctx, fallback);
                return cachedSelected >= 0 ? cachedSelected : fallback;
            }
            found = fallback;
        }
        if (found < 0) found = indexOfKey(saved);
        cachedSelected = found;
        return found;
    }

    public static boolean selectPreset(Context ctx, int preset) {
        if (ctx == null || preset < 0 || preset >= KEYS.length) return false;
        if (aliasInfo(ctx, preset) == null) return false;
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm == null) return false;
            // Enable the target alias FIRST so Android always sees a valid MAIN/LAUNCHER activity.
            pm.setComponentEnabledSetting(
                    componentFor(ctx, preset),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
            );
            for (int other = 0; other < KEYS.length; other++) {
                if (other == preset || aliasInfo(ctx, other) == null) continue;
                pm.setComponentEnabledSetting(
                        componentFor(ctx, other),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                );
            }
            cachedSelected = preset;
            PhotosSettings.setIconPreset(KEYS[preset]);
            PhotosHooks.recordHit("launcher_icon_switch");
            PhotosLogger.info("Launcher icon switched to " + KEYS[preset]);
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("Launcher icon switch failed", e);
            return false;
        }
    }

    public static String formatCurrentBadge(Context ctx, boolean vi) {
        int idx = getSelectedIndex(ctx);
        return displayName(idx, vi);
    }

    public static void resetForTesting() {
        cachedSelected = -1;
    }
}
