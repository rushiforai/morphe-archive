// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.Context;
import android.webkit.WebView;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.reseam.runtime.Export;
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
    @Export
    public static boolean matchesEndpoint(String callback, String redirect) {
        return OAuthRedirect.matchesEndpoint(callback, redirect);
    }

    /** Whether the login WebView stays where it is, asked first by its callback: {@link OAuthRedirect#ignores}. */
    @Export
    public static boolean ignores(WebView login, String callback, String redirect) {
        return OAuthRedirect.ignores(callback, redirect, state -> isLoginState(login.getContext(), state));
    }

    /** Sync's own check of a callback's state: the patch makes it call Sync's. */
    @Export
    private static native boolean isLoginState(Context context, String state);

    /** Encodes the login code, which Sync read decoded from the callback, for the token request's form. */
    @Export
    public static String encodeCode(String code) throws UnsupportedEncodingException {
        return URLEncoder.encode(code, "UTF-8");
    }
}
