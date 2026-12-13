/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Launcher icon presets. The Custom app icon patch declares one MAIN/LAUNCHER activity-alias per
 * preset ({@code com.zing.zalo.zaxor.icon.<Alias>}, all targeting ZaloLauncherActivity) and enables
 * exactly one. Switching enables the new alias, then disables the others. The enabled alias is the
 * source of truth; {@link ZaxorPrefs#APP_ICON} only caches it.
 *
 * <p>Also called from three Zalo hooks: the notification builder (small icon and accent color), the
 * pinned launcher shortcut and the legacy launcher badge counters (both need the launcher component).
 */
@SuppressWarnings("unused")
public final class CustomIcon {
    private CustomIcon() { }

    private static final String TAG = "CustomIcon";

    /** Alias class prefix. Fixed, never derived from getPackageName(): Clone package keeps component names. */
    private static final String ALIAS_PREFIX = "com.zing.zalo.zaxor.icon.";

    private static final String ORIGINAL_PACKAGE = "com.zing.zalo";

    private static final String STOCK_NOTIFICATION = "ic_stat_notify_zalo";

    static final int ORIGINAL = 0;

    static final int CUSTOM = 11;

    static final int DISGUISE_NOTES = 12;
    static final int DISGUISE_CALCULATOR = 13;
    static final int DISGUISE_CALENDAR = 14;
    static final int DISGUISE_CUSTOM = 15;

    /** Preference values and resource-name keys, in display order. */
    static final String[] KEYS = {
        "original", "nature", "glitch", "pixel",
        "amoled", "cyberpunk", "gold", "minimal", "stealth",
        "black_classic", "black_inverted",
        "custom",
        "disguise_notes", "disguise_calculator", "disguise_calendar", "disguise_custom",
    };

    /** Alias class suffixes. Must match the patch. */
    private static final String[] ALIASES = {
        "Original", "Nature", "Glitch", "Pixel",
        "Amoled", "Cyberpunk", "Gold", "Minimal", "Stealth",
        "BlackClassic", "BlackInverted",
        "Custom",
        "DisguiseNotes", "DisguiseCalculator", "DisguiseCalendar", "DisguiseCustom",
    };

    /** Notification drawable key prefix per preset (disguise presets reuse clean-room monochrome notification icons). */
    private static final String[] NOTIF_KEYS = {
        "", "nature", "glitch", "pixel",
        "amoled", "cyberpunk", "gold", "minimal", "stealth",
        "black_classic", "black_inverted",
        "custom",
        "stealth", "minimal", "amoled", "stealth",
    };

    static final String[] NAMES = {
        "Original", "Nature", "Glitch", "Pixel",
        "AMOLED Black", "Cyberpunk Neon", "Gold VIP", "Minimal White", "Stealth Notes",
        "Black Classic", "Black Inverted",
        "Custom",
        "Disguise: Notes (app name)", "Disguise: Calculator (app name)",
        "Disguise: Calendar (app name)", "Disguise: Alternate Name",
    };

    private static final String[] NAMES_VI = {
        "Mặc định", "Thiên nhiên", "Nhiễu sóng", "Điểm ảnh",
        "Đen AMOLED", "Cyberpunk Neon", "Vàng VIP", "Tối giản Trắng", "Ngụy trang Ghi chú",
        "Đen Trắng (Black)", "Trắng Đen (Noir)",
        "Tùy chỉnh",
        "Ngụy trang tên: Notes", "Ngụy trang tên: Calculator",
        "Ngụy trang tên: Calendar", "Ngụy trang tên riêng",
    };

    static String displayName(int preset, boolean vietnamese) {
        String[] list = vietnamese ? NAMES_VI : NAMES;
        return preset >= 0 && preset < list.length ? list[preset] : list[ORIGINAL];
    }

    /** Returns true when {@code preset} switches both icon and launcher app name disguise. */
    public static boolean isDisguisePreset(int preset) {
        return preset >= DISGUISE_NOTES && preset <= DISGUISE_CUSTOM;
    }

    /** Notification accent per preset; Original keeps Zalo's own color, so its value is unused. */
    private static final int[] ACCENTS = {
        0xFF0068FF, 0xFF5AA032, 0xFF003078, 0xFF0068FF,
        0xFF00B8D4, 0xFFE91E63, 0xFFD4AF37, 0xFF1F2937, 0xFF475569,
        0xFF18181B, 0xFF27272A,
        0xFF0068FF,
        0xFF475569, 0xFF1F2937, 0xFF00B8D4, 0xFF475569,
    };

    private static volatile Context appContext;

    /** Selected preset index, or -1 before the first lookup in this process. */
    private static volatile int selected = -1;

    /** [0] stock notification icon id, [1 + preset] the preset's notification icon id (0 for none). */
    private static volatile int[] notificationIds;

    static int count() {
        return KEYS.length;
    }

    static ComponentName component(Context context, int preset) {
        return new ComponentName(context.getPackageName(), ALIAS_PREFIX + ALIASES[preset]);
    }

    /** Manifest info of the preset's alias, or null when this build does not declare it (Custom without images). */
    static ActivityInfo aliasInfo(Context context, int preset) {
        try {
            return context.getPackageManager().getActivityInfo(component(context, preset),
                PackageManager.MATCH_DISABLED_COMPONENTS);
        } catch (PackageManager.NameNotFoundException | RuntimeException missing) {
            return null;
        }
    }

    static boolean exists(Context context, int preset) {
        return aliasInfo(context, preset) != null;
    }

    static Drawable icon(Context context, int preset) {
        ActivityInfo info = aliasInfo(context, preset);
        if (info == null) return null;
        try {
            return info.loadIcon(context.getPackageManager());
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_APP_ICON, TAG, "icon of " + KEYS[preset] + " unavailable", failure);
            return null;
        }
    }

    private static boolean isEnabled(PackageManager manager, Context context, int preset) {
        ComponentName component = component(context, preset);
        int state;
        try {
            state = manager.getComponentEnabledSetting(component);
        } catch (RuntimeException unknown) {
            return false;
        }
        if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return true;
        if (state != PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) return false;
        ActivityInfo info = aliasInfo(context, preset);
        return info != null && info.enabled;
    }

    /**
     * Index of the active preset, read from PackageManager once per process and cached.
     * If an APK upgrade removed the previously active alias leaving 0 enabled launcher icons,
     * automatically restores a declared alias so Zalo never disappears from the home screen.
     */
    static int selected(Context context) {
        int cached = selected;
        if (cached >= 0) return cached;
        PackageManager manager = context.getPackageManager();
        String saved = ZaxorPrefs.of(context).getString(ZaxorPrefs.APP_ICON, null);
        int found = -1;
        int enabledCount = 0;
        for (int preset = 0; preset < KEYS.length; preset++) {
            if (!isEnabled(manager, context, preset)) continue;
            enabledCount++;
            if (found < 0 || KEYS[preset].equals(saved)) found = preset;
        }
        if (enabledCount == 0) {
            int fallback = indexOf(saved);
            if (fallback < 0 || !exists(context, fallback)) fallback = ORIGINAL;
            if (!exists(context, fallback)) {
                for (int i = 0; i < KEYS.length; i++) {
                    if (exists(context, i)) {
                        fallback = i;
                        break;
                    }
                }
            }
            if (exists(context, fallback)) {
                ZaxorLog.i(Patch.CUSTOM_APP_ICON, TAG,
                    "no launcher alias enabled after upgrade, restoring " + KEYS[fallback]);
                select(context, fallback);
                return selected;
            }
            found = fallback;
        }
        if (found < 0) found = indexOf(saved);
        if (found < 0) found = ORIGINAL;
        if (!KEYS[found].equals(saved)) ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.APP_ICON, KEYS[found]).apply();
        selected = found;
        return found;
    }

    private static int indexOf(String key) {
        for (int preset = 0; preset < KEYS.length; preset++) {
            if (KEYS[preset].equals(key)) return preset;
        }
        return -1;
    }

    /** Enables {@code preset}'s alias, then disables every other one. Returns false if nothing changed. */
    static boolean select(Context context, int preset) {
        if (!exists(context, preset)) return false;
        PackageManager manager = context.getPackageManager();
        // Enable first so a main activity always exists (otherwise dynamic shortcuts and share targets are dropped).
        manager.setComponentEnabledSetting(component(context, preset),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        for (int other = 0; other < KEYS.length; other++) {
            if (other == preset || !exists(context, other)) continue;
            manager.setComponentEnabledSetting(component(context, other),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
        }
        selected = preset;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.APP_ICON, KEYS[preset]).apply();
        ZaxorLog.i(Patch.CUSTOM_APP_ICON, TAG, "app icon set to " + KEYS[preset]);
        return true;
    }

    private static Context context() {
        Context context = appContext;
        if (context == null) {
            context = ZaloEnv.appContext(Patch.CUSTOM_APP_ICON);
            appContext = context;
        }
        return context;
    }

    private static int drawableId(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        // Under Clone package the resource table keeps the original package name.
        if (id == 0) id = context.getResources().getIdentifier(name, "drawable", ORIGINAL_PACKAGE);
        return id;
    }

    private static int[] notificationIds(Context context) {
        int[] ids = notificationIds;
        if (ids != null) return ids;
        ids = new int[KEYS.length + 1];
        ids[0] = drawableId(context, STOCK_NOTIFICATION);
        for (int preset = 0; preset < KEYS.length; preset++) {
            String notifKey = NOTIF_KEYS[preset];
            ids[preset + 1] = notifKey.isEmpty() ? 0 : drawableId(context, "zaxor_icon_" + notifKey + "_notification");
        }
        notificationIds = ids;
        return ids;
    }

    /**
     * NotificationCompat.Builder.build() hook, before the platform builder is created. When the
     * template carries Zalo's stock small icon (or a preset icon from an earlier build of the same
     * builder), swaps it for the selected preset's icon and returns the preset accent; otherwise
     * returns {@code color} unchanged. Never throws.
     */
    public static int applyNotification(Notification template, int color) {
        try {
            if (template == null || template.icon == 0) return color;
            Context context = context();
            if (context == null) return color;
            int[] ids = notificationIds(context);
            int icon = template.icon;
            boolean ours = icon == ids[0];
            for (int index = 1; !ours && index < ids.length; index++) ours = ids[index] != 0 && icon == ids[index];
            if (!ours) return color;
            int preset = selected(context);
            int replacement = ids[preset + 1];
            if (replacement == 0) {
                if (ids[0] != 0) template.icon = ids[0];
                return color;
            }
            template.icon = replacement;
            return ACCENTS[preset];
        } catch (Throwable failure) {
            swallow("notification icon swap failed", failure);
            return color;
        }
    }

    /**
     * Notification accent of the active preset, or 0 when the preset is Original (or no icon presets
     * are declared). Never throws.
     */
    static int presetAccent(Context context) {
        try {
            int preset = selected(context);
            return preset == ORIGINAL ? 0 : ACCENTS[preset];
        } catch (Throwable failure) {
            swallow("preset accent lookup failed", failure);
            return 0;
        }
    }

    /** Pinned launcher shortcut activity: the active alias class instead of SplashActivity. Never throws. */
    public static String launcherComponentClass(String original) {
        try {
            Context context = context();
            if (context == null) return original;
            return ALIAS_PREFIX + ALIASES[selected(context)];
        } catch (Throwable failure) {
            swallow("launcher component lookup failed", failure);
            return original;
        }
    }

    /**
     * Legacy badge counters build {@code getPackageName() + suffix}; returns the active alias suffix.
     * Called outside Zalo's try block, so this must never throw.
     */
    public static String badgeClassSuffix(String original) {
        try {
            Context context = context();
            if (context == null) return original;
            return ".zaxor.icon." + ALIASES[selected(context)];
        } catch (Throwable failure) {
            swallow("badge class lookup failed", failure);
            return original;
        }
    }

    private static void swallow(String message, Throwable failure) {
        try {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_APP_ICON, TAG, message, failure);
        } catch (Throwable ignored) {
            // Logging must not break a notification or a launcher broadcast.
        }
    }
}
