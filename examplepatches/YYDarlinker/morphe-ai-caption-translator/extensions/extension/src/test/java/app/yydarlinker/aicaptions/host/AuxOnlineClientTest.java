package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.host.AuxOnlineClient.*;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.Test;

import java.net.SocketTimeoutException;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class AuxOnlineClientTest {
    private final Task task = new Task("private-id", "en-US", "zh-Hant", "a & <x>");
    private long now;
    private final ArrayList<String> urls = new ArrayList<>();
    private static final Response EDGE = new Response(200,
            "[{\"translations\":[{\"to\":\"zh-Hant\",\"text\":\"<i>好&amp;</i>\"}]}]", 0);

    @Test public void googleWireAndSegments() throws Exception {
        try (var server = new MockWebServer()) {
            server.enqueue(new MockResponse().setBody("[[[\"<b>A</b>\"],[\" &amp; B\"]]]"));
            var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) -> {
                assertEquals("https://translate.googleapis.com/translate_a/single?client=gtx&dt=t"
                        + "&sl=en&tl=zh-TW&q=a+%26+%3Cx%3E", url);
                return AuxOnlineClient.send(server.url("/").toString(), body, timeout, call);
            });
            assertEquals("A & B", client.translate(task, new Call()));
            var request = server.takeRequest();
            assertEquals("GET", request.getMethod());
            assertNull(request.getHeader("Authorization"));
            assertNull(request.getHeader("Cookie"));
        }
    }

    @Test public void timeoutSharesBudgetWithEdgePost() {
        var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) -> {
            if (url.contains("googleapis")) {
                assertEquals(1600, timeout);
                now += 1600;
                throw new SocketTimeoutException();
            }
            assertEquals(2400, timeout);
            assertEquals("https://edge.microsoft.com/translate/translatetext"
                    + "?from=en&to=zh-Hant&isEnterpriseClient=false", url);
            assertEquals("[\"a &amp; &lt;x&gt;\"]", body);
            return EDGE;
        });
        assertEquals("好&", client.translate(task, new Call()));
    }

    @Test public void retryAfterRejectsInvalidValuesAndSaturatesWithoutOverflow() {
        for (String raw : new String[]{"", "-1", "+90", "1.5", "none", "999999999999x"})
            assertEquals(0, AuxOnlineClient.retrySeconds(raw));
        assertEquals(90, AuxOnlineClient.retrySeconds("0090"));
        assertEquals(300, AuxOnlineClient.retrySeconds("9999999999999999999999"));
        var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) -> {
            urls.add(url);
            return new Response(429, "", Integer.MAX_VALUE);
        });
        client.translate(task, new Call());
        now = 299999;
        client.translate(task, new Call());
        assertEquals(2, urls.size());
        now++;
        client.translate(task, new Call());
        assertEquals(4, urls.size());
    }

    @Test public void independentCooldowns() {
        var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) -> {
            urls.add(url);
            if (url.contains("googleapis")) return new Response(429, "", 90);
            return now == 0 ? new Response(503, "", 0) : EDGE;
        });
        assertEquals("", client.translate(task, new Call()));
        now = 4999;
        assertEquals("", client.translate(task, new Call()));
        assertEquals(2, urls.size());
        now = 89999;
        assertEquals("好&", client.translate(task, new Call()));
        assertEquals(3, urls.size());
        now++;
        assertEquals("好&", client.translate(task, new Call()));
        assertEquals(5, urls.size());
    }

    @Test public void rejectMalformedCancelledAndLateResponses() {
        for (String bad : new String[]{"[]", "null", "[[[null]]]", "[[[42]]]", "<html>", "[[[\"\"]]]"}) {
            var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) ->
                    new Response(200, bad, 0));
            assertEquals("", client.translate(task, new Call()));
        }
        for (boolean cancel : new boolean[]{true, false}) {
            urls.clear();
            var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) -> {
                urls.add(url);
                if (cancel) call.cancel();
                else now += 4001;
                return new Response(200, "[[[\"lost\"]]]", 0);
            });
            assertEquals("", client.translate(task, new Call()));
            assertEquals(1, urls.size());
        }
    }

    @Test public void languageVariants() {
        for (String tag : new String[]{"zh_TW", "zh-Hant", "zh-MO", "zh-HK"})
            assertEquals("zh-Hant", AuxOnlineClient.code(tag, true));
        for (String tag : new String[]{"zh-CN", "zh-Hans-HK", "zh-SG"})
            assertEquals("zh-CN", AuxOnlineClient.code(tag, false));
        assertEquals("pt-PT", AuxOnlineClient.code("pt-PT", true));
        assertEquals("es", AuxOnlineClient.code("es-419", false));
        assertEquals("he", AuxOnlineClient.code("iw", true));
    }

    @Test public void globalCookieHandlerNeverReadAndRedirectNeverFollowed() throws Exception {
        var original = java.net.CookieHandler.getDefault();
        var reads = new java.util.concurrent.atomic.AtomicInteger();
        try (var server = new MockWebServer()) {
            java.net.CookieHandler.setDefault(new java.net.CookieManager() {
                @Override public java.util.Map<String, java.util.List<String>> get(java.net.URI uri,
                        java.util.Map<String, java.util.List<String>> headers) {
                    reads.incrementAndGet();
                    return java.util.Map.of("Cookie", java.util.List.of("SID=private"));
                }
            });
            server.enqueue(new MockResponse().setResponseCode(302)
                    .setHeader("Location", server.url("/unexpected")).setHeader("Set-Cookie", "SID=private"));
            server.enqueue(new MockResponse().setBody(EDGE.body()));
            var events = new ArrayList<Event>();
            var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) ->
                    AuxOnlineClient.send(server.url("/").toString(), body, timeout, call));
            assertEquals("好&", client.translate(task, new Call(events::add)));
            assertEquals(302, events.get(0).status());
            assertEquals(0, reads.get());
            assertEquals(2, server.getRequestCount());
            for (String method : java.util.List.of("GET", "POST")) {
                var request = server.takeRequest();
                assertEquals(method, request.getMethod());
                assertEquals("application/json", request.getHeader("Accept"));
                assertNull(request.getHeader("Cookie"));
                assertNull(request.getHeader("Authorization"));
            }
        } finally {
            java.net.CookieHandler.setDefault(original);
        }
    }

    @Test public void wrongEdgeLanguageIsRejectedAndDiagnosticsAreRedacted() {
        var events = new ArrayList<Event>();
        var client = new AuxOnlineClient(() -> now, (url, body, timeout, call) ->
                body == null ? new Response(429, "", 0)
                        : new Response(200, EDGE.body().replace("zh-Hant", "zh-Hans"), 0));
        assertEquals("", client.translate(task, new Call(events::add)));
        assertEquals(java.util.List.of(new Event("google", "http", 429, 0),
                new Event("edge", "parse", 200, 0)), events);
    }
}
