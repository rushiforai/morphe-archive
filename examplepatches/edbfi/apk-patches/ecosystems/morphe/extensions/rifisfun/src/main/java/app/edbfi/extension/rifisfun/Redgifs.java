// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.util.Log;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsGifs;

/**
 * Lets the app's own Redgifs lookup, {@code GET https://api.redgifs.com/v2/gifs/<id>}, work again with Redgifs'
 * temporary tokens ({@link RedgifsApi}). The lookup sends the token's User-Agent, and api.redgifs.com loses the pins
 * the app gave it.
 */
public final class Redgifs {
    private static final RedgifsApi API = new RedgifsApi(
            (url, headers, followRedirects) -> {
                Http.Reply reply = Http.send("GET", url, headers, null, followRedirects);
                return new RedgifsApi.Reply(reply.status, reply.body, reply.headers);
            });

    private Redgifs() {}

    /** Turned on by the "Fix Redgifs" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /**
     * Called by the app's Redgifs lookup in place of its token getter, with the status of the lookup's previous try, 0
     * for none: the app tries again only when Redgifs rejected the token (400, 401, 403). Returns null when no token
     * could be had, which the app reports as a failed load without trying again.
     */
    public static String token(int previousStatus) {
        try {
            return API.session(previousStatus).token;
        } catch (Exception error) {
            Log.w(App.TAG, "Redgifs token request failed", error);
            return null;
        }
    }

    /** The User-Agent of the app's Redgifs lookup: the one the token was issued to. */
    public static String userAgent() {
        return RedgifsApi.userAgent();
    }

    /** The gif ID the app looks up, lowercased; anything that isn't a plain ID passes through as it was. */
    public static String gifId(String id) {
        String lowercase = RedgifsGifs.id(id);
        return lowercase == null ? id : lowercase;
    }

    /** The pins the app adds for {@code host}: none for api.redgifs.com. */
    public static String[] pins(String host, String[] pins) {
        String[] kept = pins(host, pins, isEnabled());
        if (kept != pins) Log.i(App.TAG, "Unpinned " + host);
        return kept;
    }

    static String[] pins(String host, String[] pins, boolean on) {
        return on ? RedgifsApi.pins(host, pins) : pins;
    }
}
