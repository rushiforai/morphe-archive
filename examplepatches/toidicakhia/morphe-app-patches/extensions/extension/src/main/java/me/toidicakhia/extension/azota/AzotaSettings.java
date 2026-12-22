/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.azota;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.shared.settings.BoolSetting;
import me.toidicakhia.extension.shared.settings.ChoiceSetting;
import me.toidicakhia.extension.shared.settings.PrefsProvider;

/**
 * Persistent preferences and runtime patch state for Azota Student patches.
 * Runtime toggles default off when Patches Settings is included. Builds without
 * the settings screen keep their existing enabled defaults.
 */
public final class AzotaSettings {

    public static final String PREFS_NAME = "azota_patches_prefs";
    static final String FLUTTER_PREFS_NAME = "FlutterSharedPreferences";
    private static final int BUILD_FLAG_PATCHES_SETTINGS = 1 << 2;
    private static final boolean RUNTIME_DEFAULT = runtimeDefault(AzotaRuntime.getBuildPatchFlags());

    private static volatile Context appContext;
    private static volatile SharedPreferences testAzotaPrefs;
    private static volatile SharedPreferences testFlutterPrefs;

    private static final AtomicBoolean appLeaveWatcherApplied = new AtomicBoolean(false);
    private static final AtomicBoolean allowScreenshotsApplied = new AtomicBoolean(false);

    private static final PrefsProvider PREFS_PROVIDER = new PrefsProvider() {
        @Override
        public SharedPreferences read() {
            SharedPreferences override = testAzotaPrefs;
            if (override != null) {
                return override;
            }
            Context ctx = appContext;
            return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }

        @Override
        public SharedPreferences write(Context context) {
            SharedPreferences override = testAzotaPrefs;
            if (override != null) {
                return override;
            }
            if (context != null) {
                init(context);
            }
            return read();
        }
    };

    public static final BoolSetting APP_LEAVE_MASTER =
            new BoolSetting("azota_app_leave_master", RUNTIME_DEFAULT, PREFS_PROVIDER);
    public static final BoolSetting KEEP_APP_RESUMED =
            new BoolSetting("azota_keep_app_resumed", RUNTIME_DEFAULT, PREFS_PROVIDER);
    public static final BoolSetting KEEP_WEBVIEW_VISIBLE =
            new BoolSetting("azota_keep_webview_visible", RUNTIME_DEFAULT, PREFS_PROVIDER);
    public static final BoolSetting WEB_ANTI_WATCHER_JS =
            new BoolSetting("azota_web_anti_watcher_js", RUNTIME_DEFAULT, PREFS_PROVIDER);
    public static final BoolSetting CLEAR_EXAM_LOGS_STARTUP =
            new BoolSetting("azota_clear_exam_logs_startup", RUNTIME_DEFAULT, PREFS_PROVIDER);

    public static final BoolSetting ALLOW_SCREENSHOTS_MASTER =
            new BoolSetting("azota_allow_screenshots_master", RUNTIME_DEFAULT, PREFS_PROVIDER);
    public static final BoolSetting BYPASS_FLAG_SECURE =
            new BoolSetting("azota_bypass_flag_secure", RUNTIME_DEFAULT, PREFS_PROVIDER);
    public static final BoolSetting SUPPRESS_CAPTURE_CALLBACKS =
            new BoolSetting("azota_suppress_capture_callbacks", RUNTIME_DEFAULT, PREFS_PROVIDER);

    public static final ChoiceSetting<String> DISPLAY_LANGUAGE =
            new ChoiceSetting<>("azota_display_language", "auto", PREFS_PROVIDER, "auto", "vi", "en");

    private AzotaSettings() {
    }

    static boolean runtimeDefault(int buildFlags) {
        return (buildFlags & BUILD_FLAG_PATCHES_SETTINGS) == 0;
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        // In Application.attachBaseContext(), getApplicationContext() can return null on real Android.
        Context resolved = context.getApplicationContext();
        appContext = resolved != null ? resolved : context;
    }

    public static void markAppLeaveWatcherPatchApplied() {
        appLeaveWatcherApplied.set(true);
    }

    public static void markAllowScreenshotsPatchApplied() {
        allowScreenshotsApplied.set(true);
    }

    public static boolean isAppLeaveWatcherPatchApplied() {
        return appLeaveWatcherApplied.get();
    }

    public static boolean isAllowScreenshotsPatchApplied() {
        return allowScreenshotsApplied.get();
    }

    public static boolean isKeepAppResumedActive() {
        return APP_LEAVE_MASTER.get() && KEEP_APP_RESUMED.get();
    }

