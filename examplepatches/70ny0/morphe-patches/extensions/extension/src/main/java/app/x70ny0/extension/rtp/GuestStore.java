package app.x70ny0.extension.rtp;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

// Local, on-device store for the RTP Play TV guest account. It answers the app's favorites and
// watched/continue-watching requests from private SharedPreferences, so those features work with
// no RTP account and nothing is synced to an RTP server.
@SuppressWarnings("unused")
public final class GuestStore {
    private static final String PREFS = "rtp_guest";
    private static final String KEY_FAV = "favorites";
    private static final String KEY_WATCH = "watched";

    private GuestStore() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String getArray(Context ctx, String key) {
        String value = prefs(ctx).getString(key, "[]");
        if (value == null || value.length() == 0) {
            return "[]";
        }
        return value;
    }

    private static void setArray(Context ctx, String key, String value) {
        prefs(ctx).edit().putString(key, value).apply();
    }

    private static JSONObject unwrapFavorite(String body) {
        if (body == null || body.length() == 0) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(body);
            JSONObject favorite = root.optJSONObject("favorite");
            return favorite != null ? favorite : root;
        } catch (Exception e) {
            return null;
        }
    }

    private static String saveFavorite(Context ctx, String body) {
        JSONObject favorite = unwrapFavorite(body);
        if (favorite == null) {
            return "{}";
        }
        try {
            String key = favorite.optString("key", "");
            JSONArray old = new JSONArray(getArray(ctx, KEY_FAV));
            JSONArray out = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                if (key.length() > 0 && key.equals(item.optString("key", ""))) {
                    continue;
                }
                out.put(item);
            }
            out.put(favorite);
            setArray(ctx, KEY_FAV, out.toString());
        } catch (Exception e) {
            // ignore malformed local data
        }
        return "{}";
    }

    private static String deleteFavorite(Context ctx, String body) {
        JSONObject favorite = unwrapFavorite(body);
        if (favorite == null) {
            return "{}";
        }
        try {
            String key = favorite.optString("key", "");
            JSONArray old = new JSONArray(getArray(ctx, KEY_FAV));
            JSONArray out = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                if (key.length() > 0 && key.equals(item.optString("key", ""))) {
                    continue;
                }
                out.put(item);
            }
            setArray(ctx, KEY_FAV, out.toString());
        } catch (Exception e) {
            // ignore malformed local data
        }
        return "{}";
    }

    private static String saveWatched(Context ctx, String body) {
        if (body == null || body.length() == 0) {
            return "{}";
        }
        try {
            JSONObject watched = new JSONObject(body);
            String programId = watched.optString("program_id", "");
            String key = watched.optString("key", "");
            if (watched.optString("project", "").length() == 0) {
                watched.put("project", "play");
            }
            if (watched.optString("profile_id", "").length() == 0) {
                watched.put("profile_id", "guest-profile");
            }
            JSONArray old = new JSONArray(getArray(ctx, KEY_WATCH));
            JSONArray out = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                if (programId.equals(item.optString("program_id", "")) && key.equals(item.optString("key", ""))) {
                    continue;
                }
                out.put(item);
            }
            out.put(watched);
            setArray(ctx, KEY_WATCH, out.toString());
        } catch (Exception e) {
            // ignore malformed local data
        }
        return "{}";
    }

    private static String lastPathSegment(String path) {
        String clean = path == null ? "" : path;
        int query = clean.indexOf('?');
        if (query >= 0) {
            clean = clean.substring(0, query);
        }
        while (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        int slash = clean.lastIndexOf('/');
        return slash >= 0 ? clean.substring(slash + 1) : clean;
    }

    private static boolean isDigits(String s) {
        if (s == null || s.length() == 0) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String filterWatched(Context ctx, String path) {
        try {
            String clean = path;
            int query = clean.indexOf('?');
            if (query >= 0) {
                clean = clean.substring(0, query);
            }
            String[] parts = clean.split("/");
            String programId = parts.length > 0 ? parts[parts.length - 1] : "";
            if (programId.length() == 0) {
                return getArray(ctx, KEY_WATCH);
            }
            JSONArray old = new JSONArray(getArray(ctx, KEY_WATCH));
            JSONArray out = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item != null && programId.equals(item.optString("program_id", ""))) {
                    out.put(item);
                }
            }
            return out.toString();
        } catch (Exception e) {
            return "[]";
        }
    }

    public static String handle(Context ctx, String path, String method, String body) {
        if (ctx == null) {
            return "{}";
        }
        String p = path == null ? "" : path;
        String lower = p.toLowerCase();
        String m = method == null ? "GET" : method.toUpperCase();
        try {
            if (lower.contains("favorites")) {
                if ("GET".equals(m)) {
                    return getArray(ctx, KEY_FAV);
                }
                if ("POST".equals(m) || "PUT".equals(m)) {
                    return saveFavorite(ctx, body);
                }
                if ("DELETE".equals(m)) {
                    return deleteFavorite(ctx, body);
                }
                return "{}";
            }
            if (lower.contains("watch")) {
                if ("GET".equals(m)) {
                    // Callers use "watching", "watching/" or "watching/play" (the project) for the
                    // whole list, and "watch/<id>" for one program. Only a trailing numeric id is a
                    // per-program lookup; anything else (a project like "play", or no tail) is the
                    // full list.
                    String seg = lastPathSegment(lower);
                    if (isDigits(seg)) {
                        return filterWatched(ctx, p);
                    }
                    return getArray(ctx, KEY_WATCH);
                }
                return "{}";
            }
            if (lower.contains("telemetry") || lower.contains("ended")) {
                if ("POST".equals(m) || "PUT".equals(m)) {
                    return saveWatched(ctx, body);
                }
                return "{}";
            }
            return "GET".equals(m) ? "[]" : "{}";
        } catch (Exception e) {
            return "GET".equals(m) ? "[]" : "{}";
        }
    }
}
