// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.api;

import android.content.Context;
import android.content.SharedPreferences;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Keeps a note of the last app-only token rif handed out in the extension's own preferences: the client ID it was issued
 * to and a hash, so only rif stores the token. rif caches one for up to a day, so a token from another client (an earlier
 * build with other Spoof client options) would fail every logged-out request until it expired: rif gets a new one. The
 * context is null before rif started; the token then stays as it is, as it does when the preferences don't open.
 */
public final class AppTokenNote {
    /** Installed apps have their note in this file, under this key. */
    private static final String FILE = "app.edbfi.extension.rifisfun";
    private static final String KEY = "app_token_client";

    /** The note made last. rif asks about the same token on every logged-out request, so it is hashed only once. */
    private static volatile Note last;

    private AppTokenNote() {}

    private static final class Note {
        final String clientId;
        final String token;
        final String text;

        Note(String clientId, String token) {
            this.clientId = clientId;
            this.token = token;
            this.text = clientId + ":" + sha256(token);
        }
    }

    /**
     * The expiry rif reads for its cached app-only token, or 0, which makes it get a new one, when that token wasn't
     * issued to {@code clientId}: a token from another client would fail every logged-out request until it expired.
     */
    public static long expiry(Context context, String clientId, String token, long expiry) {
        try {
            if (token == null || token.isEmpty() || context == null) return expiry;
            return note(clientId, token).equals(preferences(context).getString(KEY, null)) ? expiry : 0;
        } catch (RuntimeException error) {
            return expiry;
        }
    }

    /** Notes that the app-only token rif hands out was issued to {@code clientId}. */
    public static void issued(Context context, String clientId, String token) {
        try {
            if (token == null || token.isEmpty() || context == null) return;
            SharedPreferences preferences = preferences(context);
            String note = note(clientId, token);
            if (!note.equals(preferences.getString(KEY, null))) preferences.edit().putString(KEY, note).apply();
        } catch (RuntimeException ignored) {
            // At worst the next request gets a new token.
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static String note(String clientId, String token) {
        Note note = last;
        if (note == null || !note.token.equals(token) || !note.clientId.equals(clientId)) {
            note = new Note(clientId, token);
            last = note;
        }
        return note.text;
    }

    private static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format(Locale.ROOT, "%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
