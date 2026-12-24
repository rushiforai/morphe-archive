// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.redgifs.api;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import java.io.IOException;
import java.util.Map;

/** Redgifs' API over HTTPS on the calling thread, sent only the headers {@link RedgifsApi} gives. */
public final class RedgifsClient implements RedgifsApi.Transport {
    static final int MAX_RESPONSE_BYTES = 1024 * 1024;

    private final Http.Transport transport;
    private final int timeoutMs;

    /** {@code timeoutMs} applies to the connection and to each read. */
    public RedgifsClient(Http.Transport transport, int timeoutMs) {
        this.transport = transport;
        this.timeoutMs = timeoutMs;
    }

    /** Too large a body is Redgifs' answer, not a lost connection, so it isn't IOException. */
    @Override
    public Http.Reply get(String url, Map<String, String> headers, boolean followRedirects) throws IOException {
        if (!url.startsWith(RedgifsApi.API + "/")) throw new IllegalArgumentException("Not Redgifs' API: " + url);
        return Http.answer(transport, "GET", url, headers, followRedirects, timeoutMs, MAX_RESPONSE_BYTES);
    }
}
