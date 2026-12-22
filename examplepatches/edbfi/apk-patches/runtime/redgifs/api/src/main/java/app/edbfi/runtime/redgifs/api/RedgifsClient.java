// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.redgifs.api;

import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.runtime.net.http.Http;
import java.io.IOException;
import java.util.Map;

/**
 * Redgifs' API over HTTPS on the calling thread, outside the apps' own clients: no certificate pins, no cache, no
 * cookies, and only the headers {@link RedgifsApi} gives.
 */
public final class RedgifsClient implements RedgifsApi.Transport {
    static final int MAX_RESPONSE_BYTES = 1024 * 1024;

    private final int timeoutMs;

    /** {@code timeoutMs} applies to the connection and to each read. */
    public RedgifsClient(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    /** Too large a body is Redgifs' answer, not a lost connection, so it isn't IOException. */
    @Override
    public RedgifsApi.Reply get(String url, Map<String, String> headers, boolean followRedirects) throws IOException {
        if (!url.startsWith(RedgifsApi.API + "/")) throw new IllegalArgumentException("Not Redgifs' API: " + url);
        Http.Reply reply = Http.answer("GET", url, headers, null, followRedirects, timeoutMs, MAX_RESPONSE_BYTES);
        return new RedgifsApi.Reply(reply.status, reply.body, reply.headers);
    }
}
