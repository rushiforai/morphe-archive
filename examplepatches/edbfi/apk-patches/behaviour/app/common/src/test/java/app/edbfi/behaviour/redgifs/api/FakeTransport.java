// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import app.edbfi.behaviour.net.http.Http;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/** Answers each request with the next queued reply, and records what was asked. */
final class FakeTransport implements Http.Transport {
    static final class Sent {
        final String method;
        final String url;
        final Map<String, String> headers;
        final boolean followRedirects;
        final int timeoutMs;

        Sent(String method, String url, Map<String, String> headers, boolean followRedirects, int timeoutMs) {
            this.method = method;
            this.url = url;
            this.headers = headers;
            this.followRedirects = followRedirects;
            this.timeoutMs = timeoutMs;
        }
    }

    final Deque<Object> replies = new ArrayDeque<>();
    final List<Sent> sent = new ArrayList<>();

    FakeTransport reply(int status, String body) {
        replies.add(new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8),
                Collections.singletonMap("Cache-Control", "max-age=60")));
        return this;
    }

    FakeTransport fail(IOException error) {
        replies.add(error);
        return this;
    }

    FakeTransport token(String token) {
        return reply(200, "{\"token\":\"" + token + "\",\"addr\":\"203.0.113.7\"}");
    }

    @Override
    public Http.Reply send(String method, String url, Map<String, String> headers, byte[] body, boolean followRedirects,
            int timeoutMs, int maxBytes) throws IOException {
        sent.add(new Sent(method, url, headers, followRedirects, timeoutMs));
        Object next = replies.poll();
        if (next == null) throw new AssertionError("Unexpected request: " + url);
        if (next instanceof IOException) throw (IOException) next;
        Http.Reply reply = (Http.Reply) next;
        Http.read(new ByteArrayInputStream(reply.body), maxBytes);
        return reply;
    }
}
