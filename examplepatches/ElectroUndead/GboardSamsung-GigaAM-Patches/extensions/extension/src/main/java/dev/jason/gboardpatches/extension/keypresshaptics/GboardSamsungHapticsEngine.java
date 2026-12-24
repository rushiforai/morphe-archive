package dev.jason.gboardpatches.extension.keypresshaptics;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;

import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsEngine;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Samsung One UI haptic profile engine ported from Samsung Keyboard 5.9.50.10 (Lfh/e;, Lvl0/d;).
 * Runs strictly on a dedicated high-priority HandlerThread and falls back cleanly to standard
 * Android VibrationEffect APIs on non-Samsung devices.
 */
public final class GboardSamsungHapticsEngine {
    public static final int PROFILE_STOCK = 0;
    public static final int PROFILE_SAMSUNG_TOUCH = 1;
    public static final int PROFILE_SAMSUNG_CRISP = 2;
    public static final int PROFILE_SAMSUNG_DELICATE = 3;
    public static final int PROFILE_CUSTOM_DURATION = 4;

    public static final String PREF_PROFILE = "pref_samsung_haptics_profile";
    public static final String PREF_CUSTOM_DURATION_MS = "pref_samsung_haptics_custom_duration_ms";
    public static final String PREF_DELETE_ACCENT = "pref_samsung_haptics_delete_accent";
    public static final String PREF_CURSOR_SWIPE_HAPTIC = "pref_samsung_haptics_cursor_swipe";
    private static final String PREF_SAVED_STOCK_VIBRATION = "pref_samsung_haptics_saved_stock_vibrate";

    public static final int DEFAULT_PROFILE = PROFILE_STOCK;
    public static final int DEFAULT_CUSTOM_DURATION_MS = 18;
    public static final int MIN_CUSTOM_DURATION_MS = 1;
    public static final int MAX_CUSTOM_DURATION_MS = 255;
    public static final boolean DEFAULT_DELETE_ACCENT = true;
    public static final boolean DEFAULT_CURSOR_SWIPE_HAPTIC = false;

    // Samsung Keyboard 5.9.50.10 verified HapticFeedbackConstants codes and fallback indices
    private static final int CODE_KEY_TOUCH = 100;      // Lfh/e; default key tap
    private static final int CODE_NORMAL = 1;           // Lvl0/d; normalVibration
    private static final int CODE_ERROR = 5;            // Lvl0/d; errorVibration (delete accent)
    private static final int CODE_WATCH = 16;           // Lvl0/d; watchVibration (delicate)
    private static final int CODE_SKIP_TYPE1 = 41;      // Lfh/e; skipped when supportedVibrationType == 1

    private static final int FALLBACK_INDEX_NORMAL = 50025; // 0xc369
    private static final int FALLBACK_INDEX_ERROR = 50029;  // 0xc36d
    private static final int FALLBACK_INDEX_WATCH = 50040;  // 0xc378

    private static volatile Handler sHandler;
    private static volatile AudioAttributes sTouchAttributes;
    private static volatile Boolean sSemAvailable;
    private static Method sSemGetVibrationIndex;
    private static Method sSemCreateWaveform;
    private static Method sSemGetSupportedVibrationType;
    private static Object sMagTouch;
    private static Object sMagMax;
    private static Object sMagMin;

    private GboardSamsungHapticsEngine() {
    }

    public static boolean isActive(Context context) {
        return getProfile(context) != PROFILE_STOCK;
    }

    public static int normalizeProfile(int profile) {
        if (profile == PROFILE_SAMSUNG_CRISP || profile == PROFILE_SAMSUNG_DELICATE) {
            return PROFILE_SAMSUNG_TOUCH;
        }
        if (profile == PROFILE_SAMSUNG_TOUCH || profile == PROFILE_CUSTOM_DURATION) {
            return profile;
        }
        return PROFILE_STOCK;
    }

