package dev.filmcraft.extension.spotify.mornye;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;

/**
 * Persistent preferences for FilmCraft's Mornye downloader inside Spotify.
 * No extension registry or third-party provider is preconfigured by default.
 */
public final class MornyeConfig {
    private static final String PREFS = "filmcraft_mornye_prefs";

    public static final String[] QUALITY_OPTIONS = {
            "best", "hires", "lossless", "high", "normal"
    };
    public static final String[] FORMAT_OPTIONS = {
            "auto", "flac", "mp3", "m4a", "opus", "ogg", "wav"
    };
    public static final String[] FILENAME_PRESETS = {
            "{artist} - {title}",
            "{track} - {artist} - {title}",
            "{track} - {title}",
            "{title}"
    };

    private static final String KEY_QUALITY = "quality";
    private static final String KEY_FORMAT = "output_format";
    private static final String KEY_RELATIVE_DIR = "relative_music_dir";
    private static final String KEY_FILENAME_TEMPLATE = "filename_template";
    private static final String KEY_ALBUM_SUBFOLDERS = "album_subfolders";
    private static final String KEY_LOCAL_FILES_AUTO_ENABLED = "local_files_auto_enabled";
    private static final String KEY_EMBED_METADATA = "embed_metadata";
    private static final String KEY_EMBED_LYRICS = "embed_lyrics";
    private static final String KEY_USE_FALLBACK = "use_fallback";
    private static final String KEY_SKIP_DUPLICATES = "skip_duplicates";
    private static final String KEY_MAX_CONCURRENCY = "max_concurrency";
    private static final String KEY_ALLOW_PRIVATE_NETWORK = "allow_private_network";
    private static final String KEY_ALLOW_HTTP_FALLBACK = "allow_http_fallback";
    private static final String KEY_REGISTRIES = "registry_urls_json";
    private static final String KEY_PROVIDER_PRIORITY = "provider_priority_json";
    private static final String KEY_MASTER_KEY = "engine_master_key";
    private static final String KEY_PREFERRED_SERVICE = "preferred_service";

    private MornyeConfig() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String getQuality(Context ctx) {
        return prefs(ctx).getString(KEY_QUALITY, "best");
    }

    public static void setQuality(Context ctx, String quality) {
        prefs(ctx).edit().putString(KEY_QUALITY, quality).apply();
    }

    public static String getOutputFormat(Context ctx) {
        return prefs(ctx).getString(KEY_FORMAT, "auto");
    }

    public static void setOutputFormat(Context ctx, String format) {
        prefs(ctx).edit().putString(KEY_FORMAT, format).apply();
    }

    public static String getRelativeMusicDir(Context ctx) {
        String raw = prefs(ctx).getString(KEY_RELATIVE_DIR, "Music/SongCraft");
        if (raw == null || raw.trim().isEmpty()) return "Music/SongCraft";
        String cleaned = raw.trim().replace('\\', '/');
        while (cleaned.startsWith("/")) cleaned = cleaned.substring(1);
        while (cleaned.endsWith("/")) cleaned = cleaned.substring(0, cleaned.length() - 1);
        return cleaned.isEmpty() ? "Music/SongCraft" : cleaned;
    }

    public static void setRelativeMusicDir(Context ctx, String relativeDir) {
        prefs(ctx).edit().putString(KEY_RELATIVE_DIR, relativeDir).apply();
    }

    public static String getFilenameTemplate(Context ctx) {
        return prefs(ctx).getString(KEY_FILENAME_TEMPLATE, "{artist} - {title}");
    }

    public static void setFilenameTemplate(Context ctx, String template) {
        prefs(ctx).edit().putString(KEY_FILENAME_TEMPLATE,
                (template == null || template.trim().isEmpty()) ? "{artist} - {title}" : template.trim()).apply();
    }

