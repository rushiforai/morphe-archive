// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import com.android.volley.NetworkResponse;
import java.util.Map;
import java.util.TreeMap;

/** What the answers to Sync's Volley requests share. */
final class Answers {
    static final String TAG = "edbfi";
    /** Sync's own requests to services other than Reddit time out after 10 seconds: as long as they wait. */
    static final int TIMEOUT_MS = 10_000;

    private Answers() {}

    /** A JSON response made on the phone. */
    static NetworkResponse json(int status, byte[] body) {
        return new NetworkResponse(status, body, jsonHeaders(), false, 0);
    }

    static Map<String, String> jsonHeaders() {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        headers.put("Content-Type", "application/json");
        return headers;
    }

    /** A failure, whose empty body Sync's parsers reject. */
    static NetworkResponse failure() {
        return json(502, new byte[0]);
    }
}
