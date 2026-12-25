// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

/**
 * Redgifs' API with temporary tokens, sent the system's User-Agent: the one the token is bound to, never the one the
 * apps send to Reddit.
 */
public final class RedgifsApi {
    public static final String HOST = "api.redgifs.com";
    public static final String API = "https://" + HOST;
    public static final String TOKEN_URL = API + "/v2/auth/temporary";
    public static final String GIF_URL = API + "/v2/gifs/";

    private static final int MAX_RESPONSE_BYTES = 1024 * 1024;

    private final Http.Transport transport;
    private final int timeoutMs;
    private final RedgifsTokens.Tokens tokens;

    /** {@code timeoutMs} applies to the connection and to each read. */
    public RedgifsApi(Http.Transport transport, int timeoutMs) {
        this.transport = transport;
        this.timeoutMs = timeoutMs;
        this.tokens = new RedgifsTokens.Tokens(this::issue);
    }

    /** The session for a lookup, after Redgifs {@code rejected} the token of its previous try, or null for none. */
    public RedgifsTokens.Session session(String rejected) throws Exception {
        return tokens.get(rejected, System.currentTimeMillis());
    }

    /**
     * Redgifs' reply for one gif, {@code {"gif":{…}}}, whatever its status. A token Redgifs rejects (401) is renewed
     * once. {@code id} must be a lowercase ID ({@link RedgifsGifs#id}).
     */
    public Http.Reply gif(String id) throws Exception {
        if (id == null || !id.equals(RedgifsGifs.id(id))) throw new IllegalArgumentException("Not a Redgifs ID: " + id);
        String sent = session(null).token;
        Http.Reply reply = get(GIF_URL + id, headers(sent), true);
        // A token is bound to the address it was issued to, and may have been revoked early. Lookups running at once
        // share one renewal.
        if (reply.status == 401) {
            String renewed = session(sent).token;
            reply = get(GIF_URL + id, headers(renewed), true);
        }
        return reply;
    }

    private RedgifsTokens.Session issue() throws Exception {
        // Not followed: a redirect would take the token request elsewhere.
        Http.Reply reply = get(TOKEN_URL, headers(null), false);
        if (reply.status != 200) throw new IllegalStateException("Redgifs token request returned " + reply.status);
        return RedgifsTokens.session(reply.body);
    }

    /** One GET of Redgifs' API. Too large a body is Redgifs' answer, not a lost connection ({@link Http#answer}). */
    private Http.Reply get(String url, Map<String, String> headers, boolean followRedirects) throws IOException {
        return Http.answer(transport, "GET", url, headers, followRedirects, timeoutMs, MAX_RESPONSE_BYTES);
    }

    /** The headers of a request to Redgifs' API, with the token when there is one. */
    public static Map<String, String> headers(String token) {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        headers.put("User-Agent", Http.systemUserAgent());
        if (token != null) headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    /**
     * The pins rif adds for {@code host}: none for api.redgifs.com, which rif pinned to keys Redgifs no longer uses,
     * so it is checked against the system's CAs like every other unpinned host. Other hosts keep theirs.
     */
    public static String[] pins(String host, String[] pins) {
        return HOST.equals(host) ? new String[0] : pins;
    }
}
