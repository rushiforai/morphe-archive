// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun.spoofclient;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import app.edbfi.behaviour.reddit.api.AppTokenClient;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.reseam.runtime.Export;

/**
 * The parts of "Spoof client" that run in rif. {@code app.edbfi.behaviour.reddit.api} holds the rules: {@code
 * OAuthRedirect} for the login callback and {@code AppTokenClient} for the logged-out token.
 */
public final class SpoofClient {
    private static final String APP_TOKEN_KEY = "app_token_client";

    private static volatile Context context;

    private SpoofClient() {}

    /** Called when rif starts, for the preferences the note of the app-only token goes in. */
    @Export
    public static void init(Application application) {
        context = application.getApplicationContext();
    }

    /**
     * Replaces the login WebView's check that a URL starts with the redirect URI: whether it is a navigation to the
     * redirect URI's address.
     */
    @Export
    public static boolean matchesEndpoint(String callback, String redirect) {
        return OAuthRedirect.matchesEndpoint(callback, redirect);
    }

    /**
     * Whether a navigation to the redirect URI is Reddit's answer to the login. The WebView ignores one that isn't,
     * rather than showing an error or closing the login.
     */
    @Export
    public static boolean validResponse(String callback) {
        return OAuthRedirect.validResponse(callback);
    }

    /**
     * The expiry rif reads for its cached app-only token, or 0, which makes it get a new one, when that token wasn't
     * issued to {@code clientId}: a token from another client would fail every logged-out request until it expired.
     */
    @Export
    public static long appTokenExpiry(String token, long expiry, String clientId) {
        try {
            SharedPreferences preferences = preferences();
            if (token == null || token.isEmpty() || preferences == null) return expiry;
            return AppTokenClient.expiryFor(preferences.getString(APP_TOKEN_KEY, null), clientId, token, expiry);
        } catch (RuntimeException error) {
            return expiry;
        }
    }

    /** Notes that the app-only token rif hands out was issued to {@code clientId}. */
    @Export
    public static void appTokenIssued(String token, String clientId) {
        try {
            SharedPreferences preferences = preferences();
            if (token == null || token.isEmpty() || preferences == null) return;
            String issued = AppTokenClient.issuedTo(clientId, token);
            if (!issued.equals(preferences.getString(APP_TOKEN_KEY, null))) {
                preferences.edit().putString(APP_TOKEN_KEY, issued).apply();
            }
        } catch (RuntimeException ignored) {
            // At worst the next request gets a new token.
        }
    }

    /** The extension's own preferences, apart from rif's; null before rif started. */
    private static SharedPreferences preferences() {
        Context app = context;
        return app == null ? null : app.getSharedPreferences("app.edbfi.extension.rifisfun", Context.MODE_PRIVATE);
    }
}
