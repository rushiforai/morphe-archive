package app.zaxor.extension.chess.x0r;

import android.content.SharedPreferences;

import java.lang.reflect.Method;
import java.util.Locale;

import app.zaxor.extension.chess.Features;

/**
 * 100% local, privacy-first cosmetic title flair for your own Chess.com username.
 * Zero remote databases, zero network requests, purely visual on this device.
 */
public final class LocalCustomTitle {
    public static final String PREF_USERNAME = "x0r_local_title_username";
    public static final String PREF_TITLE = "x0r_local_title_badge";

    public static final String[] PRESETS = {"GM", "IM", "FM", "NM", "CM", "WGM", "WIM", "X0R"};

    private LocalCustomTitle() {}

    public static boolean enabled() {
        return Features.localCustomTitlePatched() && Features.isEnabled(Features.LOCAL_CUSTOM_TITLE);
    }

    public static String targetUsername() {
        SharedPreferences p = Features.preferences();
        return p == null ? "" : p.getString(PREF_USERNAME, "").trim();
    }

    public static void setTargetUsername(String username) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putString(PREF_USERNAME, username == null ? "" : username.trim()).apply();
    }

    public static String customBadge() {
        SharedPreferences p = Features.preferences();
        return sanitizeBadge(p == null ? "GM" : p.getString(PREF_TITLE, "GM"));
    }

    public static void setCustomBadge(String badge) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putString(PREF_TITLE, sanitizeBadge(badge)).apply();
    }

    public static String sanitizeBadge(String raw) {
        if (raw == null) return "";
        String cleaned = raw.trim().toUpperCase(Locale.US).replaceAll("[^A-Z0-9]", "");
        return cleaned.length() > 5 ? cleaned.substring(0, 5) : cleaned;
    }

    /** Hooked at return of UserData / LiveUserInfo / DailyUserInfo title getters. */
    public static String overrideTitle(Object model, String originalTitle) {
        if (!enabled() || model == null) return originalTitle;
        String wantedUser = targetUsername();
        String badge = customBadge();
        if (wantedUser.isEmpty() || badge.isEmpty()) return originalTitle;
        String username = extractUsername(model);
        if (username != null && username.equalsIgnoreCase(wantedUser)) {
            return badge;
        }
        return originalTitle;
    }

    private static String extractUsername(Object model) {
        for (String name : new String[]{"getUsername", "getUser_name", "getName"}) {
            try {
                Method m = model.getClass().getMethod(name);
                if (m.getReturnType() == String.class) {
                    Object v = m.invoke(model);
                    if (v instanceof String && !((String) v).isEmpty()) return (String) v;
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }
}
