// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.redgifs;

import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsGifs;

/**
 * Lets rif's own Redgifs lookup, {@code GET https://api.redgifs.com/v2/gifs/<id>}, work again with Redgifs' temporary
 * tokens ({@link RedgifsApi}). The lookup sends the token's User-Agent, and api.redgifs.com loses the pins rif gave
 * it.
 */
public final class RedgifsLookup {
    private static final String TAG = "edbfi";
    // rif's own requests time out after 20 seconds.
    private static final RedgifsApi API = new RedgifsApi(Http.NETWORK, 20_000);

    /** The token this thread's lookup got last: rif tries again on the same thread. */
    private static final ThreadLocal<String> SENT = new ThreadLocal<>();

    private RedgifsLookup() {}

    /**
     * Called by rif's lookup in place of its token getter, with the status of the lookup's previous try, 0 for none:
     * rif tries again only when Redgifs rejected the token (400, 401, 403). Returns null when no token could be had,
     * which rif reports as a failed load without trying again.
     */
    public static String token(int previousStatus) {
        try {
            String token = API.session(previousStatus == 0 ? null : SENT.get()).token;
            SENT.set(token);
            return token;
        } catch (Exception error) {
            Log.w(TAG, "Redgifs token request failed", error);
            return null;
        }
    }

    /** The User-Agent of rif's lookup: the one the token was issued to. */
    public static String userAgent() {
        return Http.systemUserAgent();
    }

    /** The gif ID rif looks up, lowercased; anything that isn't a plain ID passes through as it was. */
    public static String gifId(String id) {
        String lowercase = RedgifsGifs.id(id);
        return lowercase == null ? id : lowercase;
    }

    /** The pins rif adds for {@code host}: none for api.redgifs.com. */
    public static String[] pins(String host, String[] pins) {
        String[] kept = RedgifsApi.pins(host, pins);
        if (kept != pins) Log.i(TAG, "Unpinned " + host);
        return kept;
    }
}
