// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.redgifs;

import android.util.Log;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsRequests;
import app.edbfi.extension.shared.redgifs.RedgifsClient;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;

/**
 * Answers Sync's three Redgifs requests at the start of Volley's {@code BasicNetwork.performRequest}, on Volley's
 * network threads, with Redgifs' temporary tokens ({@link RedgifsRequests}).
 */
public final class RedgifsNetwork {
    private static final String TAG = "edbfi";
    // Sync's own requests to services other than Reddit time out after 10 seconds.
    static final RedgifsApi API = new RedgifsApi(new RedgifsClient(10_000));

    private RedgifsNetwork() {}

    /**
     * The answer to one of Sync's Redgifs requests, or null for any other request, which Sync then sends itself. Never
     * null for a Redgifs request: Sync's own would send Redgifs its client credentials and the User-Agent it sends to
     * Reddit. A failure becomes an error response, which Sync reports as a failed load.
     */
    @Export
    public static NetworkResponse answer(String url) {
        if (!RedgifsRequests.handles(url)) return null;
        RedgifsApi.Reply reply = RedgifsRequests.answer(url, API);
        if (reply.status == RedgifsRequests.FAILURE) {
            Log.w(TAG, "Redgifs request failed: " + url + ": " + reply.reason);
        }
        return new NetworkResponse(reply.status, reply.body, reply.headers, false, 0);
    }
}
