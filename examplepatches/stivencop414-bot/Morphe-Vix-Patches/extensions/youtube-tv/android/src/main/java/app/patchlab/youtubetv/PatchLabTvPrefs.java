package app.patchlab.youtubetv;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lock-free cached preferences, compile-time feature gates, and crash-guard flags
 * for PatchLab YouTube for Android TV.
 */
public final class PatchLabTvPrefs {
    private static final String PREFS_NAME = "patchlab_youtube_tv_prefs";
    private static final String DEFAULT_HOST_VERSION = "8.08.300";

    public static final String KEY_BLOCK_ADS = "block_ads";
    public static final String KEY_SPONSORBLOCK = "sponsorblock";
    public static final String KEY_SB_SPONSOR = "sb_sponsor";
    public static final String KEY_SB_SELFPROMO = "sb_selfpromo";
    public static final String KEY_SB_INTRO = "sb_intro";
    public static final String KEY_SB_OUTRO = "sb_outro";
    public static final String KEY_SB_INTERACTION = "sb_interaction";
    public static final String KEY_SB_PREVIEW = "sb_preview";
    public static final String KEY_SB_MUSIC_OFFTOPIC = "sb_music_offtopic";
    public static final String KEY_RYD = "ryd_enabled";
    public static final String KEY_DEARROW = "dearrow_enabled";
    public static final String KEY_HIDE_SHORTS = "hide_shorts";
    public static final String KEY_HIDE_PROMOS = "hide_promos";
    public static final String KEY_DISABLE_AUTOPLAY = "disable_autoplay";
    public static final String KEY_BG_PLAYBACK = "bg_playback";
    public static final String KEY_SKIP_SPLASH = "skip_splash";
    public static final String KEY_PERF_OPT = "perf_opt";
    public static final String KEY_LOW_RAM_MODE = "low_ram_mode"; // auto, on, off
    public static final String KEY_DISABLE_TELEMETRY = "disable_telemetry";
    public static final String KEY_ALLOW_SCREENSHOTS = "allow_screenshots";
    public static final String KEY_PLAYBACK_SPEED = "playback_speed";
    public static final String KEY_SHOW_TOASTS = "show_toasts";
    public static final String KEY_CODEC_MODE = "codec_mode"; // auto, vp9, h264, no_hdr
    public static final String KEY_UI_LANGUAGE = "ui_language"; // auto, en, es

    // Native crash-guard breadcrumbs (prevent boot-loops if addInterface/evalJs crashes in libchrobalt.so)
    private static final String KEY_BRIDGE_ATTEMPT_VER = "guard_bridge_attempt_ver";
    private static final String KEY_BRIDGE_OK_VER = "guard_bridge_ok_ver";
    private static final String KEY_BRIDGE_AUTO_DISABLED_VER = "guard_bridge_disabled_ver";
    private static final String KEY_EVAL_ATTEMPT_VER = "guard_eval_attempt_ver";
    private static final String KEY_EVAL_OK_VER = "guard_eval_ok_ver";
    private static final String KEY_EVAL_AUTO_DISABLED_VER = "guard_eval_disabled_ver";

    // Feature activation gates overridden to `true` by each individual Morphe patch.
    public static boolean isAdsPatched() { return false; }
    public static boolean isSponsorBlockPatched() { return false; }
    public static boolean isRydPatched() { return false; }
    public static boolean isLayoutPatched() { return false; }
    public static boolean isBgPlaybackPatched() { return false; }
    public static boolean isSkipSplashPatched() { return false; }
    public static boolean isPerfPatched() { return false; }
    public static boolean isTelemetryPatched() { return false; }
    public static boolean isScreenshotsPatched() { return false; }
    public static boolean isCodecPatched() { return false; }

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static volatile String cachedHostVersion;
    private static final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();

