package app.yydarlinker.aicaptions;

import static app.yydarlinker.aicaptions.TranslationPlaybackFixture.response;
import static org.junit.Assert.*;

import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class ProviderNegotiationTest {
    private static final String TEXT = "这是字幕测试。";
    private static final CaptionLanguageContext LANGUAGE = CaptionLanguageContext.explicit("en", "zh-Hans");
    private MockWebServer server;
    private ProxySelector previousProxy;
    private final List<JSONObject> requests = new CopyOnWriteArrayList<>();
    private final List<Throwable> fixtureErrors = new CopyOnWriteArrayList<>();
    private volatile Reply reply = (n, payload) -> success(payload);
    private final AtomicInteger received = new AtomicInteger();

    interface Reply {
        MockResponse answer(int attempt, JSONObject payload) throws Exception;
    }

    @Before public void start() throws Exception {
        RebuildApi.reset();
        server = new MockWebServer();
        server.start();
        // Even requests with an official provider hostname terminate at this loopback server.
        previousProxy = ProxySelector.getDefault();
        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(server.getHostName(), server.getPort()));
        ProxySelector.setDefault(new ProxySelector() {
            public List<Proxy> select(URI uri) {
                return List.of(uri.getPort() == server.getPort() ? Proxy.NO_PROXY : proxy);
            }
            public void connectFailed(URI uri, SocketAddress address, IOException error) {}
        });
        server.setDispatcher(new Dispatcher() {
            @Override public MockResponse dispatch(RecordedRequest request) throws InterruptedException {
                try {
                    assertEquals("POST", request.getMethod());
                    JSONObject body = new JSONObject(request.getBody().readUtf8());
                    JSONObject payload = new JSONObject(body.getJSONArray("messages")
                            .getJSONObject(1).getString("content"));
                    requests.add(body);
                    return reply.answer(received.incrementAndGet(), payload);
                } catch (InterruptedException stop) {
                    throw stop;
                } catch (Exception | AssertionError error) {
                    fixtureErrors.add(error);
                    return new MockResponse().setResponseCode(500);
                }
            }
        });
    }

    @After public void stop() throws Exception {
        ProxySelector.setDefault(previousProxy);
        RebuildStream.fixtureHost = "";
        RebuildApi.reset();
        server.shutdown();
        if (!fixtureErrors.isEmpty()) throw new AssertionError("Loopback fixture failed", fixtureErrors.get(0));
    }

    private static TranslationSettings config(String url, String model, String key) {
        return new TranslationSettings(true, url, model, "faithful", key, "stored_custom");
    }

    private TranslationSettings local(String model) {
        return config(server.url("/v1").toString(), model, "fixture-key");
    }

    private static RebuildProtocol.Plan play(TranslationSettings config, CaptionApiClient.RequestControl control)
            throws Exception {
        var word = new RebuildSource.Word("Hello.", 0, 1500, 0, RebuildSource.Precision.NATIVE);
        var source = new RebuildSource(List.of(word));
        var block = RebuildPlanner.plan(source, LANGUAGE).get(0);
        return RebuildApi.translate(source, block, config, "zh-Hans", control, true, "", LANGUAGE);
    }

    private static MockResponse reject(String field, String code, String message) throws Exception {
        return new MockResponse().setResponseCode(422).setBody(new JSONObject().put("error",
                new JSONObject().put("param", field).put("code", code).put("message", message)).toString());
    }

    private static MockResponse complete(JSONObject message, String finish, JSONObject usage) throws Exception {
        JSONObject root = new JSONObject().put("choices", new JSONArray().put(
                new JSONObject().put("message", message).put("finish_reason", finish)));
        if (usage != null) root.put("usage", usage);
        return new MockResponse().setBody(root.toString());
    }

    private static MockResponse success(JSONObject payload) throws Exception {
        return complete(new JSONObject().put("content", response(payload, TEXT).toString()), "stop", null);
    }

    private static JSONObject usage(int tokens) throws Exception {
        return new JSONObject().put("completion_tokens_details", new JSONObject().put("reasoning_tokens", tokens));
    }

    @Test public void formatFallbackPreservesThinkingInTheRetryAndLaterBlocks() throws Exception {
        String[][] hosts = {
            {"coding.dashscope.aliyuncs.com", "qwen3.8-flash", "enable_thinking", "false"},
            {"api.deepseek.com", "deepseek-flash", "thinking", "{\"type\":\"disabled\"}"},
            {"api.openai.com", "gpt-5.2", "reasoning_effort", "none"}
        };
        for (String[] entry : hosts) {
            int offset = received.get();
            reply = (n, p) -> n == offset + 1 ? reject("response_format", "unsupported_parameter", "unsupported")
                    : success(p);
            var cfg = config("http://" + entry[0], entry[1], "fixture-key");
            play(cfg, null);
            play(cfg, null);
            assertEquals(offset + 3, received.get());
            for (int i = offset; i < offset + 3; i++) {
                assertEquals(entry[3], requests.get(i).get(entry[2]).toString());
                assertEquals(!entry[0].equals("api.openai.com"), requests.get(i).getBoolean("stream"));
            }
            if (entry[1].startsWith("qwen")) {
                assertEquals("json_schema", requests.get(offset).getJSONObject("response_format").getString("type"));
                assertEquals("json_object", requests.get(offset + 2).getJSONObject("response_format").getString("type"));
                assertEquals(0, requests.get(offset + 2).getInt("presence_penalty"));
            } else {
                assertFalse(requests.get(offset + 1).has("response_format"));
                assertFalse(requests.get(offset + 2).has("response_format"));
            }
        }
    }

    @Test public void multipleParameterRejectionsKeepSseAndAreRetriedTogether() throws Exception {
        var cfg = config("http://api.deepseek.com", "deepseek-flash", "fixture-key");
        reply = (n, payload) -> n == 1 ? new MockResponse().setResponseCode(400).setBody(
                "{\"errors\":[{\"param\":\"thinking\",\"code\":\"unknown_parameter\"},"
                        + "{\"param\":\"response_format\",\"code\":\"unsupported_value\"}]}")
                : stream(TranslationReplyContractTest.sse(response(payload, TEXT).toString(), true));
        play(cfg, null);
        play(cfg, null);
        assertEquals(3, requests.size());
        assertTrue(requests.get(0).has("thinking"));
        for (JSONObject body : requests.subList(1, 3)) {
            assertTrue(body.getBoolean("stream"));
            assertFalse(body.has("thinking"));
            assertFalse(body.has("response_format"));
        }
    }

    @Test public void aRequestNeverSendsAThirdRetryOrReversesItsBudgetFieldTwice() throws Exception {
        var cfg = config("http://api.openai.com", "gpt-5", "fixture-key");
        reply = (n, p) -> switch (n) {
            case 1 -> reject("reasoning_effort", "unsupported_value", "Only supports low");
            case 2 -> reject("max_completion_tokens", "unsupported_parameter", "");
            default -> reject("max_tokens", "unsupported_parameter", "");
        };
        assertThrows(RebuildApi.Failure.class, () -> play(cfg, null));
        assertEquals(3, received.get());
        assertEquals("minimal", requests.get(0).getString("reasoning_effort"));
        assertEquals("low", requests.get(2).getString("reasoning_effort"));
        assertTrue(requests.get(2).has("max_tokens"));
        assertFalse(requests.get(2).has("max_completion_tokens"));
    }

    @Test public void cancellationAfterAnAdmittedPostPreventsNegotiationFromSendingAgain() throws Exception {
        var cfg = local("qwen");
        reply = (n, p) -> reject("reasoning_effort", "unknown_parameter", "");
        AtomicInteger admission = new AtomicInteger();
        var control = new CaptionApiClient.RequestControl() {
            public boolean isCancelled() { return false; }
            public boolean tryBeginAttempt() { return admission.incrementAndGet() == 1; }
            public void onConnection(HttpURLConnection connection) {}
        };
        assertThrows(InterruptedException.class, () -> play(cfg, control));
        assertEquals(2, admission.get());
        assertEquals(1, received.get());
    }

    @Test public void concurrentColdRequestsShareOnlyTheValidatedStrategy() throws Exception {
        var cfg = local("qwen");
        var release = new CountDownLatch(1);
        var started = new CountDownLatch(4);
        var pool = Executors.newFixedThreadPool(4);
        reply = (n, p) -> {
            if (n == 1) {
                assertTrue(release.await(5, TimeUnit.SECONDS));
                return new MockResponse().setResponseCode(400).setBody("Bad request");
            }
            return success(p);
        };
        try {
            var futures = new java.util.ArrayList<java.util.concurrent.Future<RebuildProtocol.Plan>>();
            for (int i = 0; i < 4; i++) futures.add(pool.submit(() -> {
                started.countDown();
                return play(cfg, null);
            }));
            assertTrue(started.await(5, TimeUnit.SECONDS));
            assertNotNull(server.takeRequest(5, TimeUnit.SECONDS));
            assertNull("A waiter also posted a cold request", server.takeRequest(300, TimeUnit.MILLISECONDS));
            release.countDown();
            for (var future : futures) assertFalse(future.get(5, TimeUnit.SECONDS).events.isEmpty());
            assertEquals(5, requests.size());
            assertEquals("none", requests.get(0).getString("reasoning_effort"));
            for (JSONObject request : requests.subList(1, 5)) assertFalse(request.getBoolean("enable_thinking"));
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test public void unknownGatewayStartsForcedModelsLowAndReusesTheAcceptedEffort() throws Exception {
        var gemini = local("gemini-3-flash");
        reply = (n, p) -> n == 1 ? reject("reasoning_effort", "unsupported_value", "Only supports low") : success(p);
        play(gemini, null);
        play(gemini, null);
        play(local("o3"), null);
        play(local("gpt-6"), null);
        assertEquals(5, received.get());
        assertEquals("minimal", requests.get(0).getString("reasoning_effort"));
        for (JSONObject request : requests.subList(1, 5)) {
            assertEquals("low", request.getString("reasoning_effort"));
            assertFalse(request.has("max_completion_tokens"));
        }
    }

    @Test public void unknownGatewayUsesTheSuggestedMinimalValueAfterA400() throws Exception {
        var cfg = local("other");
        reply = (n, p) -> n == 1
                ? reject("reasoning_effort", "unsupported_value", "Minimum effort: minimal.").setResponseCode(400)
                : success(p);
        play(cfg, null);
        assertEquals(2, received.get());
        assertEquals("none", requests.get(0).getString("reasoning_effort"));
        assertEquals("minimal", requests.get(1).getString("reasoning_effort"));
    }

    @Test public void prefixedModelsUseTheirNativeDialectAfterEffortRejection() throws Exception {
        String qwen = "[jp]qwen3.7-flash";
        String hunyuan = "provider/cn_Hunyuan-t1";
        reply = (n, p) -> switch (n) {
            case 1, 2 -> reject("reasoning_effort", "unsupported_value", "");
            case 4 -> reject("reasoning_effort", "unsupported_parameter", "");
            default -> success(p);
        };
        play(local(qwen), null);
        play(local(hunyuan), null);
        assertEquals(5, received.get());
        assertEquals("none", requests.get(0).getString("reasoning_effort"));
        assertEquals("low", requests.get(1).getString("reasoning_effort"));
        assertEquals("none", requests.get(3).getString("reasoning_effort"));
        assertFalse(requests.get(2).getBoolean("enable_thinking"));
        assertFalse(requests.get(4).getBoolean("enable_thinking"));
        assertFalse(requests.get(2).has("reasoning_effort"));
        assertFalse(requests.get(4).has("reasoning_effort"));
        for (int i = 0; i < requests.size(); i++) {
            assertEquals(i < 3 ? qwen : hunyuan, requests.get(i).getString("model"));
        }
    }

    @Test public void successfulPlaybackDefersTheSilentIgnoreProbeToTheNextBlock() throws Exception {
        var cfg = local("prefix/[jp]Qwen3");
        reply = (n, p) -> n == 1 ? reasoning(p, "stop") : success(p);
        assertEquals(TEXT, play(cfg, null).events.get(0).text);
        assertEquals(1, received.get());
        assertEquals("prefix/[jp]Qwen3", requests.get(0).getString("model"));
        play(cfg, null);
        assertFalse(requests.get(1).getBoolean("enable_thinking"));
    }

    @Test public void testApiRevalidatesOnlyItsKeyAndReportsTheFinalObservation() throws Exception {
        var a = local("qwen-a");
        var b = local("qwen-b");
        reply = (n, p) -> switch (n) {
            case 1 -> reject("response_format", "unsupported_parameter", "");
            case 3, 5, 6, 7 -> reasoning(p, "stop");
            case 8 -> new MockResponse().setResponseCode(503);
            default -> success(p);
        };
        play(b, null);
        var cleared = RebuildApi.test(a);
        assertEquals(TEXT, cleared.translation());
        assertFalse(cleared.reasoningObserved());
        assertTrue(RebuildApi.test(a).reasoningObserved());
        var fallback = RebuildApi.test(a);
        assertTrue(fallback.reasoningObserved());
        assertEquals(TEXT, fallback.translation());
        play(b, null);
        assertFalse(requests.get(8).has("response_format"));
        for (int i : new int[]{2, 4, 6}) assertEquals("none", requests.get(i).getString("reasoning_effort"));
        for (int i : new int[]{3, 5, 7}) assertFalse(requests.get(i).getBoolean("enable_thinking"));
    }

    @Test public void failedParseDoesNotCommitRejectionEvidence() throws Exception {
        var cfg = local("qwen");
        reply = (n, p) -> switch (n) {
            case 1 -> reject("response_format", "unsupported_parameter", "");
            case 2 -> complete(new JSONObject().put("content", "invalid"), "stop", null);
            default -> success(p);
        };
        assertThrows(RebuildProtocol.Invalid.class, () -> play(cfg, null));
        play(cfg, null);
        assertFalse(requests.get(1).has("response_format"));
        assertTrue(requests.get(2).has("response_format"));
    }

    @Test public void explicitRetestCanRecoverOnlyItsOwnBlockedConfiguration() throws Exception {
        var a = local("qwen-a");
        var b = local("qwen-b");
        reply = (n, p) -> n <= 2 ? new MockResponse().setResponseCode(401) : success(p);
        assertThrows(RebuildApi.Failure.class, () -> play(a, null));
        assertThrows(RebuildApi.Failure.class, () -> play(b, null));
        assertThrows(RebuildApi.Failure.class, () -> play(a, null));
        assertEquals(2, received.get());
        assertFalse(RebuildApi.test(a).reasoningObserved());
        play(a, null);
        assertThrows(RebuildApi.Failure.class, () -> play(b, null));
        assertEquals(4, received.get());
    }

    @Test public void capabilityIdentityKeepsTheResolvedQueryModelCaseAndKey() throws Exception {
        String base = server.url("/v1").toString();
        var cfg = config(base + "?route=one", "Qwen", "key-one");
        reply = (n, p) -> n == 1 ? reject("response_format", "unsupported_parameter", "") : success(p);
        play(cfg, null);
        play(config(base + "/chat/completions?route=one", "Qwen", "key-one"), null);
        play(config(base + "?route=two", "Qwen", "key-one"), null);
        play(config(base + "?route=one", "qwen", "key-one"), null);
        play(config(base + "?route=one", "Qwen", "key-two"), null);
        assertEquals(6, received.get());
        assertFalse(requests.get(2).has("response_format"));
        for (JSONObject request : requests.subList(3, 6)) assertTrue(request.has("response_format"));
    }

    @Test public void delayedPlaybackCannotOverwriteTheRevalidatedStrategy() throws Exception {
        var cfg = local("qwen");
        var held = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var pool = Executors.newSingleThreadExecutor();
        reply = (n, p) -> {
            if (n == 2) {
                held.countDown();
                assertTrue(release.await(5, TimeUnit.SECONDS));
                return reasoning(p, "stop");
            }
            if (n == 3) return reject("response_format", "unsupported_parameter", "");
            return success(p);
        };
        try {
            play(cfg, null);
            var old = pool.submit(() -> play(cfg, null));
            assertTrue(held.await(5, TimeUnit.SECONDS));
            assertFalse(RebuildApi.test(cfg).reasoningObserved());
            release.countDown();
            old.get(5, TimeUnit.SECONDS);
            play(cfg, null);
            assertEquals(5, received.get());
            assertFalse(requests.get(4).has("response_format"));
            assertEquals("none", requests.get(4).getString("reasoning_effort"));
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test public void usageOnlyTailWithoutNewlineTriggersOneElevatedRetryAndKeepsIt() throws Exception {
        var cfg = local("gpt-4o");
        RebuildStream.fixtureHost = ProviderEndpoint.host(cfg.baseUrl);
        reply = (n, p) -> n == 1 ? stream("data: " + new JSONObject().put("choices", new JSONArray().put(
                new JSONObject().put("delta", new JSONObject().put("content", "["))
                        .put("finish_reason", "length"))) + "\n\ndata: "
                + new JSONObject().put("choices", new JSONArray()).put("usage", usage(30)))
                : stream(TranslationReplyContractTest.sse(response(p, TEXT).toString(), true));
        play(cfg, null);
        play(cfg, null);
        assertEquals(3, received.get());
        assertEquals(1000, requests.get(0).getInt("max_tokens"));
        assertEquals(4096, requests.get(1).getInt("max_tokens"));
        assertEquals(4096, requests.get(2).getInt("max_tokens"));
    }

    @Test public void lengthWithoutReasoningRetainsItsExistingClassification() throws Exception {
        reply = (n, p) -> complete(new JSONObject().put("content", "["), "length", usage(0));
        var error = assertThrows(RebuildProtocol.Invalid.class, () -> play(local("qwen"), null));
        assertEquals("output_truncated", error.code);
        assertEquals(1, received.get());
    }

    @Test public void unclosedReasoningHasItsOwnFailureUnlessTheProviderReportsLength() throws Exception {
        reply = (n, p) -> complete(new JSONObject()
                .put("content", "<think>" + response(p, TEXT)), n == 1 ? "stop" : "length", null);
        var cfg = local("gpt-4o");
        assertEquals("unclosed_thinking_block",
                assertThrows(RebuildProtocol.Invalid.class, () -> play(cfg, null)).code);
        assertEquals("output_truncated",
                assertThrows(RebuildProtocol.Invalid.class, () -> play(cfg, null)).code);
        assertEquals(3, received.get());
        assertEquals(4096, requests.get(2).getInt("max_tokens"));
    }

    private static MockResponse reasoning(JSONObject payload, String finish) throws Exception {
        return complete(new JSONObject().put("content", new JSONArray()
                .put(new JSONObject().put("type", "reasoning").put("text", "internal"))
                .put(new JSONObject().put("type", "text").put("text", response(payload, TEXT).toString()))),
                finish, null);
    }

    private static MockResponse stream(String sse) {
        return new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(sse);
    }
}