    public static boolean isAlbumSubfolders(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ALBUM_SUBFOLDERS, true);
    }

    public static void setAlbumSubfolders(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_ALBUM_SUBFOLDERS, enabled).apply();
    }

    public static boolean isEmbedMetadata(Context ctx) {
        return prefs(ctx).getBoolean(KEY_EMBED_METADATA, true);
    }

    public static void setEmbedMetadata(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_EMBED_METADATA, enabled).apply();
    }

    public static boolean isEmbedLyrics(Context ctx) {
        return prefs(ctx).getBoolean(KEY_EMBED_LYRICS, false);
    }

    public static void setEmbedLyrics(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_EMBED_LYRICS, enabled).apply();
    }

    public static boolean isUseFallback(Context ctx) {
        return prefs(ctx).getBoolean(KEY_USE_FALLBACK, true);
    }

    public static void setUseFallback(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_USE_FALLBACK, enabled).apply();
    }

    public static boolean isSkipDuplicates(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SKIP_DUPLICATES, true);
    }

    public static void setSkipDuplicates(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_SKIP_DUPLICATES, enabled).apply();
    }

    public static int getMaxConcurrency(Context ctx) {
        int v = prefs(ctx).getInt(KEY_MAX_CONCURRENCY, 2);
        return Math.max(1, Math.min(3, v));
    }

    public static void setMaxConcurrency(Context ctx, int count) {
        prefs(ctx).edit().putInt(KEY_MAX_CONCURRENCY, Math.max(1, Math.min(3, count))).apply();
    }

    public static boolean isAllowPrivateNetwork(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ALLOW_PRIVATE_NETWORK, false);
    }

    public static void setAllowPrivateNetwork(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_ALLOW_PRIVATE_NETWORK, enabled).apply();
    }

    public static boolean isAllowHttpFallback(Context ctx) {
        return prefs(ctx).getBoolean(KEY_ALLOW_HTTP_FALLBACK, false);
    }

    public static void setAllowHttpFallback(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_ALLOW_HTTP_FALLBACK, enabled).apply();
    }

    public static String getPreferredService(Context ctx) {
        return prefs(ctx).getString(KEY_PREFERRED_SERVICE, "");
    }

    public static void setPreferredService(Context ctx, String service) {
        prefs(ctx).edit().putString(KEY_PREFERRED_SERVICE, service != null ? service.trim() : "").apply();
    }

    public static List<String> getRegistryUrls(Context ctx) {
        return readStringList(prefs(ctx).getString(KEY_REGISTRIES, "[]"));
    }

    public static void setRegistryUrls(Context ctx, List<String> urls) {
        prefs(ctx).edit().putString(KEY_REGISTRIES, writeStringList(urls)).apply();
    }

    public static List<String> getProviderPriority(Context ctx) {
        return readStringList(prefs(ctx).getString(KEY_PROVIDER_PRIORITY, "[]"));
    }

    public static void setProviderPriority(Context ctx, List<String> ids) {
        prefs(ctx).edit().putString(KEY_PROVIDER_PRIORITY, writeStringList(ids)).apply();
    }

    public static boolean isLocalFilesAutoEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_LOCAL_FILES_AUTO_ENABLED, false);
    }

    public static void setLocalFilesAutoEnabled(Context ctx, boolean done) {
        prefs(ctx).edit().putBoolean(KEY_LOCAL_FILES_AUTO_ENABLED, done).apply();
    }

    public static synchronized String getOrCreateMasterKey(Context ctx) {
        SharedPreferences p = prefs(ctx);
        String existing = p.getString(KEY_MASTER_KEY, null);
        if (existing != null && !existing.isEmpty()) return existing;
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String generated = Base64.encodeToString(bytes, Base64.NO_WRAP);
        p.edit().putString(KEY_MASTER_KEY, generated).apply();
        return generated;
    }

    public static List<String> readStringList(String json) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                String v = arr.optString(i, "").trim();
                if (!v.isEmpty()) out.add(v);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public static String writeStringList(List<String> values) {
        JSONArray arr = new JSONArray();
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) arr.put(v.trim());
        }
        return arr.toString();
    }
}