    private PatchLabTvPrefs() {
    }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        if (appContext == null) {
            appContext = app;
        }
        if (prefs == null) {
            synchronized (PatchLabTvPrefs.class) {
                if (prefs == null) {
                    prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    cache.putAll(prefs.getAll());
                }
            }
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    private static SharedPreferences ensurePrefs() {
        SharedPreferences p = prefs;
        if (p == null && appContext != null) {
            init(appContext);
            p = prefs;
        }
        return p;
    }

    public static void resetDefaults() {
        cache.clear();
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().clear().commit();
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        Object cached = cache.get(key);
        if (cached instanceof Boolean) {
            return (Boolean) cached;
        }
        SharedPreferences p = ensurePrefs();
        if (p != null && p.contains(key)) {
            boolean val = p.getBoolean(key, defaultValue);
            cache.put(key, val);
            return val;
        }
        return defaultValue;
    }

    public static void setBoolean(String key, boolean value) {
        cache.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static float getFloat(String key, float defaultValue) {
        Object cached = cache.get(key);
        if (cached instanceof Float) {
            return (Float) cached;
        }
        if (cached instanceof Number) {
            return ((Number) cached).floatValue();
        }
        SharedPreferences p = ensurePrefs();
        if (p != null && p.contains(key)) {
            float val = p.getFloat(key, defaultValue);
            cache.put(key, val);
            return val;
        }
        return defaultValue;
    }

    public static void setFloat(String key, float value) {
        cache.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putFloat(key, value).apply();
        }
    }

    public static String getString(String key, String defaultValue) {
        Object cached = cache.get(key);
        if (cached instanceof String) {
            return (String) cached;
        }
        SharedPreferences p = ensurePrefs();
        if (p != null && p.contains(key)) {
            String val = p.getString(key, defaultValue);
            if (val != null) {
                cache.put(key, val);
                return val;
            }
        }
        return defaultValue;
    }

    public static void setString(String key, String value) {
        if (value == null) return;
        cache.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putString(key, value).apply();
        }
    }

