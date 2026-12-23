// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit.spoofclient;

import android.net.Uri;
import android.text.TextUtils;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.reseam.runtime.Export;

/**
 * The parts of "Spoof client" that run in Sync: the login WebView's callback.
 * {@code app.edbfi.behaviour.reddit.api.OAuthRedirect} holds the rules.
 */
public final class SpoofClient {
    private SpoofClient() {}

    /**
     * Replaces the login helper's check that a URL starts with the redirect URI: whether it is a navigation to the
     * redirect URI's address.
     */
    @Export
    public static boolean matchesEndpoint(String callback, String redirect) {
        return OAuthRedirect.matchesEndpoint(callback, redirect);
    }

    /**
     * Whether a navigation to the redirect URI is Reddit's answer to the login. The WebView ignores one that isn't,
     * rather than loading it or showing an error.
     */
    @Export
    public static boolean validResponse(String callback) {
        return OAuthRedirect.validResponse(callback);
    }

    /**
     * Whether a callback whose state isn't the login's carries an error, which the WebView ignores, so a forged
     * redirect can't end the login. A code with another state still gets Sync's own error.
     */
    @Export
    public static boolean hasError(Uri callback) {
        return callback != null && !TextUtils.isEmpty(callback.getQueryParameter("error"));
    }
}
