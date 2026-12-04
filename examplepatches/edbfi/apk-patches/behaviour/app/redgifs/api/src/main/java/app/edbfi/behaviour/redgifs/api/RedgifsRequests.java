// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import org.json.JSONObject;

/**
 * Sync's three Redgifs requests, answered without sending them: its client-credentials token, which Redgifs disabled;
 * its address lookup, which is gone (404); and its gif lookup, sent with a temporary token instead. So neither the
 * client credentials nor the User-Agent Sync sends to Reddit go to Redgifs.
 */
public final class RedgifsRequests {
    public static final String CLIENT_TOKEN_URL = RedgifsApi.API + "/v2/oauth/client";
    public static final String ADDRESS_URL = RedgifsApi.API + "/info";
    /** What every failure answers. Sync reports it as a failed load, without its retry for a rejected token. */
    public static final int FAILURE = 502;

    private static final Map<String, String> JSON = Collections.singletonMap("Content-Type", "application/json");

    private RedgifsRequests() {}

    /** Whether the request to {@code url} is one of Sync's Redgifs requests. */
    public static boolean handles(String url) {
        return url != null
                && (url.startsWith(CLIENT_TOKEN_URL) || url.startsWith(ADDRESS_URL) || url.startsWith(RedgifsApi.GIF_URL));
    }

    /**
     * The answer to one of Sync's Redgifs requests: {@code {"access_token":…}} for the token, {@code {"remote-addr":…}}
     * for the address, and Redgifs' own reply for a gif. Never throws: anything that fails is a {@link #FAILURE}.
     */
    public static RedgifsApi.Reply answer(String url, RedgifsApi api) {
        try {
            if (url.startsWith(CLIENT_TOKEN_URL)) {
                return json(new JSONObject().put("access_token", api.session(0).token));
            }
            if (url.startsWith(ADDRESS_URL)) {
                String addr = api.session(0).addr;
                return json(new JSONObject().put("remote-addr", addr == null ? "" : addr));
            }
            String id = RedgifsGifs.idFromApiUrl(url);
            if (id == null) return failure("not a gif lookup");
            return api.gif(id);
        } catch (Exception error) {
            return failure(error.toString());
        }
    }

    private static RedgifsApi.Reply json(JSONObject body) {
        return new RedgifsApi.Reply(200, body.toString().getBytes(StandardCharsets.UTF_8), JSON);
    }

    private static RedgifsApi.Reply failure(String reason) {
        return new RedgifsApi.Reply(FAILURE, new byte[0], JSON, reason);
    }
}
