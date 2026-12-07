package app.zaxor.extension.chess.x0r;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.chess.Features;

/**
 * Strict positive-allowlist + redaction JSON configuration exporter & importer for Chess X0R.
 * Guarantees sensitive secrets (Discord OAuth tokens, Lichess cookies, sf-bridge auth tokens,
 * PIN hashes/salts, bridge host/port) and unknown keys are NEVER exported or overwritten from untrusted JSON.
 */
public final class BackupManager {
    private static final int MAX_BACKUP_CHARS = 131_072;
    private static final int MAX_BACKUP_KEYS = 256;

    private static final String[] SECRET_KEYWORDS = {
        "token", "secret", "cookie", "password", "pin_hash", "pin_salt", "oauth", "session_id", "session_token", "session_cookie", "auth", "key", "verifier"
    };

    private static final String[] PROTECTED_PREFIXES = {
        "bridge_host", "bridge_port", "bridge_saved", "bridge_auto_scan",
        "biometric_lock", "x0r_lock_", "x0r_recents_shield", "x0r_master_pause",
        "discord_", "lichess_cookie", "lichess_token", "lichess_oauth"
    };

    private static final Set<String> ALLOWED_EXACT_KEYS = new HashSet<>(Arrays.asList(
        Features.GAME_REVIEW, Features.STOCKFISH, Features.GREAT_MOVES, Features.COMPUTER_REVIEW,
        Features.NETWORK_SCAN, Features.CLOUD_EVAL, Features.LICHESS_PUZZLES, Features.PGN_EXPORT,
        Features.ARROWS, Features.ARROWS_REVIEWS, Features.COORDINATES, Features.BLINDFOLD,
        Features.SPEAK_MOVES, Features.ARCADE, Features.SHORT_TIME_CONTROLS, Features.ZEN_MODE,
        Features.KEEP_SCREEN_ON, Features.DOUBLE_BACK_EXIT, Features.AUDIO_CONTROL, Features.HAPTIC_CONTROL,
        Features.SESSION_STATS, Features.AMOLED, Features.CURATED_PALETTES, Features.ACCENT,
        Features.BOARD_COLORS, Features.CUSTOM_HOME, Features.CUSTOM_TABS, Features.HIDE_PREMIUM,
        Features.LIMIT_TOASTS, Features.NO_ADS, Features.NO_RATING_PROMPTS, Features.HIGH_REFRESH_RATE,
        Features.NIGHT_DIMMER, Features.DISPLAY_CONTROLS, Features.TYPOGRAPHY, Features.LOCAL_CUSTOM_TITLE,
        Features.BLOCK_TELEMETRY, Features.SANITIZE_LINKS, Features.DISCORD, Features.QUICK_MENU,
        Features.CRASH_HANDLER, Features.LOGS, Features.CACHE_MANAGER,
        "x0r_language", "x0r_sound_volume_pct", "x0r_dark_palette", "x0r_orientation_mode",
        "x0r_immersive_fullscreen", "x0r_target_hz", "x0r_local_title_username", "x0r_local_title_badge",
        "x0r_night_dim_percent", "x0r_night_warm_filter", "x0r_night_scheduled", "x0r_night_start_hour",
        "x0r_night_end_hour", "x0r_tilt_guard_minutes", "x0r_font_scale_pct", "x0r_high_contrast_coords",
        "x0r_zen_hide_ratings", "x0r_zen_hide_chat", "x0r_zen_hide_league", "lichess_review_method"
    ));

    private static final String[] ALLOWED_PREFIXES = {
        "board_", "home_", "tabs_", "arcade_", "accent_", "stockfish_", "review_", "puzzle_", "lichess_puzzle_", "speak_"
    };

    private static final Set<String> FLOAT_KEYS = new HashSet<>(Arrays.asList(
        "lichess_puzzle_rating", "lichess_puzzle_deviation", "lichess_puzzle_volatility"
    ));

    private static final Set<String> STRING_SET_KEYS = new HashSet<>(Arrays.asList(
        "home_hidden_tiles_v2", "home_hidden_sections_v2"
    ));

    private BackupManager() {}

