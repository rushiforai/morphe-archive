// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

/**
 * Redgifs' API with temporary tokens, sent the system's User-Agent: the one the token is bound to, never the one the
 * apps send to Reddit. Each edition supplies the HTTP transport.
 */
public final class RedgifsApi {
    public static final String HOST = "api.redgifs.com";
    public static final String API = "https://" + HOST;
    public static final String TOKEN_URL = API + "/v2/auth/temporary";
    public static final String GIF_URL = API + "/v2/gifs/";

    /** One GET on the calling thread; a fake in tests. */
    public interface Transport {
        /** The reply, whatever its status; a redirect not followed is the reply. Throws only when there is none. */
        Http.Reply get(String url, Map<String, String> headers, boolean followRedirects) throws IOException;
    }

    private final Transport transport;
    private final RedgifsTokens.Tokens tokens;

    public RedgifsApi(Transport transport) {
        this.transport = transport;
        this.tokens = new RedgifsTokens.Tokens(this::issue);
    }

    /** The session for a lookup whose previous try ended with {@code previousStatus}, 0 for none. */
    public RedgifsTokens.Session session(int previousStatus) throws Exception {
        return tokens.get(previousStatus, System.currentTimeMillis());
    }

    /**
     * Redgifs' reply for one gif, {@code {"gif":{…}}}, whatever its status. A token Redgifs rejects (401) is renewed
     * once. {@code id} must be a lowercase ID ({@link RedgifsGifs#id}).
     */
    public Http.Reply gif(String id) throws Exception {
        if (id == null || !id.equals(RedgifsGifs.id(id))) throw new IllegalArgumentException("Not a Redgifs ID: " + id);
        String sent = session(0).token;
        Http.Reply reply = transport.get(GIF_URL + id, headers(sent), true);
        // A token is bound to the address it was issued to, and may have been revoked early. Lookups running at once
        // share one renewal.
        if (reply.status == 401) {
            String renewed = tokens.get(401, sent, System.currentTimeMillis()).token;
            reply = transport.get(GIF_URL + id, headers(renewed), true);
        }
        return reply;
    }

    private RedgifsTokens.Session issue() throws Exception {
        // Not followed: a redirect would take the token request elsewhere.
        Http.Reply reply = transport.get(TOKEN_URL, headers(null), false);
        if (reply.status != 200) throw new IllegalStateException("Redgifs token request returned " + reply.status);
        return RedgifsTokens.session(reply.body);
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
