// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.behaviour.reddit.api.AppToken;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.edbfi.runtime.rifisfun.api.AppTokenNote;

/**
 * The parts of "Spoof client" that run in the app. {@code app.edbfi.behaviour.reddit.api} holds the rules: {@code
 * OAuthRedirect} for the login callback, {@code AppToken} and {@code AppTokenClient} for the logged-out token, whose
 * note {@link AppTokenNote} keeps.
 */
public final class SpoofClient {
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
        return AppTokenNote.expiry(App.context(), clientId(), token, expiry);
    }

    /** Notes that the app-only token the app hands out was issued to the current client ID. */
    public static void appTokenIssued(String token) {
        AppTokenNote.issued(App.context(), clientId(), token);
    }
}
