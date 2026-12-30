package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class GoogleProviderTest {
    @Before
    public void resetPreferredHostBefore() {
        GoogleProvider.resetPreferredHostForTest();
    }

    @After
    public void resetPreferredHostAfter() {
        GoogleProvider.resetPreferredHostForTest();
    }

    @Test
    public void translationHttpPostFormPairsEncodesRepeatedKeysAndRedactsApiKey() throws Exception {
        AtomicReference<String> seenRequestLine = new AtomicReference<>();
        AtomicReference<String> seenContentType = new AtomicReference<>();
        AtomicReference<String> seenBody = new AtomicReference<>();

        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            server.setSoTimeout(5_000);
            AtomicReference<Throwable> serverFailure = new AtomicReference<>();
            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(5_000);
                    BufferedInputStream in = new BufferedInputStream(client.getInputStream());
                    Map<String, String> req = readHttpRequest(in);
                    seenRequestLine.set(req.get(":request-line"));
                    seenContentType.set(req.get("content-type"));
                    seenBody.set(req.get(":body"));
                    byte[] responseBytes = "[[\"Hello\",\"zh-CN\"],[\"Good\",\"ja\"]]".getBytes(StandardCharsets.UTF_8);
                    OutputStream out = client.getOutputStream();
                    String headers = "HTTP/1.1 200 OK\r\n"
                            + "Content-Length: " + responseBytes.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    out.write(headers.getBytes(StandardCharsets.US_ASCII));
                    out.write(responseBytes);
                    out.flush();
                } catch (Throwable error) {
                    serverFailure.set(error);
                }
            }, "test-post-form-pairs");
            serverThread.setDaemon(true);
            serverThread.start();

            List<Map.Entry<String, String>> pairs = Arrays.asList(
                    new AbstractMap.SimpleImmutableEntry<>("q", "你好"),
                    new AbstractMap.SimpleImmutableEntry<>("q", "こんにちは"),
                    new AbstractMap.SimpleImmutableEntry<>("q", "a&b=c")
            );
            String body = TranslationHttp.postFormPairs(
                    "http://127.0.0.1:" + server.getLocalPort() + "/translate_a/t?client=dict-chrome-ex",
                    Collections.singletonMap("Accept", "application/json, */*"),
                    pairs
            );
            serverThread.join(5_000);
            assertNull(serverFailure.get());
            assertEquals("[[\"Hello\",\"zh-CN\"],[\"Good\",\"ja\"]]", body);
            assertTrue(seenRequestLine.get().startsWith("POST /translate_a/t?client=dict-chrome-ex "));
            assertTrue(seenContentType.get().contains("application/x-www-form-urlencoded"));
            assertEquals(
                    "q=%E4%BD%A0%E5%A5%BD&q=%E3%81%93%E3%82%93%E3%81%AB%E3%81%A1%E3%81%AF&q=a%26b%3Dc",
                    seenBody.get()
            );
        }

        // Verify api_key redaction on error responses for postFormPairs as well.
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            server.setSoTimeout(5_000);
            AtomicReference<Throwable> serverFailure = new AtomicReference<>();
            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(5_000);
                    BufferedInputStream in = new BufferedInputStream(client.getInputStream());
                    readHttpRequest(in);
                    byte[] errBytes = "invalid api_key secret-form-key-999".getBytes(StandardCharsets.UTF_8);
                    OutputStream out = client.getOutputStream();
                    String headers = "HTTP/1.1 403 Forbidden\r\n"
                            + "Content-Length: " + errBytes.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    out.write(headers.getBytes(StandardCharsets.US_ASCII));
                    out.write(errBytes);
                    out.flush();
                } catch (Throwable error) {
                    serverFailure.set(error);
                }
            }, "test-post-form-pairs-redact");
            serverThread.setDaemon(true);
            serverThread.start();

            TranslationHttp.HttpStatusException statusEx = assertThrows(
                    TranslationHttp.HttpStatusException.class,
                    () -> TranslationHttp.postFormPairs(
                            "http://127.0.0.1:" + server.getLocalPort() + "/err",
                            Collections.emptyMap(),
                            Arrays.asList(
                                    new AbstractMap.SimpleImmutableEntry<>("api_key", "secret-form-key-999"),
                                    new AbstractMap.SimpleImmutableEntry<>("q", "hi")
                            )
                    )
            );
            serverThread.join(5_000);
            assertNull(serverFailure.get());
            assertEquals(403, statusEx.statusCode);
            assertFalse(statusEx.getMessage().contains("secret-form-key-999"));
            assertTrue(statusEx.getMessage().contains("[redacted]"));
        }
    }

    @Test
    public void dictChromeExSingleQueryHandlesAutoNestedArrayAndExplicitFlatArray() throws Exception {
        List<String> requestedUrls = new ArrayList<>();
        List<Map<String, String>> requestedHeaders = new ArrayList<>();
        List<List<Map.Entry<String, String>>> requestedForms = new ArrayList<>();

        GoogleProvider provider = new GoogleProvider((url, headers, formFields) -> {
            requestedUrls.add(url);
            requestedHeaders.add(headers);
            requestedForms.add(formFields);
            if (url.contains("sl=auto")) {
                return "[[\"Hello world\",\"zh-CN\"]]";
            }
            return "[\"Explicit result\"]";
        }, (url, headers, form) -> {
            throw new AssertionError("Legacy gtx executor should not be called");
        });

        TranslationResult autoResult = provider.translateText("你好世界", null, "en");
        assertEquals("Hello world", autoResult.text);
        assertEquals("zh-CN", autoResult.sourceLanguage);
        assertEquals(
                "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=auto&tl=en",
                requestedUrls.get(0)
        );
        assertTrue(requestedHeaders.get(0).get("User-Agent").contains("Pixel 9 Pro"));
        assertTrue(requestedHeaders.get(0).get("User-Agent").contains("Chrome/134.0.0.0"));
        assertEquals("application/json, */*", requestedHeaders.get(0).get("Accept"));
        assertEquals(1, requestedForms.get(0).size());
        assertEquals("q", requestedForms.get(0).get(0).getKey());
        assertEquals("你好世界", requestedForms.get(0).get(0).getValue());

        TranslationResult explicitResult = provider.translateText("你好世界", "zh-CN", "en");
        assertEquals("Explicit result", explicitResult.text);
        assertEquals("zh-CN", explicitResult.sourceLanguage);
        assertEquals(
                "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=zh-CN&tl=en",
                requestedUrls.get(1)
        );
    }

    @Test
    public void dictChromeExMultiQueryAlwaysForcesSlAutoAndTranslatesMixedScriptsInOneBatch() throws Exception {
        List<String> requestedUrls = new ArrayList<>();
        List<List<Map.Entry<String, String>>> requestedForms = new ArrayList<>();

        GoogleProvider provider = new GoogleProvider((url, headers, formFields) -> {
            requestedUrls.add(url);
            requestedForms.add(formFields);
            return "[[\"Hello\",\"zh-CN\"],[\"Good morning\",\"ja\"],[\"Welcome\",\"ar\"],[\"Goodbye\",\"es\"]]";
        }, (url, headers, form) -> {
            throw new AssertionError("Legacy gtx executor should not be called");
        });

        // Pass an explicit sourceHint ("zh-CN"): multi-q MUST override to sl=auto so Google never returns ["",""].
        List<TranslationResult> results = provider.translateBatch(
                Arrays.asList("你好", "おはようございます", "أهلا", "Adiós"),
                "zh-CN",
                "en"
        );

        assertEquals(1, requestedUrls.size());
        assertTrue(requestedUrls.get(0).contains("sl=auto"));
        assertFalse(requestedUrls.get(0).contains("sl=zh-CN"));
        assertTrue(requestedUrls.get(0).contains("tl=en"));

        List<Map.Entry<String, String>> sentPairs = requestedForms.get(0);
        assertEquals(4, sentPairs.size());
        for (Map.Entry<String, String> pair : sentPairs) {
            assertEquals("q", pair.getKey());
            assertFalse(pair.getValue().contains(GoogleProvider.BATCH_SENTINEL_PREFIX));
        }

        assertEquals(4, results.size());
        assertEquals("Hello", results.get(0).text);
        assertEquals("zh-CN", results.get(0).sourceLanguage);
        assertEquals("Good morning", results.get(1).text);
        assertEquals("ja", results.get(1).sourceLanguage);
        assertEquals("Welcome", results.get(2).text);
        assertEquals("ar", results.get(2).sourceLanguage);
        assertEquals("Goodbye", results.get(3).text);
        assertEquals("es", results.get(3).sourceLanguage);
    }

    @Test
    public void dictChromeExRejectsNullEmptyItemsAndMismatchedCounts() throws Exception {
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse("[\"\",\"\"]", 2, "auto"));
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse("[null]", 1, "zh-CN"));
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse("[\"\"]", 1, "zh-CN"));
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse(
                "[[\"Hello\",\"zh-CN\"],[\"\",\"ja\"]]", 2, "auto"));
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse(
                "[[\"Hello\",\"zh-CN\"],[null,\"ja\"]]", 2, "auto"));
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse(
                "[[\"Only one\",\"zh-CN\"]]", 2, "auto"));
        assertThrows(IOException.class, () -> GoogleProvider.parseDictResponse(
                "<html>blocked</html>", 1, "auto"));

        List<TranslationResult> singleNested = GoogleProvider.parseDictResponse("[[\"Bonjour\",\"auto\"]]", 1, "auto");
        assertEquals("Bonjour", singleNested.get(0).text);
        assertNull(singleNested.get(0).sourceLanguage);

        List<TranslationResult> singleFlat = GoogleProvider.parseDictResponse("[\"Hello\"]", 1, "zh-CN");
        assertEquals("Hello", singleFlat.get(0).text);
        assertEquals("zh-CN", singleFlat.get(0).sourceLanguage);
    }

    @Test
    public void dictChromeExBatchChunksAt12ItemsAnd2400CodePointsSkippingBlanksAndIsolatingOversized() throws Exception {
        assertEquals(12, GoogleProvider.DICT_MAX_BATCH_ITEMS);
        assertEquals(2_400, GoogleProvider.DICT_MAX_BATCH_CODE_POINTS);

        List<List<String>> sentBatches = new ArrayList<>();
        GoogleProvider provider = new GoogleProvider((url, headers, formFields) -> {
            List<String> qValues = new ArrayList<>(formFields.size());
            JSONArray out = new JSONArray();
            for (Map.Entry<String, String> pair : formFields) {
                qValues.add(pair.getValue());
                out.put(new JSONArray().put("TR:" + pair.getValue()).put("ja"));
            }
            sentBatches.add(qValues);
            return out.toString();
        }, (url, headers, form) -> {
            throw new AssertionError("Legacy gtx executor should not be called");
        });

        assertTrue(provider.translateBatch(Collections.emptyList(), null, "en").isEmpty());

        List<String> inputs = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            inputs.add("msg-" + i);
        }
        inputs.add("   ");
        inputs.add(null);
        String oversized = repeatChar('z', 2_500);
        inputs.add(oversized);
        inputs.add("tail-0");
        inputs.add("tail-1");

        List<TranslationResult> results = provider.translateBatch(inputs, null, "en");
        assertEquals(inputs.size(), results.size());
        // [msg-0..11] (12), [msg-12..13] (2), oversized split at 1500 -> [1500, 1000] (1, 1), [tail-0..1] (2).
        assertEquals(5, sentBatches.size());
        assertEquals(12, sentBatches.get(0).size());
        assertEquals(2, sentBatches.get(1).size());
        assertEquals(1, sentBatches.get(2).size());
        assertEquals(1, sentBatches.get(3).size());
        assertEquals(2, sentBatches.get(4).size());

        for (int i = 0; i < 14; i++) {
            assertEquals("TR:msg-" + i, results.get(i).text);
        }
        assertEquals("   ", results.get(14).text);
        assertEquals("", results.get(15).text);
        assertEquals("TR:" + repeatChar('z', 1_500) + "TR:" + repeatChar('z', 1_000), results.get(16).text);
        assertEquals("TR:tail-0", results.get(17).text);
        assertEquals("TR:tail-1", results.get(18).text);

        // Verify 2,400 code-point sub-batch cap splits [1500, 1500, 800] into [1500] and [1500, 800].
        sentBatches.clear();
        String cp1500a = repeatChar('a', 1_500);
        String cp1500b = repeatChar('b', 1_500);
        String cp800c = repeatChar('c', 800);
        List<TranslationResult> cpResults = provider.translateBatch(
                Arrays.asList(cp1500a, cp1500b, cp800c),
                null,
                "en"
        );
        assertEquals(2, sentBatches.size());
        assertEquals(1, sentBatches.get(0).size());
        assertEquals(2, sentBatches.get(1).size());
        assertEquals("TR:" + cp1500a, cpResults.get(0).text);
        assertEquals("TR:" + cp1500b, cpResults.get(1).text);
        assertEquals("TR:" + cp800c, cpResults.get(2).text);
    }

    @Test
    public void dictChromeExMultiHostFailoverSticksToPreferredHostIndex() throws Exception {
        assertEquals(0, GoogleProvider.preferredHostIndexForTest());
        List<String> triedUrls = new ArrayList<>();
        AtomicInteger dictCallCount = new AtomicInteger();
        AtomicInteger legacyCalls = new AtomicInteger();

        GoogleProvider provider = new GoogleProvider((url, headers, formFields) -> {
            triedUrls.add(url);
            int callNo = dictCallCount.incrementAndGet();
            if (url.startsWith(GoogleProvider.DICT_ENDPOINTS.get(0))) {
                throw new TranslationHttp.HttpStatusException(429, -1L, "clients5 rate limited");
            }
            if (callNo <= 3 && url.startsWith(GoogleProvider.DICT_ENDPOINTS.get(1))) {
                return "[[\"From host 1\",\"ja\"]]";
            }
            if (url.startsWith(GoogleProvider.DICT_ENDPOINTS.get(1))) {
                // Simulate empty-text failure on host 1 later -> fail over to host 2.
                return "[\"\"]";
            }
            return "[[\"From host 2\",\"ko\"]]";
        }, (url, headers, form) -> {
            legacyCalls.incrementAndGet();
            return "{}";
        });

        TranslationResult first = provider.translateText("テスト", null, "en");
        assertEquals("From host 1", first.text);
        assertEquals("ja", first.sourceLanguage);
        assertEquals(2, triedUrls.size());
        assertTrue(triedUrls.get(0).startsWith("https://clients5.google.com/translate_a/t?client=dict-chrome-ex"));
        assertTrue(triedUrls.get(1).startsWith("https://translate.googleapis.com/translate_a/t?client=dict-chrome-ex"));
        assertEquals(1, GoogleProvider.preferredHostIndexForTest());

        // Subsequent call starts directly at preferredHostIndex (1 = translate.googleapis.com).
        triedUrls.clear();
        TranslationResult second = provider.translateText("二度目", null, "en");
        assertEquals("From host 1", second.text);
        assertEquals(1, triedUrls.size());
        assertTrue(triedUrls.get(0).startsWith("https://translate.googleapis.com/translate_a/t?client=dict-chrome-ex"));

        // When host 1 returns empty text, failover rotates to host 2 (translate.google.com) and sticks to 2.
        triedUrls.clear();
        TranslationResult third = provider.translateText("안녕", null, "en");
        assertEquals("From host 2", third.text);
        assertEquals("ko", third.sourceLanguage);
        assertEquals(2, triedUrls.size());
        assertTrue(triedUrls.get(0).startsWith("https://translate.googleapis.com/translate_a/t?client=dict-chrome-ex"));
        assertTrue(triedUrls.get(1).startsWith("https://translate.google.com/translate_a/t?client=dict-chrome-ex"));
        assertEquals(2, GoogleProvider.preferredHostIndexForTest());
        assertEquals(0, legacyCalls.get());
    }

    @Test
    public void dictChromeExFallsBackToLegacyGtxWhenAllThreeHostsFail() throws Exception {
        List<String> dictUrls = new ArrayList<>();
        List<String> legacyUrls = new ArrayList<>();
        List<String> legacyQueries = new ArrayList<>();

        GoogleProvider provider = new GoogleProvider((url, headers, formFields) -> {
            dictUrls.add(url);
            if (url.startsWith(GoogleProvider.DICT_ENDPOINTS.get(0))) {
                throw new TranslationHttp.HttpStatusException(429, -1L, "429");
            }
            if (url.startsWith(GoogleProvider.DICT_ENDPOINTS.get(1))) {
                throw new IOException("connection reset");
            }
            return "[[\"\",\"ja\"]]";
        }, (url, headers, form) -> {
            legacyUrls.add(url);
            String q = form.get("q");
            legacyQueries.add(q);
            if (q.startsWith("<<<")) {
                List<String> out = new ArrayList<>();
                for (String part : q.split("\\n\\n(?=<<<\\d+>>>)")) {
                    int nl = part.indexOf('\n');
                    out.add(part.substring(0, nl) + "\nGTX:" + part.substring(nl + 1).replace("文", "item-"));
                }
                return gtxJson("ja", String.join("\n\n", out));
            }
            return gtxJson("ja", "GTX:" + q.replace("こんにちは", "Hello"));
        });

        TranslationResult single = provider.translateText("こんにちは", null, "en");
        assertEquals(3, dictUrls.size());
        assertEquals(1, legacyUrls.size());
        assertTrue(legacyUrls.get(0).contains("client=gtx"));
        assertEquals("GTX:Hello", single.text);
        assertEquals("ja", single.sourceLanguage);

        // Multi-q batch of 10 items failing all 3 dict hosts falls back cleanly to legacy gtx (8 + 2 chunks).
        dictUrls.clear();
        legacyUrls.clear();
        legacyQueries.clear();
        List<String> tenItems = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tenItems.add("文" + i);
        }
        List<TranslationResult> batch = provider.translateBatch(tenItems, "ja", "en");
        assertEquals(3, dictUrls.size());
        assertEquals(2, legacyQueries.size());
        assertEquals(10, batch.size());
        for (int i = 0; i < 10; i++) {
            assertEquals("GTX:item-" + i, batch.get(i).text);
        }

        // When both all 3 dict hosts AND legacy gtx fail, throw IOException.
        GoogleProvider allFail = new GoogleProvider(
                (url, headers, formFields) -> {
                    throw new TranslationHttp.HttpStatusException(429, -1L, "dict 429");
                },
                (url, headers, form) -> {
                    throw new TranslationHttp.HttpStatusException(429, -1L, "gtx 429");
                }
        );
        TranslationHttp.HttpStatusException thrown = assertThrows(
                TranslationHttp.HttpStatusException.class,
                () -> allFail.translateText("こんにちは", null, "en")
        );
        assertEquals(429, thrown.statusCode);
    }

    @Test
    public void concurrencyLimitCapsLiveRequestsAtFour() throws Exception {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger maxActive = new AtomicInteger();
        CountDownLatch fourInFlight = new CountDownLatch(4);
        CountDownLatch releaseBatch = new CountDownLatch(1);

        GoogleProvider provider = new GoogleProvider((url, headers, formFields) -> {
            int current = active.incrementAndGet();
            maxActive.accumulateAndGet(current, Math::max);
            fourInFlight.countDown();
            try {
                releaseBatch.await(3, TimeUnit.SECONDS);
                return "[[\"TR:" + formFields.get(0).getValue() + "\",\"ja\"]]";
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IOException(interrupted);
            } finally {
                active.decrementAndGet();
            }
        }, null);

        int workerCount = 8;
        CountDownLatch allDone = new CountDownLatch(workerCount);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        List<Thread> threads = new ArrayList<>(workerCount);
        for (int i = 0; i < workerCount; i++) {
            final int id = i;
            Thread thread = new Thread(() -> {
                try {
                    TranslationResult res = provider.translateText("投稿" + id, null, "en");
                    assertEquals("TR:投稿" + id, res.text);
                } catch (Throwable error) {
                    failure.compareAndSet(null, error);
                } finally {
                    allDone.countDown();
                }
            }, "test-concurrency-" + i);
            thread.start();
            threads.add(thread);
        }

        assertTrue("Expected 4 concurrent requests to reach semaphore", fourInFlight.await(3, TimeUnit.SECONDS));
        Thread.sleep(50L);
        assertTrue("Expected max concurrent requests <= 4, got " + maxActive.get(), maxActive.get() <= 4);
        releaseBatch.countDown();

        assertTrue("Expected all 8 worker threads to finish", allDone.await(5, TimeUnit.SECONDS));
        for (Thread thread : threads) {
            thread.join(1_000);
        }
        assertNull(failure.get());
        assertEquals(4, maxActive.get());
    }

    private static String gtxJson(String src, String trans) {
        try {
            return new JSONObject()
                    .put("src", src)
                    .put("sentences", new JSONArray().put(new JSONObject().put("trans", trans)))
                    .toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private static String repeatChar(char c, int count) {
        char[] chars = new char[count];
        Arrays.fill(chars, c);
        return new String(chars);
    }

    private static Map<String, String> readHttpRequest(BufferedInputStream in) throws IOException {
        String requestLine = readAsciiLine(in);
        if (requestLine == null) return null;
        Map<String, String> result = new LinkedHashMap<>();
        result.put(":request-line", requestLine);
        String line;
        while ((line = readAsciiLine(in)) != null && !line.isEmpty()) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                result.put(
                        line.substring(0, colon).trim().toLowerCase(Locale.ROOT),
                        line.substring(colon + 1).trim()
                );
            }
        }
        String contentLength = result.get("content-length");
        if (contentLength != null) {
            int len = Integer.parseInt(contentLength);
            byte[] body = new byte[len];
            int offset = 0;
            while (offset < len) {
                int read = in.read(body, offset, len - offset);
                if (read < 0) break;
                offset += read;
            }
            result.put(":body", new String(body, 0, offset, StandardCharsets.UTF_8));
        }
        return result;
    }

    private static String readAsciiLine(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') out.write(b);
        }
        if (b == -1 && out.size() == 0) return null;
        return out.toString(StandardCharsets.US_ASCII.name());
    }
}
