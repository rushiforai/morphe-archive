package app.patchlab.settings;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Centralized PatchLab YouTube preferences with lock-free hot-path caching, safe schema migration,
 * backup export/import (strictly excluding credentials/API keys), and installed-patch registry.
 *
 * Hot-path getters (called hundreds of times per frame from Litho, RYD, AdBlock, PromoBlocker,
 * SmartFeed, and PerformanceEngine) read from ConcurrentHashMap caches without acquiring
 * SharedPreferencesImpl monitor locks.
 *
 * Preserves 100% of legacy static method signatures used by existing PatchLab YouTube patches.
 */
public final class PatchLabPrefs {
    public static final String PREFS_NAME = "patchlab_prefs";
    public static final String BUNDLE_VERSION = "0.37.0";
    public static final String REPO_URL = "https://github.com/stivencop-lab/PatchLab";
    public static final int SCHEMA_VERSION = 3;

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static volatile String[] customFilters;
    private static volatile HashMap<String, String> englishText;
    private static final Set<String> INSTALLED_PATCHES =
            Collections.synchronizedSet(new LinkedHashSet<String>());

    // Lock-free in-memory caches eliminating SharedPreferences synchronized contention on UI/Litho threads.
    private static final ConcurrentHashMap<String, Boolean> BOOL_CACHE =
            new ConcurrentHashMap<String, Boolean>(64);
    private static final ConcurrentHashMap<String, Integer> INT_CACHE =
            new ConcurrentHashMap<String, Integer>(32);
    private static final ConcurrentHashMap<String, String> STRING_CACHE =
            new ConcurrentHashMap<String, String>(32);

    static {
        // Core patches present when PatchLab Settings is installed.
        INSTALLED_PATCHES.add("patchlab_settings");
    }

