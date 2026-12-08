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

    private static final Set<String> FLOAT_KEYS = new HashSet<>(Arrays.asList(
        "lichess_puzzle_rating", "lichess_puzzle_deviation", "lichess_puzzle_volatility"
    ));

    private static final Set<String> STRING_SET_KEYS = new HashSet<>(Arrays.asList(
        "home_hidden_tiles_v2", "home_hidden_sections_v2", "studio_favorites"
    ));

    private static final Set<String> INT_KEYS = new HashSet<>(Arrays.asList(
        "x0r_sound_volume_pct", "x0r_orientation_mode", "x0r_target_hz",
        "x0r_night_dim_percent", "x0r_night_start_hour", "x0r_night_end_hour",
        "x0r_tilt_guard_minutes", "x0r_tilt_max_games", "x0r_font_scale_pct",
        "lichess_puzzle_target", "lichess_puzzle_solved", "lichess_puzzle_failed",
        "bridge_threads", "bridge_hash",
        "board_dark", "board_light", "accent_color",
        "review_depth", "review_depth_laptop", "review_engines",
        "stockfish_depth", "stockfish_lines", "stockfish_elo",
        "studio_custom_accent", "studio_corner_dp"
    ));

    private static final Set<String> STRING_KEYS = new HashSet<>(Arrays.asList(
        "x0r_language", "x0r_sound_pack", "x0r_dark_palette",
        "x0r_local_title_username", "x0r_local_title_badge",
        "lichess_review_method", "lichess_puzzle_history",
        "review_mode", "home_tile_order_v2", "tabs_order", "tabs_shown",
        "stockfish_api_provider",
        "studio_theme_mode", "studio_preset", "studio_density",
        "studio_icon_style", "studio_surface_style", "studio_anim_mode", "studio_recent"
    ));

    private static final Set<String> BOOL_KEYS = new HashSet<>(Arrays.asList(
        Features.GAME_REVIEW, Features.STOCKFISH, Features.GREAT_MOVES, Features.COMPUTER_REVIEW,
        Features.NETWORK_SCAN, Features.CLOUD_EVAL, Features.OPENING_EXPLORER, Features.LICHESS_PUZZLES, Features.PGN_EXPORT,
        Features.ARROWS, Features.ARROWS_REVIEWS, Features.COORDINATES, Features.BLINDFOLD,
        Features.SPEAK_MOVES, Features.ARCADE, Features.SHORT_TIME_CONTROLS, Features.ZEN_MODE,
        Features.KEEP_SCREEN_ON, Features.DOUBLE_BACK_EXIT, Features.AUDIO_CONTROL, Features.SOUND_PACKS, Features.HAPTIC_CONTROL,
        Features.SESSION_STATS, Features.AMOLED, Features.CURATED_PALETTES, Features.ACCENT,
        Features.BOARD_COLORS, Features.CUSTOM_HOME, Features.CUSTOM_TABS, Features.HIDE_PREMIUM,
        Features.LIMIT_TOASTS, Features.NO_ADS, Features.NO_RATING_PROMPTS, Features.HIGH_REFRESH_RATE,
        Features.NIGHT_DIMMER, Features.DISPLAY_CONTROLS, Features.TYPOGRAPHY, Features.LOCAL_CUSTOM_TITLE,
        Features.BLOCK_TELEMETRY, Features.SANITIZE_LINKS, Features.DISCORD, Features.QUICK_MENU,
        Features.CRASH_HANDLER, Features.LOGS, Features.CACHE_MANAGER,
        "x0r_immersive_fullscreen", "x0r_night_warm_filter", "x0r_night_scheduled",
        "x0r_high_contrast_coords", "x0r_zen_hide_ratings", "x0r_zen_hide_chat",
        "x0r_zen_hide_league", "x0r_zen_hide_clocks", "x0r_zen_hide_identity",
        "board_app_theme", "speak_coordinates", "speak_notation", "review_great",
        "stockfish_arrows", "stockfish_bar", "stockfish_hide_opponent_arrows",
        "stockfish_threat_arrow", "stockfish_mate_announcement",
        "studio_use_custom_accent", "studio_header_gradient", "studio_haptics"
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
        return BOOL_KEYS.contains(key)
                || INT_KEYS.contains(key)
                || FLOAT_KEYS.contains(key)
                || STRING_KEYS.contains(key)
                || STRING_SET_KEYS.contains(key);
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
                    double dv = ((Number) val).doubleValue();
                    float fv = (float) dv;
                    if (Double.isFinite(dv) && Float.isFinite(fv)) {
                        out.put(k, fv);
                    }
                }
            } else if (INT_KEYS.contains(k)) {
                if (val instanceof Integer) {
                    out.put(k, val);
                } else if (val instanceof Long) {
                    long lv = (Long) val;
                    if (lv >= Integer.MIN_VALUE && lv <= Integer.MAX_VALUE) out.put(k, (int) lv);
                }
            } else if (BOOL_KEYS.contains(k)) {
                if (val instanceof Boolean) {
                    out.put(k, val);
                }
            } else if (STRING_KEYS.contains(k)) {
                if (val instanceof String && ((String) val).length() <= 4096) {
                    if (app.zaxor.extension.chess.ChessI18n.PREF_LANGUAGE.equals(k)) {
                        out.put(k, app.zaxor.aurora.AuroraI18n.normalizeMode((String) val));
                    } else {
                        out.put(k, val);
                    }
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
        String importedLang = null;
        for (Map.Entry<String, Object> e : parsed.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (v instanceof Boolean) { ed.putBoolean(k, (Boolean) v); count++; }
            else if (v instanceof Float) { ed.putFloat(k, (Float) v); count++; }
            else if (v instanceof Integer) { ed.putInt(k, (Integer) v); count++; }
            else if (v instanceof Long) { ed.putLong(k, (Long) v); count++; }
            else if (v instanceof Double) { ed.putFloat(k, ((Double) v).floatValue()); count++; }
            else if (v instanceof String) {
                ed.putString(k, (String) v);
                if (app.zaxor.extension.chess.ChessI18n.PREF_LANGUAGE.equals(k)) {
                    importedLang = (String) v;
                }
                count++;
            }
            else if (v instanceof Set<?>) {
                Set<String> strSet = new HashSet<>();
                for (Object item : (Set<?>) v) {
                    if (item instanceof String) strSet.add((String) item);
                }
                ed.putStringSet(k, strSet);
                count++;
            }
        }
        ed.commit();
        if (importedLang != null) {
            app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(importedLang);
        }
        return count;
    }

    public static void resetSafeDefaults() {
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return;
        SharedPreferences.Editor ed = prefs.edit();
        for (String key : prefs.getAll().keySet()) {
            if (isAllowedBackupKey(key)) ed.remove(key);
        }
        ed.apply();
    }
}
