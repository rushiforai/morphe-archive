/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.oauth;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import app.mix.extension.shared.requests.Requester;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

/** Bearer tokens minted from the signed-in account's refresh token, for requests made outside Sync's queue. */
public final class AccessTokens {
    private static final String TAG = "MixOAuth";
    private static final String TOKEN_URL = "https://oauth.reddit.com/api/v1/access_token";
    private static final int TIMEOUT_MS = 15_000;
    private static final long EXPIRY_MARGIN_S = 60L;

    private static Token cached;

    private AccessTokens() {
    }

    /** Token for the currently selected account, or null when signed out or unconfigured. */
    public static String current(Context context) {
        String refreshToken = SyncPreferences.global().getString("refresh_token", null);
        if (refreshToken == null || refreshToken.isEmpty()) return null;
        return get(OAuthClientSettings.basicAuthorization(), refreshToken, OAuthClientSettings.userAgent());
    }

    public static synchronized String get(String basicAuth, String refreshToken, String userAgent) {
        String session = basicAuth + '\n' + refreshToken + '\n' + userAgent;
        Token token = cached;
        if (token != null && session.equals(token.session) && System.currentTimeMillis() < token.expiry) {
            return token.value;
        }
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(TOKEN_URL).openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Authorization", basicAuth);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            if (userAgent != null && !userAgent.isEmpty()) connection.setRequestProperty("User-Agent", userAgent);
            byte[] form = ("grant_type=refresh_token&refresh_token=" + Uri.encode(refreshToken))
                    .getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(form.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(form);
            }
            if (connection.getResponseCode() != 200) {
                Log.w(TAG, "token HTTP " + connection.getResponseCode());
                return null;
            }
            JSONObject json = Requester.parseJSONObjectAndDisconnect(connection);
            String value = json.optString("access_token", "");
            if (value.isEmpty()) return null;
            long expiresIn = json.optLong("expires_in", 3600L);
            cached = new Token(session, value,
                    System.currentTimeMillis() + Math.max(0L, expiresIn - EXPIRY_MARGIN_S) * 1000L);
            return value;
        } catch (Exception error) {
            Log.w(TAG, "token request failed", error);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static final class Token {
        final String session;
        final String value;
        final long expiry;

        Token(String session, String value, long expiry) {
            this.session = session;
            this.value = value;
            this.expiry = expiry;
        }
    }
}