    public static int getProfile(Context context) {
        if (context == null) {
            return DEFAULT_PROFILE;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            if (prefs == null) {
                return DEFAULT_PROFILE;
            }
            return normalizeProfile(prefs.getInt(PREF_PROFILE, DEFAULT_PROFILE));
        } catch (Throwable ignored) {
            return DEFAULT_PROFILE;
        }
    }

    public static boolean writeProfile(Context context, int profile) {
        int normalized = normalizeProfile(profile);
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            if (prefs == null) {
                return false;
            }
            boolean ok = prefs.edit().putInt(PREF_PROFILE, normalized).commit();
            syncStockGboardVibration(context, normalized != PROFILE_STOCK);
            if (ok) {
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Haptics", "profile changed -> " + normalized + " (raw=" + profile + ")");
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getCustomDurationMs(Context context) {
        if (context == null) {
            return DEFAULT_CUSTOM_DURATION_MS;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            if (prefs == null) {
                return DEFAULT_CUSTOM_DURATION_MS;
            }
            return clampDuration(prefs.getInt(PREF_CUSTOM_DURATION_MS, DEFAULT_CUSTOM_DURATION_MS));
        } catch (Throwable ignored) {
            return DEFAULT_CUSTOM_DURATION_MS;
        }
    }

    public static boolean writeCustomDurationMs(Context context, int durationMs) {
        int clamped = clampDuration(durationMs);
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            boolean ok = prefs != null && prefs.edit().putInt(PREF_CUSTOM_DURATION_MS, clamped).commit();
            if (ok) {
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Haptics", "customDurationMs -> " + clamped);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isDeleteAccentEnabled(Context context) {
        if (context == null) {
            return DEFAULT_DELETE_ACCENT;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            return prefs == null ? DEFAULT_DELETE_ACCENT
                    : prefs.getBoolean(PREF_DELETE_ACCENT, DEFAULT_DELETE_ACCENT);
        } catch (Throwable ignored) {
            return DEFAULT_DELETE_ACCENT;
        }
    }

    public static boolean writeDeleteAccentEnabled(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            boolean ok = prefs != null && prefs.edit().putBoolean(PREF_DELETE_ACCENT, enabled).commit();
            if (ok) {
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Haptics", "deleteAccent -> " + enabled);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isCursorSwipeHapticEnabled(Context context) {
        if (context == null) {
            return DEFAULT_CURSOR_SWIPE_HAPTIC;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            return prefs == null ? DEFAULT_CURSOR_SWIPE_HAPTIC
                    : prefs.getBoolean(PREF_CURSOR_SWIPE_HAPTIC, DEFAULT_CURSOR_SWIPE_HAPTIC);
        } catch (Throwable ignored) {
            return DEFAULT_CURSOR_SWIPE_HAPTIC;
        }
    }

    public static boolean writeCursorSwipeHapticEnabled(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            boolean ok = prefs != null && prefs.edit().putBoolean(PREF_CURSOR_SWIPE_HAPTIC, enabled).commit();
            if (ok) {
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Haptics", "cursorSwipeHaptic -> " + enabled);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int clampDuration(int ms) {
        return Math.max(MIN_CUSTOM_DURATION_MS, Math.min(MAX_CUSTOM_DURATION_MS, ms));
    }

    public static boolean isSamsungApiAvailable() {
        Boolean cached = sSemAvailable;
        if (cached != null) {
            return cached;
        }
        boolean ok = false;
        try {
            Class<?> magClass = Class.forName("android.os.VibrationEffect$SemMagnitudeType");
            sMagTouch = readEnumConstant(magClass, "TYPE_TOUCH");
            sMagMax = readEnumConstant(magClass, "TYPE_MAX");
            sMagMin = readEnumConstant(magClass, "TYPE_MIN");
            sSemGetVibrationIndex = HapticFeedbackConstants.class.getMethod(
                    "semGetVibrationIndex", int.class);
            sSemCreateWaveform = VibrationEffect.class.getMethod(
                    "semCreateWaveform", int.class, int.class, magClass);
            try {
                sSemGetSupportedVibrationType = Vibrator.class.getMethod(
                        "semGetSupportedVibrationType");
            } catch (Throwable ignored) {
                sSemGetSupportedVibrationType = null;
            }
            ok = (sMagTouch != null && sSemGetVibrationIndex != null && sSemCreateWaveform != null);
        } catch (Throwable ignored) {
            ok = false;
        }
        sSemAvailable = ok;
        return ok;
    }

    private static Object readEnumConstant(Class<?> enumClass, String name) {
        try {
            Object[] constants = enumClass.getEnumConstants();
            if (constants != null) {
                for (Object c : constants) {
                    if (c instanceof Enum<?> e && name.equals(e.name())) {
                        return c;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static void play(Context context, int soundRole) {
        if (context == null) {
            return;
        }
        int profile = getProfile(context);
        if (profile == PROFILE_STOCK) {
            return;
        }
        boolean accent = (soundRole == GboardKeySoundsEngine.ROLE_FUNCTION)
                || (soundRole == GboardKeySoundsEngine.ROLE_BACK
                        && isDeleteAccentEnabled(context));
        playInternal(context, profile, accent, false);
    }

    public static void playDeleteHold(Context context) {
        if (context == null) {
            return;
        }
        int profile = getProfile(context);
        if (profile == PROFILE_STOCK) {
            return;
        }
        playInternal(context, profile, false, false, true);
    }

    public static void playCursorTick(Context context) {
        if (context == null || !isCursorSwipeHapticEnabled(context)) {
            return;
        }
        if (!isSystemHapticsEnabled(context)) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        ensureHandler().post(() -> vibrateCursorTickNow(appCtx));
    }

    private static volatile android.os.VibrationAttributes sImeVibrationAttributes;
    private static volatile String sResolvedUsageName = "TOUCH";

    private static void vibrateCursorTickNow(Context context) {
        try {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }
            AudioAttributes attrs = getTouchAttributes();
            if (isSamsungApiAvailable()) {
                Object created = sSemCreateWaveform.invoke(null, SEM_TYPE_HONEYBOARD_TICK, -1, sMagTouch);
                if (created instanceof VibrationEffect effect) {
                    vibrateIme(vibrator, effect, attrs);
                    dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                            "Haptics",
                            "cursorTick honeyboard mType=" + SEM_TYPE_HONEYBOARD_TICK
                                    + " mag=" + sMagTouch + " usage=" + sResolvedUsageName);
                    return;
                }
            }
            VibrationEffect fallback = VibrationEffect.createOneShot(7L, 110);
            vibrateIme(vibrator, fallback, attrs);
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                    "Haptics", "cursorTick fallback semAvail=" + isSamsungApiAvailable()
                            + " usage=" + sResolvedUsageName);
        } catch (Throwable error) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "Haptics", "vibrateCursorTickNow failed", error);
        }
    }

    public static void playPreview(Context context, int profile) {
        if (context == null) {
            return;
        }
        int normalized = normalizeProfile(profile);
        playInternal(context, normalized == PROFILE_STOCK ? PROFILE_SAMSUNG_TOUCH : normalized,
                false, true, false);
    }

    public static void playDeleteAccentPreview(Context context) {
        if (context == null) {
            return;
        }
        int profile = getProfile(context);
        playInternal(context, profile == PROFILE_STOCK ? PROFILE_SAMSUNG_TOUCH : profile,
                true, true, false);
    }

    private static void playInternal(Context context, int profile, boolean accent, boolean forcePreview) {
        playInternal(context, profile, accent, forcePreview, false);
    }

    private static void playInternal(
            Context context, int profile, boolean accent, boolean forcePreview, boolean deleteHold) {
        if (!forcePreview && !isSystemHapticsEnabled(context)) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        final int durationMs = (profile == PROFILE_CUSTOM_DURATION)
                ? getCustomDurationMs(appCtx) : DEFAULT_CUSTOM_DURATION_MS;
        ensureHandler().post(() -> vibrateNow(appCtx, profile, accent, deleteHold, durationMs));
    }

    private static final int SEM_TYPE_HONEYBOARD_TAP = 50025;
    private static final int SEM_TYPE_HONEYBOARD_TICK = 50065;
    private static final int SEM_TYPE_HONEYBOARD_ACCENT = 50075;

    private static void vibrateNow(
            Context context, int profile, boolean accent, boolean deleteHold, int customDurationMs) {
        try {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }
            if (profile == PROFILE_CUSTOM_DURATION) {
                int ms = clampDuration(customDurationMs);
                VibrationEffect effect = VibrationEffect.createOneShot(
                        ms, VibrationEffect.DEFAULT_AMPLITUDE);
                vibrateIme(vibrator, effect, getTouchAttributes());
                return;
            }

            AudioAttributes attrs = getTouchAttributes();
            if (isSamsungApiAvailable()) {
                // Soft Samsung One UI feel: 50065 (light tick) for regular keys & hold repeat,
                // 50025 (normal tap) for function keys & Delete accent (no heavy 50075 buzz).
                int semType;
                if (deleteHold) {
                    semType = SEM_TYPE_HONEYBOARD_TICK;
                } else if (accent) {
                    semType = SEM_TYPE_HONEYBOARD_TAP;
                } else {
                    semType = SEM_TYPE_HONEYBOARD_TICK;
                }
                Object created = sSemCreateWaveform.invoke(null, semType, -1, sMagTouch);
                if (created instanceof VibrationEffect effect) {
                    vibrateIme(vibrator, effect, attrs);
                    dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                            "Haptics",
                            "honeyboard profile=" + profile + " accent=" + accent
                                    + " hold=" + deleteHold + " mType=" + semType
                                    + " mag=" + sMagTouch + " usage=" + sResolvedUsageName);
                    return;
                }
            }

            // Standard Android fallback for non-Samsung devices
            VibrationEffect fallback;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (accent) {
                    fallback = VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK);
                } else {
                    fallback = VibrationEffect.createOneShot(7L, 110);
                }
            } else {
                long ms = accent ? 12L : 7L;
                fallback = VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE);
            }
            vibrateIme(vibrator, fallback, attrs);
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                    "Haptics",
                    "fallback profile=" + profile + " accent=" + accent
                            + " hold=" + deleteHold + " semAvail=" + isSamsungApiAvailable()
                            + " usage=" + sResolvedUsageName);
        } catch (Throwable error) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "Haptics", "vibrateNow failed", error);
        }
    }

    private static void vibrateIme(
            Vibrator vibrator, VibrationEffect effect, AudioAttributes fallbackAttrs) {
        if (Build.VERSION.SDK_INT >= 33) {
            android.os.VibrationAttributes attrs = sImeVibrationAttributes;
            if (attrs == null) {
                try {
                    // Prefer USAGE_IME (respects Samsung keyboard vibration slider); fallback to USAGE_TOUCH.
                    int usage = android.os.VibrationAttributes.USAGE_TOUCH;
                    String name = "TOUCH";
                    try {
                        java.lang.reflect.Field imeField =
                                android.os.VibrationAttributes.class.getField("USAGE_IME");
                        usage = imeField.getInt(null);
                        name = "IME";
                    } catch (Throwable ignored) {
                    }
                    attrs = android.os.VibrationAttributes.createForUsage(usage);
                    sResolvedUsageName = name;
                    sImeVibrationAttributes = attrs;
                } catch (Throwable ignored) {
                }
            }
            if (attrs != null) {
                try {
                    vibrator.vibrate(effect, attrs);
                    return;
                } catch (Throwable ignored) {
                }
            }
        }
        vibrator.vibrate(effect, fallbackAttrs);
    }

    private static int readSupportedVibrationType(Vibrator vibrator) {
        if (sSemGetSupportedVibrationType == null || vibrator == null) {
            return -1;
        }
        try {
            Object res = sSemGetSupportedVibrationType.invoke(vibrator);
            return res instanceof Integer i ? i : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static int resolveSemIndex(int code, int fallbackIndex) {
        try {
            Object res = sSemGetVibrationIndex.invoke(null, code);
            if (res instanceof Integer i && i > 0) {
                return i;
            }
        } catch (Throwable ignored) {
        }
        return fallbackIndex;
    }

    private static AudioAttributes getTouchAttributes() {
        AudioAttributes cached = sTouchAttributes;
        if (cached != null) {
            return cached;
        }
        AudioAttributes created = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_UNKNOWN)
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .build();
        sTouchAttributes = created;
        return created;
    }

    private static Handler ensureHandler() {
        Handler h = sHandler;
        if (h != null) {
            return h;
        }
        synchronized (GboardSamsungHapticsEngine.class) {
            if (sHandler == null) {
                HandlerThread thread = new HandlerThread("GbsVibrationThread", -19);
                thread.start();
                sHandler = new Handler(thread.getLooper());
            }
            return sHandler;
        }
    }

    private static boolean isSystemHapticsEnabled(Context ctx) {
        try {
            return Settings.System.getInt(
                    ctx.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Automatically mutes stock Gboard keypress vibration when a Samsung/custom profile is active
     * so both motors/curves never fire together, and restores the prior state on return to Stock.
     */
    private static void syncStockGboardVibration(Context context, boolean customActive) {
        if (context == null) {
            return;
        }
        try {
            String pkg = context.getPackageName();
            if (pkg == null || pkg.isEmpty()) {
                return;
            }
            SharedPreferences stock = GboardPatchesSettings.openPreferences(
                    context, pkg + "_preferences");
            SharedPreferences ext = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            if (stock == null || ext == null) {
                return;
            }
            if (customActive) {
                boolean wasOn = false;
                StringBuilder mutedKeys = new StringBuilder();
                SharedPreferences.Editor ed = stock.edit();
                Map<String, ?> all = stock.getAll();
                if (all != null) {
                    for (Map.Entry<String, ?> e : all.entrySet()) {
                        String k = e.getKey();
                        Object v = e.getValue();
                        if (k != null && v instanceof Boolean) {
                            String low = k.toLowerCase(Locale.ROOT);
                            if (low.contains("vibrat") && (low.contains("key") || low.contains("press")
                                    || low.contains("tap") || low.equals("enable_vibrate_on_keypress"))) {
                                if (Boolean.TRUE.equals(v)) {
                                    wasOn = true;
                                }
                                ed.putBoolean(k, false);
                                if (mutedKeys.length() > 0) mutedKeys.append(", ");
                                mutedKeys.append(k).append("=").append(v);
                            }
                        }
                    }
                }
                ed.putBoolean("enable_vibrate_on_keypress", false);
                ed.putBoolean("vibrate_on_keypress", false);
                ed.apply();
                if (!ext.contains(PREF_SAVED_STOCK_VIBRATION) || wasOn) {
                    ext.edit().putBoolean(PREF_SAVED_STOCK_VIBRATION, wasOn).apply();
                }
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Haptics",
                        "syncStockGboardVibration mute wasOn=" + wasOn
                                + " keys=[" + mutedKeys + "]");
            } else {
                boolean restore = ext.getBoolean(PREF_SAVED_STOCK_VIBRATION, false);
                if (restore) {
                    stock.edit()
                            .putBoolean("enable_vibrate_on_keypress", true)
                            .putBoolean("vibrate_on_keypress", true)
                            .apply();
                }
                ext.edit().remove(PREF_SAVED_STOCK_VIBRATION).apply();
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Haptics",
                        "syncStockGboardVibration restore=" + restore
                                + " keys=[enable_vibrate_on_keypress, vibrate_on_keypress]");
            }
        } catch (Throwable ignored) {
        }
    }
}
