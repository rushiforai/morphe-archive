package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

import fr.josselinonduty.snapchat.ModOverlay;

/**
 * Current Snapchat account identity for local account-scoped stores (deleted history, friend notes, extras).
 * Reads Snapchat's own user-scoped identity preference (the logged-in user's UUID), then the last logged-in
 * username, so switching accounts changes the bucket key even when the legacy outgoing-sender pref is stale.
 */
public final class AccountIdentity {
    private static final String USER_KEYS_PREFS = "user_scoped_identity_keys";
    private static final String KEY_USER_ID = "user_id";
    private static final String IDENTITY_PREFS = "identity_persistent_store";
    private static final String KEY_LAST_USERNAME = "LAST_LOGGED_IN_USERNAME";

    private AccountIdentity() {}

    /** Returns current user UUID hex, or "u:<username>" when only the username pref is available; null if unknown. */
    public static String currentKey() {
        try {
            Context c = ModOverlay.getAppContext();
            if (c == null) return null;
            String hex = currentUserIdHex(c);
            if (hex != null) return hex;
            SharedPreferences id = c.getSharedPreferences(IDENTITY_PREFS, Context.MODE_PRIVATE);
            String name = id.getString(KEY_LAST_USERNAME, "");
            if (name != null) {
                name = name.trim().toLowerCase(Locale.US);
                if (!name.isEmpty() && name.length() <= 64 && name.matches("[a-z0-9._-]+")) return "u:" + name;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String currentUserIdHex(Context c) {
        try {
            SharedPreferences keys = c.getSharedPreferences(USER_KEYS_PREFS, Context.MODE_PRIVATE);
            String uid = keys.getString(KEY_USER_ID, "");
            if (uid != null) {
                String norm = uid.trim().toLowerCase(Locale.US).replace("-", "");
                if (norm.matches("[0-9a-f]{32}")) return norm;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