    private PatchLabPrefs() {}

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context ac = ctx.getApplicationContext();
        if (ac == null) ac = ctx;
        appContext = ac;
        if (prefs == null) {
            prefs = ac.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            migrateIfNeeded(prefs);
            invalidateMemoryCaches();
        }
    }

    private static void invalidateMemoryCaches() {
        BOOL_CACHE.clear();
        INT_CACHE.clear();
        STRING_CACHE.clear();
        customFilters = null;
    }

    public static Context getAppContext() {
        ensurePrefs();
        return appContext;
    }

    private static SharedPreferences ensurePrefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method cur = at.getMethod("currentApplication");
            Application app = (Application) cur.invoke(null);
            if (app != null) {
                init(app);
                return prefs;
            }
        } catch (Throwable ignored) {
        }
        return prefs;
    }

    private static void migrateIfNeeded(SharedPreferences p) {
        if (p == null) return;
        try {
            int ver = p.getInt("pl_schema_version", 1);
            if (ver < SCHEMA_VERSION) {
                SharedPreferences.Editor ed = p.edit();
                if (!p.contains("perf_profile")) ed.putString("perf_profile", "balanced");
                if (!p.contains("theme_mode")) ed.putString("theme_mode", "system");
                if (!p.contains("ryd_cache_ttl_min")) ed.putInt("ryd_cache_ttl_min", 10);
                if (!p.contains("player_seek_step_sec")) ed.putInt("player_seek_step_sec", 10);
                if (!p.contains("downloads_parallel_threads")) ed.putInt("downloads_parallel_threads", 4);
                if (!p.contains("downloads_floating_panel")) ed.putBoolean("downloads_floating_panel", true);
                ed.putInt("pl_schema_version", SCHEMA_VERSION);
                ed.apply();
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Installed-patch registry (allows menu to show only installed patch options) ----

    public static void registerPatch(String patchKey) {
        if (patchKey != null && !patchKey.isEmpty()) {
            INSTALLED_PATCHES.add(patchKey);
        }
    }

    public static boolean isPatchInstalled(String patchKey) {
        if (patchKey == null || patchKey.isEmpty()) return true;
        if (INSTALLED_PATCHES.contains(patchKey)) return true;
        String probeClass = null;
        if ("remove_ads".equals(patchKey)) probeClass = "app.patchlab.ads.AdsBlockHelper";
        else if ("sponsorblock".equals(patchKey)) probeClass = "app.patchlab.sponsorblock.SponsorBlockHelper";
        else if ("spoof_streams".equals(patchKey)) probeClass = "app.patchlab.video.SpoofVideoStreamsHelper";
        else if ("player_enhancements".equals(patchKey)) probeClass = "app.patchlab.player.PlayerEnhancementsHelper";
        else if ("bottom_bar".equals(patchKey)) probeClass = "app.patchlab.layout.BottomBarHelper";
        else if ("hide_shorts".equals(patchKey)) probeClass = "app.patchlab.shorts.ShortsBlockHelper";
        else if ("hide_playables".equals(patchKey)) probeClass = "app.patchlab.layout.PlayablesBlockHelper";
        else if ("ai_dubbing".equals(patchKey)) probeClass = "app.patchlab.youtube.dubbing.AiDubbingEngine";
        else if ("privacy".equals(patchKey)) probeClass = "app.patchlab.privacy.SharePrivacyHelper";
        if (probeClass != null) {
            try {
                Class.forName(probeClass);
                INSTALLED_PATCHES.add(patchKey);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }
        if ("premium_header_logo".equals(patchKey) || "hide_promos".equals(patchKey)
                || "hide_cinematic".equals(patchKey) || "hide_cast".equals(patchKey)
                || "hide_live_chat".equals(patchKey) || "custom_filter".equals(patchKey)) {
            return true;
        }
        SharedPreferences p = ensurePrefs();
        return p != null && p.getBoolean("installed_" + patchKey, false);
    }

    public static void markPatchInstalled(String patchKey) {
        if (patchKey == null || patchKey.isEmpty()) return;
        INSTALLED_PATCHES.add(patchKey);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putBoolean("installed_" + patchKey, true).apply();
        }
    }

    public static List<String> getInstalledPatches() {
        List<String> out = new ArrayList<String>(INSTALLED_PATCHES);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            for (String k : p.getAll().keySet()) {
                if (k.startsWith("installed_") && p.getBoolean(k, false)) {
                    String name = k.substring("installed_".length());
                    if (!out.contains(name)) out.add(name);
                }
            }
        }
        return out;
    }

    // ---- Core preference getters/setters (100% legacy-compatible signatures + lock-free cache) ----

    public static boolean isEnabled(String key, boolean defaultValue) {
        if (key == null) return defaultValue;
        Boolean cached = BOOL_CACHE.get(key);
        if (cached != null) return cached.booleanValue();
        SharedPreferences p = ensurePrefs();
        if (p == null) return defaultValue;
        boolean val = p.getBoolean(key, defaultValue);
        BOOL_CACHE.put(key, Boolean.valueOf(val));
        return val;
    }

    public static void setEnabled(String key, boolean value) {
        if (key == null) return;
        BOOL_CACHE.put(key, Boolean.valueOf(value));
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static String getString(String key, String defaultValue) {
        if (key == null) return defaultValue;
        String cached = STRING_CACHE.get(key);
        if (cached != null) return cached;
        SharedPreferences p = ensurePrefs();
        if (p == null) return defaultValue;
        String val = p.getString(key, defaultValue);
        if (val != null) {
            STRING_CACHE.put(key, val);
            return val;
        }
        return defaultValue;
    }

    public static void setString(String key, String value) {
        if (key == null) return;
        String safe = value == null ? "" : value;
        STRING_CACHE.put(key, safe);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putString(key, safe).apply();
        }
    }

    public static int getInt(String key, int defaultValue) {
        if (key == null) return defaultValue;
        Integer cached = INT_CACHE.get(key);
        if (cached != null) return cached.intValue();
        SharedPreferences p = ensurePrefs();
        if (p == null) return defaultValue;
        int val = p.getInt(key, defaultValue);
        INT_CACHE.put(key, Integer.valueOf(val));
        return val;
    }

    public static void setInt(String key, int value) {
        if (key == null) return;
        INT_CACHE.put(key, Integer.valueOf(value));
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putInt(key, value).apply();
        }
    }

    public static long getLong(String key, long defaultValue) {
        SharedPreferences p = ensurePrefs();
        return p != null ? p.getLong(key, defaultValue) : defaultValue;
    }

    public static void setLong(String key, long value) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putLong(key, value).apply();
        }
    }

    public static float getFloat(String key, float defaultValue) {
        SharedPreferences p = ensurePrefs();
        return p != null ? p.getFloat(key, defaultValue) : defaultValue;
    }

    public static void setFloat(String key, float value) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putFloat(key, value).apply();
        }
    }

    // ---- Legacy YouTube patch toggles (exact bytecode contract preserved!) ----

    public static boolean isBlockAds() { return isEnabled("block_ads", true); }
    public static boolean isBypassRedirect() { return isEnabled("bypass_redirect", true); }
    public static boolean isCleanShareLinks() { return isEnabled("clean_share_links", true); }
    public static boolean isDisableAutoplay() { return isEnabled("disable_autoplay", false); }
    public static boolean isHideCast() { return isEnabled("hide_cast", true); }
    public static boolean isHideCinematic() { return isEnabled("hide_cinematic", true); }
    public static boolean isHideCreateButton() { return isEnabled("hide_create_button", true); }
    public static boolean isHideEndscreen() { return isEnabled("hide_endscreen", true); }
    public static boolean isHideLiveChat() { return isEnabled("hide_live_chat", true); }
    public static boolean isHidePromos() { return isEnabled("hide_promos", true); }
    public static boolean isHidePlayables() { return isEnabled("hide_playables", true); }
    public static boolean isHideShorts() { return isEnabled("hide_shorts", true); }
    public static boolean isHideShortsTab() { return isEnabled("hide_shorts_tab", true); }
    public static boolean isHideWatermark() { return isEnabled("hide_watermark", true); }
    public static boolean isHideSuggestedActions() { return isEnabled("hide_suggested_actions", false); }
    public static boolean isHideInfoCards() { return isEnabled("hide_info_cards", false); }
    public static boolean isHideTimedReactions() { return isEnabled("hide_timed_reactions", false); }
    public static boolean isHidePlayerEdu() { return isEnabled("hide_player_edu", false); }
    public static boolean isHidePaidPromoOverlay() { return isEnabled("hide_paid_promo_overlay", false); }
    public static boolean isHideCommentTeaser() { return isEnabled("hide_comment_teaser", false); }
    public static boolean isLoopVideo() { return isEnabled("loop_video", false); }
    public static boolean isPremiumHeaderLogo() { return isEnabled("premium_header_logo", true); }
    public static boolean isSpoofStreams() { return isEnabled("spoof_streams", true); }

    public static boolean maybeForcePremiumLogo(boolean original) {
        return isPremiumHeaderLogo() || original;
    }

    public static int visBlockAds(int vis) { return isBlockAds() ? View.GONE : vis; }
    public static int visHideCast(int vis) { return isHideCast() ? View.GONE : vis; }
    public static int visHideCinematic(int vis) { return isHideCinematic() ? View.GONE : vis; }
    public static int visHideLiveChat(int vis) { return isHideLiveChat() ? View.GONE : vis; }
    public static int visHidePromos(int vis) { return isHidePromos() ? View.GONE : vis; }
    public static int visHideShorts(int vis) { return isHideShorts() ? View.GONE : vis; }

    public static int getSpoofClient() { return getInt("spoof_client", 0); }

    public static String spoofClientLabel(int idx) {
        switch (idx) {
            case 1: return "VisionOS";
            case 2: return "Android Creator";
            case 3: return "Android VR";
            case 4: return "iOS";
            default: return tr("Automático");
        }
    }

    // ---- Custom Litho Filters (legacy contract preserved) ----

    private static String[] parseFilters(String raw) {
        if (raw == null || raw.isEmpty()) return new String[0];
        String[] lines = raw.split("\\r?\\n");
        ArrayList<String> out = new ArrayList<String>(lines.length);
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
        return out.toArray(new String[0]);
    }

    private static String[] getCustomFilters() {
        String[] cached = customFilters;
        if (cached != null) return cached;
        String[] parsed = parseFilters(getString("custom_filters", ""));
        customFilters = parsed;
        return parsed;
    }

    public static void setCustomFilters(String raw) {
        setString("custom_filters", raw == null ? "" : raw);
        customFilters = parseFilters(raw);
    }

    public static boolean hasCustomFilters() {
        return getCustomFilters().length > 0;
    }

    public static boolean matchesCustomFilter(String identifier, StringBuilder path, String rootTemplate) {
        String[] filters = getCustomFilters();
        if (filters.length == 0) return false;
        for (String needle : filters) {
            if (identifier != null && identifier.contains(needle)) return true;
            if (path != null && path.indexOf(needle) >= 0) return true;
            if (rootTemplate != null && rootTemplate.contains(needle)) return true;
        }
        return false;
    }

    // ---- Feature Accessors (Performance, Player, Audio, RYD, Downloads, Smart Feed, Theme) ----

    // Performance Engine
    public static String getPerfProfile() { return getString("perf_profile", "balanced"); }
    public static boolean isPerfMemoryEnabled() { return isEnabled("perf_memory_opt", true); }
    public static boolean isPerfCpuBatteryEnabled() { return isEnabled("perf_cpu_battery_opt", true); }
    public static boolean isPerfNetworkEnabled() { return isEnabled("perf_network_opt", true); }
    public static boolean isPerfQuicEnabled() { return isEnabled("perf_quic_enabled", true); }
    public static boolean isSmartBufferEnabled() { return isEnabled("perf_smart_buffer", true); }
    public static boolean isPerfHttpCacheEnabled() { return isPerfNetworkEnabled() && isEnabled("perf_http_cache", true); }

    // Return YouTube Dislike
    public static boolean isRydEnabled() { return isEnabled("ryd_enabled", true); }
    public static boolean isRydShowLikes() { return isEnabled("ryd_show_likes", true); }
    public static boolean isRydShowDislikes() { return isEnabled("ryd_show_dislikes", true); }
    public static boolean isRydFullNumbers() { return isEnabled("ryd_full_numbers", true); }
    public static boolean isRydShowPercent() { return isEnabled("ryd_show_percent", false); }
    public static boolean isRydShowRatioBar() { return isEnabled("ryd_show_ratio_bar", false); }
    public static int getRydCacheTtlMin() { return Math.max(1, Math.min(1440, getInt("ryd_cache_ttl_min", 10))); }

    // Advanced Player
    public static boolean isPlayerMasterEnabled() { return isEnabled("player_adv_master", true); }
    public static boolean isPlayerRememberQualityWifi() { return isPlayerMasterEnabled() && isEnabled("player_remember_quality_wifi", true); }
    public static boolean isPlayerRememberQualityMobile() { return isPlayerMasterEnabled() && isEnabled("player_remember_quality_mobile", true); }
    public static boolean isPlayerGesturesEnabled() { return isPlayerMasterEnabled() && isEnabled("player_gestures", false); }
    public static boolean isPlayerRememberPosition() { return isPlayerMasterEnabled() && isEnabled("player_remember_position", true); }
    public static boolean isPlayerSkipSilence() { return isPlayerMasterEnabled() && isEnabled("player_skip_silence", false); }
    public static boolean isPlayerStatsOverlay() { return isPlayerMasterEnabled() && isEnabled("player_tech_stats", false); }
    public static int getPlayerSeekStepSec() { return Math.max(2, Math.min(120, getInt("player_seek_step_sec", 10))); }

    // Advanced Audio Engine
    public static boolean isAudioEngineEnabled() { return isEnabled("audio_engine_enabled", false); }
    public static String getAudioProfile() { return getString("audio_profile", "flat"); }
    public static boolean isAudioNormalizeEnabled() { return isAudioEngineEnabled() && isEnabled("audio_normalize", false); }
    public static int getAudioBassBoost() { return Math.max(0, Math.min(1000, getInt("audio_bass_boost", 0))); }
    public static float getAudioStereoBalance() { return Math.max(-1f, Math.min(1f, getFloat("audio_stereo_balance", 0f))); }

    // Downloads & Download Manager
    public static boolean isDownloadsEnabled() { return isEnabled("downloads_enabled", true); }
    public static boolean isDownloadsWifiOnly() { return isEnabled("downloads_wifi_only", false); }
    public static int getDownloadsDefaultQuality() { return getInt("downloads_default_quality", 0); }
    public static void setDownloadsDefaultQuality(int height) { setInt("downloads_default_quality", Math.max(0, height)); }
    public static int getDownloadsParallelThreads() {
        return Math.max(1, Math.min(6, getInt("downloads_parallel_threads", 4)));
    }
    public static void setDownloadsParallelThreads(int threads) {
        setInt("downloads_parallel_threads", Math.max(1, Math.min(6, threads)));
    }
    public static boolean isDownloadsFloatingPanel() { return isEnabled("downloads_floating_panel", true); }
    public static boolean isDownloadsPanelPinned() { return isEnabled("downloads_panel_pinned", false); }
    public static String downloadsQualityLabel(int height) {
        return height <= 0 ? tr("Mejor disponible") : height + "p";
    }
    public static String downloadsSpeedModeLabel(int threads) {
        if (threads >= 6) return "6x " + tr("Ultra rápido");
        if (threads >= 4) return "4x " + tr("Turbo (recomendado)");
        if (threads >= 2) return "2x " + tr("Estándar");
        return "1x " + tr("Ahorro");
    }

    // Smart Feed
    public static boolean isSmartFeedEnabled() { return isEnabled("smart_feed_enabled", false); }
    public static boolean isSmartFeedHideWatched() { return isSmartFeedEnabled() && isEnabled("smart_feed_hide_watched", false); }
    public static boolean isSmartFeedHideRepeats() { return isSmartFeedEnabled() && isEnabled("smart_feed_hide_repeats", false); }

    // Theme & Personalization
    public static String getThemeMode() { return getString("theme_mode", "dark"); }
    public static boolean isAmoledTheme() { return "amoled".equals(getThemeMode()) || isEnabled("theme_amoled", false); }
    public static int getAccentColor() { return getInt("theme_accent_color", 0xFFA8C7FA); }

    // UI Language ("auto" | "es" | "en")
    public static String getUiLanguage() {
        String lang = getString("ui_language", "auto");
        if ("es".equalsIgnoreCase(lang)) return "es";
        if ("en".equalsIgnoreCase(lang)) return "en";
        return "auto";
    }

    public static void setUiLanguage(String lang) {
        String norm = "auto";
        if ("es".equalsIgnoreCase(lang)) norm = "es";
        else if ("en".equalsIgnoreCase(lang)) norm = "en";
        setString("ui_language", norm);
    }

    public static boolean isSpanishUi() {
        String lang = getUiLanguage();
        if ("es".equals(lang)) return true;
        if ("en".equals(lang)) return false;
        Locale loc = Locale.getDefault();
        return loc != null && "es".equalsIgnoreCase(loc.getLanguage());
    }

    public static String uiLanguageLabel(String lang) {
        if ("es".equalsIgnoreCase(lang)) return "Español";
        if ("en".equalsIgnoreCase(lang)) return "English";
        return tr("Automático (sistema)", "Automatic (system)");
    }

    // ---- Backup Export / Import (strictly excludes credentials & API keys by default!) ----

    public static String exportSettingsJson() {
        SharedPreferences p = ensurePrefs();
        JSONObject root = new JSONObject();
        try {
            root.put("format", "patchlab-youtube-backup-v2");
            root.put("bundleVersion", BUNDLE_VERSION);
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("exportedAtMs", System.currentTimeMillis());
            root.put("credentialsExcluded", true);
            JSONObject entries = new JSONObject();
            if (p != null) {
                for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                    String k = e.getKey();
                    if (isSensitiveKey(k)) continue;
                    Object v = e.getValue();
                    if (v instanceof Boolean || v instanceof Integer || v instanceof Long
                            || v instanceof Float || v instanceof String) {
                        entries.put(k, v);
                    }
                }
            }
            root.put("preferences", entries);
        } catch (Throwable ignored) {
        }
        return root.toString();
    }

    public static int importSettingsJson(String rawJson) {
        SharedPreferences p = ensurePrefs();
        if (p == null || rawJson == null || rawJson.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(rawJson.trim());
            JSONObject entries = root.optJSONObject("preferences");
            if (entries == null) entries = root;
            SharedPreferences.Editor ed = p.edit();
            int count = 0;
            Iterator<String> it = entries.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (isSensitiveKey(k)) continue;
                Object v = entries.opt(k);
                if (v instanceof Boolean) {
                    ed.putBoolean(k, (Boolean) v);
                    count++;
                } else if (v instanceof Integer) {
                    ed.putInt(k, (Integer) v);
                    count++;
                } else if (v instanceof Long) {
                    ed.putLong(k, (Long) v);
                    count++;
                } else if (v instanceof Double) {
                    ed.putFloat(k, ((Double) v).floatValue());
                    count++;
                } else if (v instanceof String) {
                    ed.putString(k, (String) v);
                    count++;
                }
            }
            ed.apply();
            invalidateMemoryCaches();
            return count;
        } catch (Throwable t) {
            return -1;
        }
    }

    public static void resetAllToDefaults() {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().clear().apply();
            invalidateMemoryCaches();
            migrateIfNeeded(p);
        }
    }

    private static boolean isSensitiveKey(String key) {
        if (key == null) return true;
        String low = key.toLowerCase(Locale.ROOT);
        return low.contains("api_key") || low.contains("apikey") || low.contains("secret")
                || low.contains("token") || low.contains("password") || low.contains("credential")
                || low.contains("cookie") || low.contains("auth");
    }

    public static String getHostAppVersion(Context ctx) {
        try {
            Context c = ctx != null ? ctx : getAppContext();
            if (c == null) return "21.51.370";
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return pi.versionName + " (" + pi.getLongVersionCode() + ")";
        } catch (Throwable t) {
            return "21.51.370";
        }
    }

    public static String getHostAppShortVersion(Context ctx) {
        try {
            Context c = ctx != null ? ctx : getAppContext();
            if (c == null) return "21.51.370";
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return pi.versionName != null ? pi.versionName : "21.51.370";
        } catch (Throwable t) {
            return "21.51.370";
        }
    }

    // ---- Bilingual ES/EN helper (legacy signature preserved) ----

    public static String tr(String spanish, String english) {
        if (isSpanishUi()) {
            return spanish != null ? spanish : "";
        }
        if (english != null) return english;
        return spanish != null ? spanish : "";
    }

    public static String tr(String spanish) {
        if (spanish == null) return "";
        if (isSpanishUi()) {
            return spanish;
        }
        HashMap<String, String> map = englishText;
        if (map == null) {
            map = buildEnglishText();
            englishText = map;
        }
        String translated = map.get(spanish);
        return translated != null ? translated : spanish;
    }

    private static HashMap<String, String> buildEnglishText() {
        HashMap<String, String> m = new HashMap<String, String>();
        m.put("Automático", "Automatic");
        m.put("CERRAR", "CLOSE");
        m.put("Cancelar", "Cancel");
        m.put("Guardar", "Save");
        m.put("Restablecer", "Reset");
        m.put("Buscar en los ajustes", "Search settings");
        m.put("No se encontraron ajustes.", "No matching settings.");
        m.put("Apariencia y navegación", "Appearance & navigation");
        m.put("Reproductor", "Player");
        m.put("Calidad de video", "Video quality");
        m.put("Transmisión y video", "Streaming & video");
        m.put("Audio y ecualizador", "Audio & equalizer");
        m.put("Rendimiento", "Performance");
        m.put("Red y conectividad", "Network & connectivity");
        m.put("Personalización del feed", "Feed customization");
        m.put("Shorts", "Shorts");
        m.put("Valoraciones y Return YouTube Dislike", "Ratings & Return YouTube Dislike");
        m.put("SponsorBlock", "SponsorBlock");
        m.put("Privacidad", "Privacy");
        m.put("Copias de seguridad", "Backups & profiles");
        m.put("Descargas", "Downloads");
        m.put("Descargas en la app", "In-app downloads");
        m.put("El botón Descargar abre un menú de calidades (video, música y más)", "The Download button opens a quality sheet (video, music and more)");
        m.put("Solo Wi-Fi", "Wi-Fi only");
        m.put("Pide confirmación para descargar con datos móviles", "Ask for confirmation before downloading with mobile data");
        m.put("Calidad predeterminada", "Default quality");
        m.put("Descargar video actual", "Download current video");
        m.put("Descarga el video que estés viendo con el menú de calidades", "Download the video you are watching with the quality sheet");
        m.put("Descargar con PatchLab", "Download with PatchLab");
        m.put("Obteniendo calidades…", "Loading qualities…");
        m.put("Video con audio", "Video & audio");
        m.put("Solo audio (música)", "Audio only (music)");
        m.put("Solo video", "Video only");
        m.put("Combinando video y audio…", "Muxing video & audio…");
        m.put("La descarga falló", "Download failed");
        m.put("Mejor disponible", "Best available");
        m.put("Descargar", "Download");
        m.put("Descargando", "Downloading");
        m.put("Descargando…", "Downloading…");
        m.put("Descarga completa", "Download complete");
        m.put("Descargas de PatchLab", "PatchLab downloads");
        m.put("La descarga falló. Revisa tu conexión.", "Download failed. Check your connection.");
        m.put("No se pudo obtener el video. Revisa tu conexión.", "Could not load the video. Check your connection.");
        m.put("Abre un video para descargar", "Open a video to download");
        m.put("No hay ningún video en reproducción", "No video is playing");
        m.put("Este video no tiene formatos descargables", "This video has no downloadable formats");
        m.put("¿Descargar con datos móviles?", "Download with mobile data?");
        m.put("Las descargas están configuradas para solo Wi-Fi.", "Downloads are set to Wi-Fi only.");
        m.put("video y audio", "video & audio");
        m.put("Audio", "Audio");
        m.put("Auto", "Auto");
        m.put("Administrador de descargas", "Download manager");
        m.put("Panel de descargas", "Downloads panel");
        m.put("Panel flotante durante descargas", "Floating panel during downloads");
        m.put("Muestra una píldora flotante con velocidad y progreso para abrir el panel al instante", "Shows a live floating pill with speed & progress to open the panel anytime");
        m.put("Fijar acceso flotante de descargas", "Pin floating downloads button");
        m.put("Mantiene el botón flotante de descargas visible incluso sin descargas activas", "Keeps the floating downloads pill visible even when idle");
        m.put("Velocidad de descarga (conexiones)", "Download speed (connections)");
        m.put("Ultra rápido", "Ultra fast");
        m.put("Turbo (recomendado)", "Turbo (recommended)");
        m.put("Estándar", "Standard");
        m.put("Ahorro", "Saver");
        m.put("Todas", "All");
        m.put("Activas", "Active");
        m.put("Completadas", "Completed");
        m.put("activa", "active");
        m.put("activas", "active");
        m.put("en pausa", "paused");
        m.put("completada", "completed");
        m.put("completadas", "completed");
        m.put("Pausar", "Pause");
        m.put("Reanudar", "Resume");
        m.put("Abrir", "Open");
        m.put("Compartir", "Share");
        m.put("Reintentar", "Retry");
        m.put("Eliminar", "Delete");
        m.put("Limpiar", "Clear");
        m.put("En cola…", "Queued…");
        m.put("Pausado", "Paused");
        m.put("Completado", "Completed");
        m.put("Cancelado", "Cancelled");
        m.put("Error", "Failed");
        m.put("+ Video actual", "+ Current video");
        m.put("No hay descargas todavía.", "No downloads yet.");
        m.put("Toca Descargar en cualquier video para empezar.", "Tap Download on any video to get started.");
        m.put("Optimizar memoria ahora", "Optimize memory now");
        m.put("Libera cachés de imágenes, RYD, Smart Feed y archivos temporales", "Clears image caches, RYD, Smart Feed and temporary files");
        m.put("Caché HTTP en disco (Cronet)", "Cronet disk HTTP cache");
        m.put("Acelera carga de miniaturas y feeds reduciendo tráfico repetido", "Speeds up thumbnail and feed loading with less repeated traffic");
        m.put("Omitir secciones no musicales", "Skip non-music sections");
        m.put("Salta intros, pausas y partes no musicales en videos de música", "Skips non-music intros and breaks in music videos");
        m.put("SponsorBlock: segmento omitido", "SponsorBlock: segment skipped");
        m.put("SponsorBlock: patrocinador omitido", "SponsorBlock: sponsor skipped");
        m.put("SponsorBlock: autopromoción omitida", "SponsorBlock: self-promotion skipped");
        m.put("SponsorBlock: recordatorio omitido", "SponsorBlock: interaction reminder skipped");
        m.put("SponsorBlock: intro omitida", "SponsorBlock: intro skipped");
        m.put("SponsorBlock: outro omitida", "SponsorBlock: outro skipped");
        m.put("SponsorBlock: avance omitido", "SponsorBlock: preview skipped");
        m.put("SponsorBlock: sección no musical omitida", "SponsorBlock: non-music section skipped");
        m.put("SponsorBlock: relleno omitido", "SponsorBlock: filler skipped");
        m.put("Reanudando en ", "Resuming at ");
        m.put("Pantalla bloqueada · Toca para desbloquear", "Screen locked · Tap to unlock");
        m.put("Los cambios visuales pueden requerir reiniciar", "Visual changes may require a restart");
        m.put("Configuración avanzada", "Advanced settings");
        m.put("Diagnóstico e información", "Diagnostics & about");
        m.put("Ahorro de batería", "Battery saver");
        m.put("Equilibrado", "Balanced");
        m.put("Máximo rendimiento", "Maximum performance");
        m.put("Personalizado", "Custom");
        m.put("Sin conexión", "Offline");
        m.put("Datos móviles", "Mobile data");
        m.put("Red activa", "Active network");
        return m;
    }
}