    private static void setStringCommit(String key, String value) {
        if (value == null) {
            cache.remove(key);
        } else {
            cache.put(key, value);
        }
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            if (value == null) p.edit().remove(key).commit();
            else p.edit().putString(key, value).commit();
        }
    }

    // ---- Native crash-guard helpers ----

    /**
     * Checks whether a previous launch died inside native addInterface() for the current host version.
     * Returns false (skip bridge) if auto-disabled.
     */
    public static boolean shouldAttemptNativeBridge() {
        String ver = getHostVersion();
        String disabledVer = getString(KEY_BRIDGE_AUTO_DISABLED_VER, "");
        if (ver.equals(disabledVer)) {
            return false;
        }
        String okVer = getString(KEY_BRIDGE_OK_VER, "");
        if (ver.equals(okVer)) {
            return true;
        }
        String attemptVer = getString(KEY_BRIDGE_ATTEMPT_VER, "");
        if (ver.equals(attemptVer)) {
            // Previous launch never returned from addInterface() — trip safe-mode to stop boot loop!
            setStringCommit(KEY_BRIDGE_AUTO_DISABLED_VER, ver);
            setStringCommit(KEY_BRIDGE_ATTEMPT_VER, null);
            return false;
        }
        return true;
    }

    public static void markBridgeAttemptStarted() {
        String ver = getHostVersion();
        if (!ver.equals(getString(KEY_BRIDGE_OK_VER, ""))) {
            setStringCommit(KEY_BRIDGE_ATTEMPT_VER, ver);
        }
    }

    public static void markBridgeAttemptSucceeded() {
        String ver = getHostVersion();
        if (!ver.equals(getString(KEY_BRIDGE_OK_VER, ""))) {
            cache.put(KEY_BRIDGE_OK_VER, ver);
            cache.remove(KEY_BRIDGE_ATTEMPT_VER);
            SharedPreferences p = ensurePrefs();
            if (p != null) {
                p.edit().putString(KEY_BRIDGE_OK_VER, ver).remove(KEY_BRIDGE_ATTEMPT_VER).commit();
            }
        }
    }

    public static boolean isBridgeAutoDisabled() {
        return getHostVersion().equals(getString(KEY_BRIDGE_AUTO_DISABLED_VER, ""));
    }

    public static boolean shouldAttemptJsEval() {
        String ver = getHostVersion();
        if (ver.equals(getString(KEY_EVAL_AUTO_DISABLED_VER, ""))) {
            return false;
        }
        if (ver.equals(getString(KEY_EVAL_OK_VER, ""))) {
            return true;
        }
        if (ver.equals(getString(KEY_EVAL_ATTEMPT_VER, ""))) {
            setStringCommit(KEY_EVAL_AUTO_DISABLED_VER, ver);
            setStringCommit(KEY_EVAL_ATTEMPT_VER, null);
            return false;
        }
        return true;
    }

    public static void markEvalAttemptStarted() {
        String ver = getHostVersion();
        if (!ver.equals(getString(KEY_EVAL_OK_VER, ""))) {
            setStringCommit(KEY_EVAL_ATTEMPT_VER, ver);
        }
    }

    public static void markEvalAttemptSucceeded() {
        String ver = getHostVersion();
        if (!ver.equals(getString(KEY_EVAL_OK_VER, ""))) {
            cache.put(KEY_EVAL_OK_VER, ver);
            cache.remove(KEY_EVAL_ATTEMPT_VER);
            SharedPreferences p = ensurePrefs();
            if (p != null) {
                p.edit().putString(KEY_EVAL_OK_VER, ver).remove(KEY_EVAL_ATTEMPT_VER).commit();
            }
        }
    }

    public static boolean isEvalAutoDisabled() {
        return getHostVersion().equals(getString(KEY_EVAL_AUTO_DISABLED_VER, ""));
    }

    public static void resetBridgeSafetyGuards() {
        cache.remove(KEY_BRIDGE_ATTEMPT_VER);
        cache.remove(KEY_BRIDGE_OK_VER);
        cache.remove(KEY_BRIDGE_AUTO_DISABLED_VER);
        cache.remove(KEY_EVAL_ATTEMPT_VER);
        cache.remove(KEY_EVAL_OK_VER);
        cache.remove(KEY_EVAL_AUTO_DISABLED_VER);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit()
                .remove(KEY_BRIDGE_ATTEMPT_VER)
                .remove(KEY_BRIDGE_OK_VER)
                .remove(KEY_BRIDGE_AUTO_DISABLED_VER)
                .remove(KEY_EVAL_ATTEMPT_VER)
                .remove(KEY_EVAL_OK_VER)
                .remove(KEY_EVAL_AUTO_DISABLED_VER)
                .commit();
        }
    }

    // ---- Feature getters ----

    public static boolean isBlockAdsEnabled() {
        return isAdsPatched() && getBoolean(KEY_BLOCK_ADS, true);
    }

    public static boolean isSponsorBlockEnabled() {
        return isSponsorBlockPatched() && getBoolean(KEY_SPONSORBLOCK, true);
    }

    public static boolean isRydEnabled() {
        return isRydPatched() && getBoolean(KEY_RYD, true);
    }

    public static boolean isDeArrowEnabled() {
        return isSponsorBlockPatched() && getBoolean(KEY_DEARROW, false);
    }

    public static boolean isHideShortsEnabled() {
        return isLayoutPatched() && getBoolean(KEY_HIDE_SHORTS, false);
    }

    public static boolean isHidePromosEnabled() {
        return isLayoutPatched() && getBoolean(KEY_HIDE_PROMOS, true);
    }

    public static boolean isDisableAutoplayEnabled() {
        return getBoolean(KEY_DISABLE_AUTOPLAY, false);
    }

    public static boolean isBackgroundPlaybackEnabled() {
        return isBgPlaybackPatched() && getBoolean(KEY_BG_PLAYBACK, true);
    }

    public static boolean isSkipSplashEnabled() {
        return isSkipSplashPatched() && getBoolean(KEY_SKIP_SPLASH, true);
    }

    public static boolean isPerfOptimizeEnabled() {
        return isPerfPatched() && getBoolean(KEY_PERF_OPT, true);
    }

    public static String getLowRamMode() {
        String m = getString(KEY_LOW_RAM_MODE, "auto");
        if ("on".equals(m) || "off".equals(m)) return m;
        return "auto";
    }

    public static String cycleLowRamMode() {
        String cur = getLowRamMode();
        String next = "auto".equals(cur) ? "on" : ("on".equals(cur) ? "off" : "auto");
        setString(KEY_LOW_RAM_MODE, next);
        return next;
    }

    public static boolean isEffectiveLowRam(Context ctx) {
        String mode = getLowRamMode();
        if ("on".equals(mode)) return true;
        if ("off".equals(mode)) return false;
        Context c = ctx != null ? ctx : appContext;
        if (c == null) return false;
        try {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return false;
            if (am.isLowRamDevice()) return true;
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            return mi.totalMem > 0L && mi.totalMem <= 1_717_986_918L; // <= 1.6 GB RAM TV boxes
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String lowRamLabel(Context ctx) {
        String m = getLowRamMode();
        if ("on".equals(m)) return t("Forced ON", "Forzado SÍ");
        if ("off".equals(m)) return t("Forced OFF", "Forzado NO");
        return isEffectiveLowRam(ctx) ? t("Auto (Low-RAM)", "Auto (Bajo RAM)") : t("Auto (Standard)", "Auto (Estándar)");
    }

    public static boolean isDisableTelemetryEnabled() {
        return isTelemetryPatched() && getBoolean(KEY_DISABLE_TELEMETRY, true);
    }

    public static boolean isAllowScreenshotsEnabled() {
        return isScreenshotsPatched() && getBoolean(KEY_ALLOW_SCREENSHOTS, true);
    }

    public static boolean isShowToastsEnabled() {
        return getBoolean(KEY_SHOW_TOASTS, true);
    }

    public static String getCodecMode() {
        if (!isCodecPatched()) return "auto";
        String m = getString(KEY_CODEC_MODE, "auto");
        if ("vp9".equals(m) || "h264".equals(m) || "no_hdr".equals(m)) return m;
        return "auto";
    }

    public static float getPlaybackSpeed() {
        float s = getFloat(KEY_PLAYBACK_SPEED, 1.0f);
        if (s < 0.25f || s > 3.0f) return 1.0f;
        return s;
    }

    public static String getUiLanguage() {
        String lang = getString(KEY_UI_LANGUAGE, "auto");
        if ("en".equalsIgnoreCase(lang)) return "en";
        if ("es".equalsIgnoreCase(lang)) return "es";
        return "auto";
    }

    public static void setUiLanguage(String lang) {
        String norm = "auto";
        if ("en".equalsIgnoreCase(lang)) norm = "en";
        else if ("es".equalsIgnoreCase(lang)) norm = "es";
        setString(KEY_UI_LANGUAGE, norm);
    }

    public static String cycleUiLanguage() {
        String cur = getUiLanguage();
        String next = "auto".equals(cur) ? "en" : ("en".equals(cur) ? "es" : "auto");
        setUiLanguage(next);
        return next;
    }

    public static boolean isSpanishUi() {
        String lang = getUiLanguage();
        if ("es".equals(lang)) return true;
        if ("en".equals(lang)) return false;
        try {
            Locale loc = Locale.getDefault();
            return loc != null && "es".equalsIgnoreCase(loc.getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String t(String en, String es) {
        return isSpanishUi() ? es : en;
    }

    public static String uiLanguageLabel() {
        String lang = getUiLanguage();
        if ("en".equals(lang)) return "English";
        if ("es".equals(lang)) return "Español";
        return isSpanishUi() ? "Auto (Español)" : "Auto (English)";
    }

    public static String getHostVersion() {
        String cached = cachedHostVersion;
        if (cached != null) return cached;
        try {
            Context c = appContext;
            if (c == null) return DEFAULT_HOST_VERSION;
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            String ver = (pi != null && pi.versionName != null && !pi.versionName.isEmpty())
                ? pi.versionName
                : DEFAULT_HOST_VERSION;
            cachedHostVersion = ver;
            return ver;
        } catch (Throwable t) {
            return DEFAULT_HOST_VERSION;
        }
    }

    public static String toConfigJson() {
        StringBuilder sb = new StringBuilder(512);
        sb.append("{");
        sb.append("\"blockAds\":").append(isBlockAdsEnabled()).append(",");
        sb.append("\"sponsorBlock\":").append(isSponsorBlockEnabled()).append(",");
        sb.append("\"sbSponsor\":").append(getBoolean(KEY_SB_SPONSOR, true)).append(",");
        sb.append("\"sbSelfPromo\":").append(getBoolean(KEY_SB_SELFPROMO, true)).append(",");
        sb.append("\"sbIntro\":").append(getBoolean(KEY_SB_INTRO, true)).append(",");
        sb.append("\"sbOutro\":").append(getBoolean(KEY_SB_OUTRO, true)).append(",");
        sb.append("\"sbInteraction\":").append(getBoolean(KEY_SB_INTERACTION, false)).append(",");
        sb.append("\"sbPreview\":").append(getBoolean(KEY_SB_PREVIEW, false)).append(",");
        sb.append("\"sbMusicOfftopic\":").append(getBoolean(KEY_SB_MUSIC_OFFTOPIC, false)).append(",");
        sb.append("\"ryd\":").append(isRydEnabled()).append(",");
        sb.append("\"deArrow\":").append(isDeArrowEnabled()).append(",");
        sb.append("\"hideShorts\":").append(isHideShortsEnabled()).append(",");
        sb.append("\"hidePromos\":").append(isHidePromosEnabled()).append(",");
        sb.append("\"disableAutoplay\":").append(isDisableAutoplayEnabled()).append(",");
        sb.append("\"codecMode\":\"").append(getCodecMode()).append("\",");
        sb.append("\"playbackSpeed\":").append(getPlaybackSpeed()).append(",");
        sb.append("\"showToasts\":").append(isShowToastsEnabled()).append(",");
        sb.append("\"lowRam\":").append(isEffectiveLowRam(null)).append(",");
        sb.append("\"isSpanish\":").append(isSpanishUi()).append(",");
        sb.append("\"bridgeDisabled\":").append(isBridgeAutoDisabled()).append(",");
        sb.append("\"experimental\":true,");
        sb.append("\"hostVersion\":\"").append(getHostVersion()).append("\"");
        sb.append("}");
        return sb.toString();
    }
}
