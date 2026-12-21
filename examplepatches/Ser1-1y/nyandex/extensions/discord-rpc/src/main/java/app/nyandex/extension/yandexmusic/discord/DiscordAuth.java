/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified for Nyandex (Copyright 2026 Nyandex contributors, GPL-3.0): adapted from Morphe's DiscordAuth and
 * DiscordApi.fetchUserName. The login page is a WebView dialog that catches the redirect (no activity), the
 * tokens go to a Keystore-encrypted store, JSON and forms are built by DiscordCore, and errors are logged
 * with the HTTP status and OAuth error code only.
 * This is not the original Morphe code.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.content.Context;
import android.util.Log;

import java.security.SecureRandom;

/**
 * OAuth2 authorization of Nyandex's Discord application, with PKCE since the app cannot keep a
 * client secret. The access token only allows what the user approved on Discord's authorization
 * page: showing a status and reading the basic account information.
 */
final class DiscordAuth {
    private static final String TAG = "NyandexDiscord";
    private static final int VERIFIER_BYTES = 32;
    private static final int STATE_BYTES = 16;
    private static final SecureRandom random = new SecureRandom();

    /** The state and verifier of the login page that is open; the page lives in this process. */
    private static String pendingState;
    private static String pendingVerifier;
    /** Counts logins, logouts and refreshes, so a refresh that ran without the lock can tell it is stale. */
    private static int generation;

    private DiscordAuth() {
    }

    static boolean isLoggedIn(Context context) {
        return DiscordTokenStore.hasTokens(context);
    }

    /** Start a login; returns the address of Discord's authorization page. */
    static synchronized String startAuthorization() {
        pendingState = DiscordCore.randomBase64Url(random, STATE_BYTES);
        pendingVerifier = DiscordCore.randomBase64Url(random, VERIFIER_BYTES);
        return DiscordCore.authorizeUrl(pendingState, pendingVerifier);
    }

    /** Forget a started login (the page was closed). */
    static synchronized void cancelAuthorization() {
        pendingState = null;
        pendingVerifier = null;
    }

    /**
     * Exchange the code of the redirect for tokens and store them. Off the main thread.
     *
     * @return null on success, else a short reason for the log ("state", "access_denied", ...).
     */
    static String completeAuthorization(Context context, String redirectUrl) {
        final String verifier;
        final DiscordCore.Redirect redirect;
        synchronized (DiscordAuth.class) {
            redirect = DiscordCore.parseRedirect(redirectUrl, pendingState);
            verifier = pendingVerifier;
            // The authorization can be completed only once.
            pendingState = null;
            pendingVerifier = null;
        }
        if (redirect.code == null) return redirect.error;
        Response response = post(DiscordCore.TOKEN_URL,
                DiscordCore.tokenForm(DiscordCore.codeGrant(redirect.code, verifier)));
        DiscordCore.Tokens tokens = response.ok()
                ? DiscordCore.parseTokens(response.body, null, System.currentTimeMillis()) : null;
        if (tokens == null) return "token exchange failed";
        synchronized (DiscordAuth.class) {
            if (!DiscordTokenStore.save(context, tokens)) return "keystore";
            generation++;
        }
        String name = fetchUserName(tokens.accessToken);
        if (name != null) DiscordTokenStore.setUsername(context, name);
        return null;
    }

    /**
     * The access token, refreshed if it expires soon; null if logged out or it cannot be
     * refreshed now. Blocks on the network about once a week; never on the main thread. The
     * network request runs without the lock, so a logout from the settings never waits for it.
     */
    static String accessToken(Context context) {
        final DiscordCore.Tokens tokens;
        final int seen;
        synchronized (DiscordAuth.class) {
            try {
                tokens = DiscordTokenStore.load(context);
            } catch (DiscordTokenStore.TemporarilyUnreadable unreadable) {
                return null;
            }
            if (tokens == null) {
                if (DiscordTokenStore.hasTokens(context)) DiscordTokenStore.clear(context, true);
                return null;
            }
            seen = generation;
        }
        long now = System.currentTimeMillis();
        if (!DiscordCore.needsRefresh(tokens.accessToken, tokens.expiresAtMs, now)) return tokens.accessToken;

        Response response = post(DiscordCore.TOKEN_URL,
                DiscordCore.tokenForm(DiscordCore.refreshGrant(tokens.refreshToken)));
        synchronized (DiscordAuth.class) {
            // Logged out or in again meanwhile: this answer belongs to a login that is gone.
            if (generation != seen) return null;
            if (response.ok()) {
                DiscordCore.Tokens fresh = DiscordCore.parseTokens(response.body, tokens.refreshToken, now);
                if (fresh != null && DiscordTokenStore.save(context, fresh)) {
                    generation++;
                    Log.i(TAG, "Discord access token refreshed");
                    return fresh.accessToken;
                }
            } else if (DiscordCore.isInvalidGrant(response.status, response.body)) {
                // The user removed the authorization in the Discord settings.
                Log.i(TAG, "Discord authorization is no longer valid");
                DiscordTokenStore.clear(context, true);
                generation++;
                return null;
            }
        }
        // The current token still works until it expires.
        return now < tokens.expiresAtMs ? tokens.accessToken : null;
    }

    /** Discord keeps refusing the login: forget it, and the settings ask for a new one. */
    static synchronized void loginRejected(Context context) {
        DiscordTokenStore.clear(context, true);
        generation++;
    }

    /** Make the next {@link #accessToken} refresh, after Discord refused the token. */
    static synchronized void invalidateAccessToken(Context context) {
        DiscordTokenStore.expireAccessToken(context);
    }

    /** Remove the tokens and revoke the authorization, so it leaves the Discord settings too. */
    static void logOut(Context context) {
        DiscordCore.Tokens tokens;
        synchronized (DiscordAuth.class) {
            try {
                tokens = DiscordTokenStore.load(context);
            } catch (DiscordTokenStore.TemporarilyUnreadable unreadable) {
                tokens = null;
            }
            DiscordTokenStore.clear(context, false);
            generation++;
        }
        if (tokens == null) return;
        final String refreshToken = tokens.refreshToken;
        Thread thread = new Thread(() -> {
            Response response = post(DiscordCore.REVOKE_URL, DiscordCore.revokeForm(refreshToken));
            if (!response.ok()) Log.i(TAG, "Could not revoke the Discord authorization: HTTP " + response.status);
        }, "NyandexDiscordRevoke");
        thread.setDaemon(true);
        thread.start();
    }

    /** The display name of the account, or null. */
    static String fetchUserName(String accessToken) {
        String answer = DiscordRpc.request("GET", DiscordCore.API + "/users/@me",
                DiscordCore.authorization(accessToken), null);
        return answer == null || answer.isEmpty() ? null : DiscordCore.username(answer);
    }

    private static final class Response {
        final int status;
        final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }

        boolean ok() {
            return status >= 200 && status < 300;
        }
    }

    /** A form POST to Discord's OAuth endpoints; status 0 when the request failed. */
    private static Response post(String url, String form) {
        DiscordHttp.Response response = DiscordHttp.send("POST", url, null,
                "application/x-www-form-urlencoded", form);
        if (response.status != 0 && !response.ok()) {
            // The status and the OAuth error code only: the body could hold a token.
            String error = DiscordCore.oauthError(response.body);
            Log.w(TAG, "Discord OAuth " + DiscordCore.apiPath(url) + " answered " + response.status
                    + (error == null ? "" : ": " + error));
        }
        return new Response(response.status, response.body);
    }
}