    public static boolean isKeepWebViewVisibleActive() {
        return APP_LEAVE_MASTER.get() && KEEP_WEBVIEW_VISIBLE.get();
    }

    public static boolean isWebAntiWatcherActive() {
        return APP_LEAVE_MASTER.get() && WEB_ANTI_WATCHER_JS.get();
    }

    public static boolean isClearExamLogsOnStartupActive() {
        return APP_LEAVE_MASTER.get() && CLEAR_EXAM_LOGS_STARTUP.get();
    }

    public static boolean isBypassFlagSecureActive() {
        return ALLOW_SCREENSHOTS_MASTER.get() && BYPASS_FLAG_SECURE.get();
    }

    public static boolean isSuppressCaptureCallbacksActive() {
        return ALLOW_SCREENSHOTS_MASTER.get() && SUPPRESS_CAPTURE_CALLBACKS.get();
    }

    public static int getAppliedRuntimePatchCount() {
        return (isAppLeaveWatcherPatchApplied() ? 1 : 0)
                + (isAllowScreenshotsPatchApplied() ? 1 : 0);
    }

    public static int getEnabledRuntimePatchCount() {
        int enabled = 0;
        if (isAppLeaveWatcherPatchApplied() && APP_LEAVE_MASTER.get()
                && (KEEP_APP_RESUMED.get()
                || KEEP_WEBVIEW_VISIBLE.get()
                || WEB_ANTI_WATCHER_JS.get()
                || CLEAR_EXAM_LOGS_STARTUP.get())) {
            enabled++;
        }
        if (isAllowScreenshotsPatchApplied() && ALLOW_SCREENSHOTS_MASTER.get()
                && (BYPASS_FLAG_SECURE.get() || SUPPRESS_CAPTURE_CALLBACKS.get())) {
            enabled++;
        }
        return enabled;
    }

    public static String getActiveBadgeText() {
        int applied = getAppliedRuntimePatchCount();
        return applied > 0 ? getEnabledRuntimePatchCount() + "/" + applied : "";
    }

    public static String resolveEffectiveLanguage() {
        String configured = DISPLAY_LANGUAGE.get();
        if ("en".equals(configured) || "vi".equals(configured)) {
            return configured;
        }
        SharedPreferences flutter = getFlutterPrefs(null);
        if (flutter != null) {
            String appLang = flutter.getString("flutter.APP_LANGUAGE_CODE", null);
            if (isNonBlank(appLang)) {
                return normalizeLanguage(appLang);
            }
            String legacyLang = flutter.getString("flutter.LANG_CODE_AZT_STUDENT", null);
            if (isNonBlank(legacyLang)) {
                return normalizeLanguage(legacyLang);
            }
        }
        return normalizeLanguage(Locale.getDefault().getLanguage());
    }

    public static void clearExamLogsOnStartup() {
        if (!isClearExamLogsOnStartupActive()) {
            return;
        }
        try {
            clearExamLogsNow(null);
        } catch (Throwable ignored) {
            // Guard startup/storage edge cases.
        }
    }

    public static int clearExamLogsNow(Context context) {
        SharedPreferences flutter = getFlutterPrefs(context);
        if (flutter == null) {
            return 0;
        }
        List<String> keysToRemove = new ArrayList<>();
        for (String key : flutter.getAll().keySet()) {
            if (key != null && (key.startsWith("flutter.exam_")
                    || "flutter.pending_test_logs".equals(key)
                    || "flutter.dead_test_logs".equals(key))) {
                keysToRemove.add(key);
            }
        }
        if (keysToRemove.isEmpty()) {
            return 0;
        }
        SharedPreferences.Editor editor = flutter.edit();
        for (String key : keysToRemove) {
            editor.remove(key);
        }
        editor.apply();
        return keysToRemove.size();
    }

    private static SharedPreferences getFlutterPrefs(Context context) {
        SharedPreferences override = testFlutterPrefs;
        if (override != null) {
            return override;
        }
        Context ctx = context != null ? context : appContext;
        return ctx == null ? null : ctx.getSharedPreferences(FLUTTER_PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean isNonBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static String normalizeLanguage(String raw) {
        return raw != null && raw.trim().toLowerCase(Locale.ROOT).startsWith("en") ? "en" : "vi";
    }

    static void setPrefsForTest(SharedPreferences azotaPrefs, SharedPreferences flutterPrefs) {
        testAzotaPrefs = azotaPrefs;
        testFlutterPrefs = flutterPrefs;
    }

    static void resetForTest() {
        appContext = null;
        testAzotaPrefs = null;
        testFlutterPrefs = null;
        appLeaveWatcherApplied.set(false);
        allowScreenshotsApplied.set(false);
    }
}
