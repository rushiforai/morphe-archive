// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.edbfi.behaviour.rifisfun.api.AppToken;
import app.reseam.runtime.Export;

/**
 * The parts of "Spoof client" that run in the app. {@code app.edbfi.behaviour} holds the rules: {@code
 * OAuthRedirect} for the login callback and {@code AppToken} for the logged-out token.
 */
public final class SpoofClient {
    private SpoofClient() {}

    /**
     * Replaces the login WebView's check that a URL starts with the redirect URI: whether it is a navigation to the
     * redirect URI's address.
     */
    @Export
    public static boolean matchesEndpoint(String callback, String redirect) {
        return OAuthRedirect.matchesEndpoint(callback, redirect);
    }

    /** Whether the login WebView stays where it is, asked first by its callback: {@link OAuthRedirect#ignores}. */
    @Export
    public static boolean ignores(String callback, String redirect) {
        return OAuthRedirect.ignores(callback, redirect, SpoofClient::isLoginState);
    }

    /** rif's own check of a callback's state: the patch makes it call rif's. */
    @Export
    private static native boolean isLoginState(String state);

    /** Replaces the app's check of whether a request takes the app-only token when no account is logged in. */
    @Export
    public static boolean usesAppToken(Uri uri) {
        return uri != null && AppToken.usesAppToken(uri.getScheme(), uri.getHost(), uri.getPath());
    }
}
