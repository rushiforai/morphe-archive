// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.app.Application;
import android.content.Context;
import android.net.Uri;
import app.edbfi.behaviour.reddit.api.AppToken;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.edbfi.runtime.rifisfun.api.AppTokenNote;
import app.reseam.runtime.Export;

/**
 * The parts of "Spoof client" that run in the app. {@code app.edbfi.behaviour.reddit.api} holds the rules: {@code
 * OAuthRedirect} for the login callback and {@code AppToken} for the logged-out token, whose client {@link AppTokenNote}
 * notes.
 */
public final class SpoofClient {
    private static volatile Context context;

    private SpoofClient() {}

    /** The "OAuth client ID" option, put here by the patch. */
    @Export
    private static native String clientId();

    /** Called first by {@code Application.onCreate}, for the preferences the note of the app-only token goes in. */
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

    /**
     * The expiry the app reads for its cached app-only token, or 0, which makes it get a new one, when that token
     * wasn't issued to the current client ID.
     */
    @Export
    public static long appTokenExpiry(String token, long expiry) {
        return AppTokenNote.expiry(context, clientId(), token, expiry);
    }

    /** Notes that the app-only token the app hands out was issued to the current client ID. */
    @Export
    public static void appTokenIssued(String token) {
        AppTokenNote.issued(context, clientId(), token);
    }
}
