package net.gtvbox.videoplayer;

import app.tikkamasalla.stremio.introskip.SkipDefaults;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import java.util.Locale;

/**
 * Settings for the Vimu intro skip. The switches and mode selector live in Vimu
 * Settings as preference rows in res/xml/prefs.xml, so they are stored in the
 * default SharedPreferences file next to Vimu's own settings. The Cinemeta title
 * cache lives in a dedicated file. Everything here fails soft: any problem
 * leaves the skip enabled in Auto mode with an empty cache.
 */
public final class VimuIntroSkipPrefs {
    public static final String KEY_ENABLED = "introskip_enabled";
    public static final String KEY_ANIME = "introskip_anime";
    public static final String KEY_MODE = "introskip_mode";
    public static final String KEY_RECAPS = "introskip_recaps";
    public static final String KEY_CREDITS = "introskip_credits";
    public static final String KEY_PREVIEWS = "introskip_previews";
    /** VIMU-4: set once this install has passed {@link #migrateCredits}. */
    public static final String KEY_CREDITS_MIGRATED = "introskip_credits_default_migrated";
    public static final String KEY_AUDIO_PRIMARY = "introskip_audio_primary";
    public static final String KEY_AUDIO_ANIME = "introskip_audio_anime";
    public static final String MODE_AUTO = "auto";
    public static final String MODE_MANUAL = "manual";
    public static final String CREDITS_AUTO = "auto";
    public static final String CREDITS_BUTTON = "button";
    public static final String CREDITS_OFF = "off";
    public static final String DEFAULT_AUDIO_PRIMARY = "en";
    public static final String DEFAULT_AUDIO_ANIME = "ja";

    private static final String CACHE_FILE = "vimu_introskip_cache";
    private static final long CACHE_TTL_MS = 60L * 24L * 60L * 60L * 1000L; // 60 days

    private VimuIntroSkipPrefs() {
    }

