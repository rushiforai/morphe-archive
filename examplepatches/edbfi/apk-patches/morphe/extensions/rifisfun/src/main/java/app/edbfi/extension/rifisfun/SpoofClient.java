// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.content.SharedPreferences;
import android.net.Uri;
import app.edbfi.behaviour.reddit.api.AppToken;
import app.edbfi.behaviour.reddit.api.AppTokenClient;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;

/**
 * The parts of "Spoof client" that run in the app. {@code app.edbfi.behaviour.reddit.api} holds the rules: {@code
 * OAuthRedirect} for the login callback, {@code AppToken} and {@code AppTokenClient} for the logged-out token.
 */
public final class SpoofClient {
    private static final String APP_TOKEN_KEY = "app_token_client";

    private SpoofClient() {}

    /** The "OAuth client ID" option, put here by the patch. */
    public static String clientId() {
        return "";
    }

    /**
     * Replaces the login WebView's check that a URL starts with the redirect URI: whether it is a navigation to the
     * redirect URI's address.
     */
    public static boolean matchesEndpoint(String callback, String redirect) {
        return OAuthRedirect.matchesEndpoint(callback, redirect);
    }

    /**
     * Whether a navigation to the redirect URI is Reddit's answer to the login. The WebView ignores one that isn't,
     * rather than showing an error or closing the login.
     */
    public static boolean validResponse(String callback) {
        return OAuthRedirect.validResponse(callback);
    }

    /** Replaces the app's check of whether a request takes the app-only token when no account is logged in. */
    public static boolean usesAppToken(Uri uri) {
        return uri != null && AppToken.usesAppToken(uri.getScheme(), uri.getHost(), uri.getPath());
    }

    /**
     * The expiry the app reads for its cached app-only token, or 0, which makes it get a new one, when that token
     * wasn't issued to the current client ID.
     */
    public static long appTokenExpiry(String token, long expiry) {
        try {
            SharedPreferences preferences = App.preferences();
            if (token == null || token.isEmpty() || preferences == null) return expiry;
            return AppTokenClient.expiryFor(preferences.getString(APP_TOKEN_KEY, null), clientId(), token, expiry);
        } catch (RuntimeException error) {
            return expiry;
        }
    }

    /** Notes that the app-only token the app hands out was issued to the current client ID. */
    public static void appTokenIssued(String token) {
        try {
            SharedPreferences preferences = App.preferences();
            if (token == null || token.isEmpty() || preferences == null) return;
            String issued = AppTokenClient.issuedTo(clientId(), token);
            if (!issued.equals(preferences.getString(APP_TOKEN_KEY, null))) {
                preferences.edit().putString(APP_TOKEN_KEY, issued).apply();
            }
        } catch (RuntimeException ignored) {
            // At worst the next request gets a new token.
        }
    }
}
