// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.redgifs;

import android.util.Log;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsGifs;
import app.edbfi.extension.shared.redgifs.RedgifsClient;
import app.reseam.runtime.Export;

/**
 * Lets rif's own Redgifs lookup, {@code GET https://api.redgifs.com/v2/gifs/<id>}, work again with Redgifs' temporary
 * tokens ({@link RedgifsApi}). The lookup sends the token's User-Agent, and api.redgifs.com loses the pins rif gave
 * it.
 */
public final class RedgifsLookup {
    private static final String TAG = "edbfi";
    // rif's own requests time out after 20 seconds.
    private static final RedgifsApi API = new RedgifsApi(new RedgifsClient(20_000));

    private RedgifsLookup() {}

    /**
     * Called by rif's lookup in place of its token getter, with the status of the lookup's previous try, 0 for none:
     * rif tries again only when Redgifs rejected the token (400, 401, 403). Returns null when no token could be had,
     * which rif reports as a failed load without trying again.
     */
    @Export
    public static String token(int previousStatus) {
        try {
            return API.session(previousStatus).token;
        } catch (Exception error) {
            Log.w(TAG, "Redgifs token request failed", error);
            return null;
        }
    }

    /** The User-Agent of rif's lookup: the one the token was issued to. */
    @Export
    public static String userAgent() {
        return RedgifsApi.userAgent();
    }

    /** The gif ID rif looks up, lowercased; anything that isn't a plain ID passes through as it was. */
    @Export
    public static String gifId(String id) {
        String lowercase = RedgifsGifs.id(id);
        return lowercase == null ? id : lowercase;
    }

    /** The pins rif adds for {@code host}: none for api.redgifs.com. */
    @Export
    public static String[] pins(String host, String[] pins) {
        String[] kept = RedgifsApi.pins(host, pins);
        if (kept != pins) Log.i(TAG, "Unpinned " + host);
        return kept;
    }
}
