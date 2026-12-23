// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun.spoofclient;

import android.app.Application;
import android.content.Context;
import app.edbfi.behaviour.reddit.api.OAuthRedirect;
import app.edbfi.runtime.rifisfun.api.AppTokenNote;
import app.reseam.runtime.Export;

/**
 * The parts of "Spoof client" that run in rif. {@code app.edbfi.behaviour.reddit.api} holds the rules: {@code
 * OAuthRedirect} for the login callback and {@code AppTokenClient} for the logged-out token, whose note {@link
 * AppTokenNote} keeps.
 */
public final class SpoofClient {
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
        return AppTokenNote.expiry(context, clientId, token, expiry);
    }

    /** Notes that the app-only token rif hands out was issued to {@code clientId}. */
    @Export
    public static void appTokenIssued(String token, String clientId) {
        AppTokenNote.issued(context, clientId, token);
    }
}