    public static boolean isSensitiveKey(String key) {
        if (key == null || key.isEmpty()) return true;
        String lower = key.toLowerCase(Locale.ROOT);
        for (String kw : SECRET_KEYWORDS) {
            if (lower.contains(kw)) return true;
        }
        for (String prefix : PROTECTED_PREFIXES) {
            if (lower.startsWith(prefix)) return true;
        }
        return false;
    }

    public static boolean isAllowedBackupKey(String key) {
        if (isSensitiveKey(key) || key.startsWith("_") || key.length() > 128) return false;
        if (ALLOWED_EXACT_KEYS.contains(key)) return true;
        for (String prefix : ALLOWED_PREFIXES) {
            if (key.startsWith(prefix)) return true;
        }
        return false;
    }

    public static String exportJson() {
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return "{}";
        return exportMapToJson(prefs.getAll());
    }

    public static String exportMapToJson(Map<String, ?> all) {
        try {
            JSONObject root = new JSONObject();
            root.put("_schema", "zaxor-chess-x0r-v1");
            JSONObject data = new JSONObject();
            if (all != null) {
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    String k = e.getKey();
                    Object v = e.getValue();
                    if (!isAllowedBackupKey(k) || v == null) continue;
                    if (v instanceof Boolean || v instanceof Integer || v instanceof Long || v instanceof Float || v instanceof String) {
                        data.put(k, v);
                    } else if (v instanceof Set<?>) {
                        JSONArray arr = new JSONArray();
                        for (Object item : (Set<?>) v) {
                            if (item instanceof String) arr.put(item);
                        }
                        data.put(k, arr);
                    }
                }
            }
            root.put("settings", data);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    public static Map<String, Object> parseBackupJson(String json) throws Exception {
        if (json == null || json.length() > MAX_BACKUP_CHARS) {
            throw new IllegalArgumentException("Backup JSON too large");
        }
        Map<String, Object> out = new HashMap<>();
        JSONObject root = new JSONObject(json);
        JSONObject data = root.has("settings") ? root.getJSONObject("settings") : root;
        Iterator<String> keys = data.keys();
        while (keys.hasNext()) {
            if (out.size() >= MAX_BACKUP_KEYS) break;
            String k = keys.next();
            if (!isAllowedBackupKey(k)) continue;
            Object val = data.get(k);
            if (FLOAT_KEYS.contains(k)) {
                if (val instanceof Number) {
                    out.put(k, ((Number) val).floatValue());
                }
            } else if (STRING_SET_KEYS.contains(k)) {
                if (val instanceof JSONArray) {
                    JSONArray arr = (JSONArray) val;
                    Set<String> set = new HashSet<>();
                    int cap = Math.min(arr.length(), 128);
                    for (int i = 0; i < cap; i++) {
                        Object item = arr.opt(i);
                        if (item instanceof String && ((String) item).length() <= 256) {
                            set.add((String) item);
                        }
                    }
                    out.put(k, set);
                }
            } else if (val instanceof Boolean || val instanceof Integer || val instanceof Long || val instanceof String || val instanceof Double) {
                if (val instanceof String && ((String) val).length() > 4096) continue;
                out.put(k, val);
            }
        }
        return out;
    }

    public static int importJson(String json) throws Exception {
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return 0;
        Map<String, Object> parsed = parseBackupJson(json);
        SharedPreferences.Editor ed = prefs.edit();
        int count = 0;
        for (Map.Entry<String, Object> e : parsed.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (v instanceof Boolean) { ed.putBoolean(k, (Boolean) v); count++; }
            else if (v instanceof Float) { ed.putFloat(k, (Float) v); count++; }
            else if (v instanceof Integer) { ed.putInt(k, (Integer) v); count++; }
            else if (v instanceof Long) { ed.putLong(k, (Long) v); count++; }
            else if (v instanceof Double) { ed.putFloat(k, ((Double) v).floatValue()); count++; }
            else if (v instanceof String) { ed.putString(k, (String) v); count++; }
            else if (v instanceof Set<?>) {
                @SuppressWarnings("unchecked")
                Set<String> s = (Set<String>) v;
                ed.putStringSet(k, s);
                count++;
            }
        }
        ed.apply();
        return count;
    }

    public static void resetSafeDefaults() {
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return;
        SharedPreferences.Editor ed = prefs.edit();
        for (String key : prefs.getAll().keySet()) {
            if (!isSensitiveKey(key)) ed.remove(key);
        }
        ed.apply();
    }
}
