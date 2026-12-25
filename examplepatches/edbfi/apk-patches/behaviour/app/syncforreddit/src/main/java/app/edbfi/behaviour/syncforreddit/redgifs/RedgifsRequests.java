// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.redgifs;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsGifs;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Sync's three Redgifs requests, answered without sending them: its client-credentials token, which Redgifs disabled;
 * its address lookup, which is gone (404); and its gif lookup, sent with a temporary token instead. So neither the
 * client credentials nor the User-Agent Sync sends to Reddit go to Redgifs.
 */
public final class RedgifsRequests {
    public static final String CLIENT_TOKEN_URL = RedgifsApi.API + "/v2/oauth/client";
    public static final String ADDRESS_URL = RedgifsApi.API + "/info";

    private RedgifsRequests() {}

    /** Whether the request to {@code url} is one of Sync's Redgifs requests. */
    public static boolean handles(String url) {
        return url != null
                && (url.startsWith(CLIENT_TOKEN_URL) || url.startsWith(ADDRESS_URL) || url.startsWith(RedgifsApi.GIF_URL));
    }

    /**
     * The answer to one of Sync's Redgifs requests: {@code {"access_token":…}} for the token, {@code {"remote-addr":…}}
     * for the address, and Redgifs' own reply for a gif. Throws when there is none, when no
     * token could be had, and for a URL that isn't a gif lookup.
     */
    public static Http.Reply answer(String url, RedgifsApi api) throws Exception {
        if (url.startsWith(CLIENT_TOKEN_URL)) return json("access_token", api.session(null).token);
        if (url.startsWith(ADDRESS_URL)) {
            String addr = api.session(null).addr;
            return json("remote-addr", addr == null ? "" : addr);
        }
        String id = idFromApiUrl(url);
        if (id == null) throw new IllegalArgumentException("Not a gif lookup");
        return api.gif(id);
    }

    /** The lowercased ID in an API lookup URL, {@code https://api.redgifs.com/v2/gifs/<id>?user-addr=…}, or null. */
    static String idFromApiUrl(String url) {
        if (url == null || !url.startsWith(RedgifsApi.GIF_URL)) return null;
        String rest = url.substring(RedgifsApi.GIF_URL.length());
        int end = rest.length();
        for (char stop : new char[] {'?', '/', '#'}) {
            int at = rest.indexOf(stop);
            if (at >= 0 && at < end) end = at;
        }
        return RedgifsGifs.id(rest.substring(0, end));
    }

    private static Http.Reply json(String name, String value) throws JSONException {
        return new Http.Reply(200, new JSONObject().put(name, value).toString().getBytes(StandardCharsets.UTF_8),
                Collections.singletonMap("Content-Type", "application/json"));
    }
}
