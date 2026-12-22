// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.net.Uri;
import android.text.TextUtils;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * The parts of "Spoof client" that run in the app: the login WebView's callback and the login code's encoding.
 * {@code app.edbfi.behaviour.reddit.api.OAuthRedirect} holds the rules.
 */
public final class SpoofClient {
    private SpoofClient() {}

    /**
     * Replaces the login helper's check that a URL starts with the redirect URI: whether it is a navigation to the
     * redirect URI's address.
     */
    public static boolean matchesEndpoint(String callback, String redirect) {
        return OAuthRedirect.matchesEndpoint(callback, redirect);
    }

    /**
     * Whether a navigation to the redirect URI is Reddit's answer to the login. The WebView ignores one that isn't,
     * rather than loading it or showing an error.
     */
    public static boolean validResponse(String callback) {
        return OAuthRedirect.validResponse(callback);
    }

    /**
     * Whether a callback whose state isn't the login's carries an error, which the WebView ignores, so a forged
     * redirect can't end the login. A code with another state still gets Sync's own error.
     */
    public static boolean hasError(Uri callback) {
        return callback != null && !TextUtils.isEmpty(callback.getQueryParameter("error"));
    }

    /** Encodes the login code, which Sync read decoded from the callback, for the token request's form. */
    public static String encodeCode(String code) throws UnsupportedEncodingException {
        return URLEncoder.encode(code, "UTF-8");
    }
}