    private static Context contextOf(PlayerFragment fragment) {
        try {
            if (fragment == null) return null;
            Activity activity = fragment.getActivity();
            return activity;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    /**
     * VIMU-4: a stored "button" was written by Vimu's settings screen as the old default, before Vimu skipped credits
     * by itself. Once per install it becomes "auto"; the marker keeps every later choice. True when it was changed.
     */
    static boolean migrateCredits(SharedPreferences p) {
        if (p.getBoolean(KEY_CREDITS_MIGRATED, false)) return false;
        boolean old = CREDITS_BUTTON.equals(p.getString(KEY_CREDITS, null));
        SharedPreferences.Editor edit = p.edit().putBoolean(KEY_CREDITS_MIGRATED, true);
        if (old) edit.putString(KEY_CREDITS, CREDITS_AUTO);
        return edit.commit() && old;
    }

    static void migrate(Context context) {
        try {
            if (context != null && migrateCredits(prefs(context))) {
                Log.i("VimuIntroSkip", "Settings: credits migrated button -> auto (one time)");
            }
        } catch (Throwable ignored) {
            // The stored value stays; the next start tries again.
        }
    }

    /** VIMU-4: every intro-skip setting as stored, on one line, for the adb switch. */
    static String describe(SharedPreferences p) {
        return "enabled=" + p.getBoolean(KEY_ENABLED, true)
                + " anime=" + p.getBoolean(KEY_ANIME, true)
                + " mode=" + modeFrom(p.getString(KEY_MODE, MODE_AUTO))
                + " recaps=" + p.getBoolean(KEY_RECAPS, true)
                + " credits=" + creditsFrom(p.getString(KEY_CREDITS, null))
                + " previews=" + p.getBoolean(KEY_PREVIEWS, false)
                + " audio=" + langFrom(p.getString(KEY_AUDIO_PRIMARY, null), DEFAULT_AUDIO_PRIMARY)
                + " anime-audio=" + langFrom(p.getString(KEY_AUDIO_ANIME, null), DEFAULT_AUDIO_ANIME)
                + " migrated=" + p.getBoolean(KEY_CREDITS_MIGRATED, false);
    }

    /** True unless the user turned the master "Skip intros" switch off in Vimu Settings. */
    public static boolean isEnabled(PlayerFragment fragment) {
        return isEnabled(contextOf(fragment));
    }

    public static boolean isEnabled(Context context) {
        try {
            if (context == null) return true;
            return prefs(context).getBoolean(KEY_ENABLED, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** True unless the user turned "Skip anime openings (AniSkip)" off in Vimu Settings. */
    public static boolean isAnimeEnabled(PlayerFragment fragment) {
        return isAnimeEnabled(contextOf(fragment));
    }

    public static boolean isAnimeEnabled(Context context) {
        try {
            if (context == null) return true;
            return prefs(context).getBoolean(KEY_ANIME, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** True unless the user turned "Skip recaps" off in Vimu Settings. */
    public static boolean isRecapsEnabled(PlayerFragment fragment) {
        return isRecapsEnabled(contextOf(fragment));
    }

    public static boolean isRecapsEnabled(Context context) {
        try {
            if (context == null) return true;
            return prefs(context).getBoolean(KEY_RECAPS, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Current skip mode: "auto" (default) or "manual". */
    public static String mode(PlayerFragment fragment) {
        return mode(contextOf(fragment));
    }

    public static String mode(Context context) {
        try {
            if (context == null) return MODE_AUTO;
            return modeFrom(prefs(context).getString(KEY_MODE, MODE_AUTO));
        } catch (Throwable ignored) {
            return MODE_AUTO;
        }
    }

    private static String modeFrom(String raw) {
        return raw != null && MODE_MANUAL.equalsIgnoreCase(raw.trim()) ? MODE_MANUAL : MODE_AUTO;
    }

    public static boolean isManualMode(PlayerFragment fragment) {
        return MODE_MANUAL.equals(mode(fragment));
    }

    public static boolean isManualMode(Context context) {
        return MODE_MANUAL.equals(mode(context));
    }

    /** Credits behavior: "auto", "button", or "off"; never set = Stremio's own default (SkipDefaults, VIMU-2). */
    public static String creditsMode(PlayerFragment fragment) {
        return creditsMode(contextOf(fragment));
    }

    public static String creditsMode(Context context) {
        try {
            return creditsFrom(context == null ? null : prefs(context).getString(KEY_CREDITS, null));
        } catch (Throwable ignored) {
            return SkipDefaults.CREDITS;
        }
    }

    static String creditsFrom(String stored) {
        return SkipDefaults.creditsMode(stored == null ? null : stored.trim().toLowerCase(java.util.Locale.US));
    }

    /** False unless the user turned "Skip previews" on in Vimu Settings. */
    public static boolean isPreviewsEnabled(PlayerFragment fragment) {
        return isPreviewsEnabled(contextOf(fragment));
    }

    public static boolean isPreviewsEnabled(Context context) {
        try {
            if (context == null) return false;
            return prefs(context).getBoolean(KEY_PREVIEWS, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Primary audio language as a lowercase ISO-639-1 code (default "en"). */
    public static String primaryAudioLang(PlayerFragment fragment) {
        return primaryAudioLang(contextOf(fragment));
    }

    public static String primaryAudioLang(Context context) {
        return readIsoLang(context, KEY_AUDIO_PRIMARY, DEFAULT_AUDIO_PRIMARY);
    }

    /** Anime audio language as a lowercase ISO-639-1 code (default "ja"). */
    public static String animeAudioLang(PlayerFragment fragment) {
        return animeAudioLang(contextOf(fragment));
    }

    public static String animeAudioLang(Context context) {
        return readIsoLang(context, KEY_AUDIO_ANIME, DEFAULT_AUDIO_ANIME);
    }

    private static String readIsoLang(Context context, String key, String fallback) {
        try {
            if (context == null) return fallback;
            return langFrom(prefs(context).getString(key, fallback), fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String langFrom(String raw, String fallback) {
        if (raw == null) return fallback;
        String code = raw.trim().toLowerCase(Locale.ROOT);
        if (code.length() == 2 && isAsciiLower(code.charAt(0)) && isAsciiLower(code.charAt(1))) {
            return code;
        }
        return fallback;
    }

    private static boolean isAsciiLower(char c) {
        return c >= 'a' && c <= 'z';
    }

    /** Stored Cinemeta hit for a "series:title" key, or "" (missing or older than 60 days). */
    public static String cachedImdb(Context context, String key) {
        try {
            if (context == null || key == null) return "";
            String raw = context.getSharedPreferences(CACHE_FILE, Context.MODE_PRIVATE)
                    .getString(key, "");
            int bar = raw == null ? -1 : raw.indexOf('|');
            if (bar <= 0) return "";
            long stored = Long.parseLong(raw.substring(bar + 1));
            if (System.currentTimeMillis() - stored > CACHE_TTL_MS) return "";
            return raw.substring(0, bar);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Hits only; a miss is never stored. */
    public static void cacheImdb(Context context, String key, String imdb) {
        try {
            if (context == null || key == null || imdb == null || imdb.length() == 0) return;
            context.getSharedPreferences(CACHE_FILE, Context.MODE_PRIVATE).edit()
                    .putString(key, imdb + "|" + System.currentTimeMillis()).apply();
        } catch (Throwable ignored) {
            // Cache is optional.
        }
    }
}
