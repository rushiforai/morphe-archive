package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class ProviderHelpersTest {
    @Test
    public void deeplMapsNorwegianLegacyCodesAndBuildsBatchJson() throws Exception {
        assertEquals("NB", DeepLProvider.deeplTarget("no"));
        assertEquals("NB", DeepLProvider.deeplTarget("nb"));
        assertEquals("ID", DeepLProvider.deeplTarget("in"));
        assertEquals("HE", DeepLProvider.deeplTarget("iw"));
        assertEquals("EN-US", DeepLProvider.deeplTarget("en"));
        assertEquals("EN-GB", DeepLProvider.deeplTarget("en-GB"));
        assertEquals("PT-BR", DeepLProvider.deeplTarget("pt"));
        assertEquals("PT-PT", DeepLProvider.deeplTarget("pt-PT"));
        assertEquals("ZH-HANS", DeepLProvider.deeplTarget("zh-CN"));
        assertEquals("ZH-HANT", DeepLProvider.deeplTarget("zh-TW"));
        assertEquals("ZH-HANT", DeepLProvider.deeplTarget("zh-HK"));

        assertEquals("NB", DeepLProvider.deeplSource("no"));
        assertEquals("ID", DeepLProvider.deeplSource("in-ID"));
        assertEquals("JA", DeepLProvider.deeplSource("ja"));
        assertNull(DeepLProvider.deeplSource("hi"));
        assertNull(DeepLProvider.deeplSource("tl"));
        assertNull(DeepLProvider.deeplSource("und"));
        assertNull(DeepLProvider.deeplSource(null));

        JSONObject body = DeepLProvider.buildRequestBody(Arrays.asList("Hola", "Mundo"), "ES", "en-GB");
        JSONArray texts = body.getJSONArray("text");
        assertEquals(2, texts.length());
        assertEquals("Hola", texts.getString(0));
        assertEquals("Mundo", texts.getString(1));
        assertEquals("EN-GB", body.getString("target_lang"));
        assertEquals("ES", body.getString("source_lang"));

        JSONObject autoSourceBody = DeepLProvider.buildRequestBody(Collections.singletonList("Hi"), null, "no");
        assertFalse(autoSourceBody.has("source_lang"));
        assertEquals("NB", autoSourceBody.getString("target_lang"));

        DeepLProvider provider = new DeepLProvider(
                new CustomProvider("d1", CustomType.DEEPL, "DeepL", "", "", "key:fx")
        );
        assertTrue(provider.supportsNativeBatch());
        List<TranslationResult> parsed = provider.parseBatchResponse(
                "{\"translations\":[{\"text\":\"Hello\",\"detected_source_language\":\"ES\"},"
                        + "{\"text\":\"World\",\"detected_source_language\":null}]}",
                2
        );
        assertEquals(2, parsed.size());
        assertEquals("Hello", parsed.get(0).text);
        assertEquals("es", parsed.get(0).sourceLanguage);
        assertEquals("World", parsed.get(1).text);
        assertNull(parsed.get(1).sourceLanguage);
    }

    @Test
    public void openAiOmitsTemperatureForReasoningModelsAndStripsThinkTags() throws Exception {
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("o1"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("o1-mini"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("o3"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("o3-mini"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("o4-mini"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("gpt-5"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("gpt-5-mini"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("openai/o3-mini"));
        assertTrue(OpenAiCompatibleProvider.isReasoningModel("openai/gpt-5"));

        assertFalse(OpenAiCompatibleProvider.isReasoningModel("gpt-4o-mini"));
        assertFalse(OpenAiCompatibleProvider.isReasoningModel("deepseek-chat"));
        assertFalse(OpenAiCompatibleProvider.isReasoningModel("qwen2.5:7b"));
        assertFalse(OpenAiCompatibleProvider.isReasoningModel("o100-custom"));

        OpenAiCompatibleProvider reasoning = new OpenAiCompatibleProvider(new CustomProvider(
                "r1",
                CustomType.OPENAI,
                "Reasoning",
                "https://api.openai.com/v1",
                "o3-mini",
                "sk-test",
                "Translate cleanly from {source} into {target}."
        ));
        JSONObject reasoningBody = reasoning.buildRequestBody("こんにちは", "ja", "en");
        assertFalse(reasoningBody.has("temperature"));
        String systemContent = reasoningBody.getJSONArray("messages").getJSONObject(0).getString("content");
        assertEquals("Translate cleanly from Japanese into English.", systemContent);

        OpenAiCompatibleProvider standard = new OpenAiCompatibleProvider(new CustomProvider(
                "s1",
                CustomType.OPENAI,
                "Standard",
                "https://api.openai.com/v1",
                "gpt-4o-mini",
                "sk-test"
        ));
        JSONObject standardBody = standard.buildRequestBody("こんにちは", "ja", "en");
        assertTrue(standardBody.has("temperature"));
        assertEquals(0, standardBody.getInt("temperature"));

        assertEquals(
                "Hello world",
                OpenAiCompatibleProvider.stripReasoningTags("<think>\nstep 1\nstep 2\n</think>\n\nHello world")
        );
        assertEquals(
                "Final answer",
                OpenAiCompatibleProvider.stripReasoningTags("<think>a</think> <think>b</think> Final answer")
        );

        TranslationResult parsed = standard.parseResponse(
                "{\"choices\":[{\"message\":{\"content\":\"<think>thinking</think>\\nHello!\"}}]}"
        );
        assertEquals("Hello!", parsed.text);

        assertThrows(IOException.class, () -> standard.parseResponse(
                "{\"choices\":[{\"message\":{\"content\":null}}]}"
        ));
    }

    @Test
    public void googleUsesPostEndpointCjkSentenceBoundariesAndNullSafeJson() throws Exception {
        String url = GoogleProvider.buildEndpointUrl("auto", "en");
        assertTrue(url.contains("dt=t"));
        assertFalse(url.contains("dt=bd"));
        assertFalse(url.contains("q="));
        assertFalse(url.contains("source=popup5"));

        assertEquals("zh-CN", GoogleProvider.googleLanguage("zh"));
        assertEquals("zh-CN", GoogleProvider.googleLanguage("zh-Hans"));
        assertEquals("zh-TW", GoogleProvider.googleLanguage("zh-TW"));
        assertEquals("zh-TW", GoogleProvider.googleLanguage("zh-HK"));
        assertEquals("zh-TW", GoogleProvider.googleLanguage("zh-Hant"));
        assertEquals("no", GoogleProvider.googleLanguage("nb"));
        assertEquals("no", GoogleProvider.googleLanguage("nn"));
        assertEquals("tl", GoogleProvider.googleLanguage("fil"));
        assertEquals("sr", GoogleProvider.googleLanguage("sr-Latn"));
        assertEquals("en", GoogleProvider.googleLanguage("en-GB"));
        assertEquals("es", GoogleProvider.googleLanguage("es-419"));
        assertEquals("pt", GoogleProvider.googleLanguage("pt-PT"));
        assertEquals("id", GoogleProvider.googleLanguage("in-ID"));
        assertEquals("he", GoogleProvider.googleLanguage("iw"));
        assertTrue(GoogleProvider.buildEndpointUrl("auto", "zh-HK").contains("tl=zh-TW"));

        String cjk = "これは最初の文です。これは二番目の文です！質問ですか？";
        int firstSplit = GoogleProvider.findSentenceBoundary(cjk, 0, 12);
        assertEquals(10, firstSplit);
        assertEquals("これは最初の文です。", cjk.substring(0, firstSplit));

        String multiline = "First line\nSecond line";
        int newlineSplit = GoogleProvider.findSentenceBoundary(multiline, 0, 14);
        assertEquals(10, newlineSplit);

        TranslationResult parsed = GoogleProvider.parseResponse(
                "{\"sentences\":[{\"trans\":\"Hello \"},{\"trans\":\"world\"}],\"src\":null}"
        );
        assertEquals("Hello world", parsed.text);
        assertNull(parsed.sourceLanguage);
    }

    @Test
    public void googleRepairsMissedEmojiAndBulletLinesInSingleBatchCall() throws Exception {
        java.util.List<String> requestedUrls = new java.util.ArrayList<>();
        java.util.List<String> requestedQueries = new java.util.ArrayList<>();

        String partialResponse = new JSONObject()
                .put("src", "zh-CN")
                .put("sentences", new JSONArray()
                        .put(new JSONObject()
                                .put("orig", "DeepSeek 1214 刚刚发布，玻尔科学空间免费 API 可用！\n")
                                .put("trans", "DeepSeek 1214 has just been released, and Bohr Science Space has a free API available!\n"))
                        .put(new JSONObject().put("orig", "🤣\n\n").put("trans", "🤣\n\n"))
                        .put(new JSONObject().put("orig", "新用户福利:\n\n").put("trans", "新用户福利:\n\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject().put("orig", "✅ 赠送 30 天 Plus 会员\n").put("trans", "✅ 赠送 30 天 Plus 会员\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject().put("orig", "✅ 支持 DeepSeek V4.1 Flash 1214\n").put("trans", "✅ 支持 DeepSeek V4.1 Flash 1214\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject().put("orig", "✅ 邀请活动可领光子积分\n").put("trans", "✅ 邀请活动可领光子积分\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject().put("orig", "✅ 支持创建 API Key\n\n").put("trans", "✅ 支持创建 API Key\n\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject().put("orig", "操作非常简单:\n").put("trans", "操作非常简单:\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject().put("orig", "① 注册玻尔科学空间。\n").put("trans", "① 注册玻尔科学空间。\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject()
                                .put("orig", "② 参与邀请活动，完成对话任务即可获得积分。\n")
                                .put("trans", "② Participate in invitation activities and complete dialogue tasks to receive points.\n"))
                        .put(new JSONObject().put("orig", "③ 打开模型网关，创建 API Key。\n\n").put("trans", "③ 打开模型网关，创建 API Key。\n\n").put("has_untranslatable_chunk", true))
                        .put(new JSONObject()
                                .put("orig", "实测网页响应速度非常快。")
                                .put("trans", "The measured response speed of the web page is very fast.")))
                .toString();

        String batchRepairResponse = new JSONObject()
                .put("src", "zh-CN")
                .put("sentences", new JSONArray()
                        .put(new JSONObject().put("trans",
                                "New user benefits:\n\n"
                                        + "Get 30 days of Plus membership\n\n"
                                        + "Supports DeepSeek V4.1 Flash 1214\n\n"
                                        + "Earn Photon Points from invite events\n\n"
                                        + "Supports creating API Keys\n\n"
                                        + "Very easy to use:\n\n"
                                        + "Register for Bohr Science Space.\n\n"
                                        + "Open the Model Gateway and create an API Key.")))
                .toString();

        GoogleProvider provider = new GoogleProvider((url, headers, form) -> {
            requestedUrls.add(url);
            requestedQueries.add(form.get("q"));
            return requestedUrls.size() == 1 ? partialResponse : batchRepairResponse;
        });

        TranslationResult result = provider.translateText("dummy-full-post", null, "en");
        assertEquals(2, requestedUrls.size());
        assertTrue(requestedUrls.get(1).contains("sl=zh-CN"));
        assertFalse(requestedQueries.get(1).contains("✅"));
        assertFalse(requestedQueries.get(1).contains("①"));
        assertFalse(requestedQueries.get(1).contains("③"));
        assertEquals("zh-CN", result.sourceLanguage);
        assertEquals(
                "DeepSeek 1214 has just been released, and Bohr Science Space has a free API available!\n"
                        + "🤣\n\n"
                        + "New user benefits:\n\n"
                        + "✅ Get 30 days of Plus membership\n"
                        + "✅ Supports DeepSeek V4.1 Flash 1214\n"
                        + "✅ Earn Photon Points from invite events\n"
                        + "✅ Supports creating API Keys\n\n"
                        + "Very easy to use:\n"
                        + "① Register for Bohr Science Space.\n"
                        + "② Participate in invitation activities and complete dialogue tasks to receive points.\n"
                        + "③ Open the Model Gateway and create an API Key.\n\n"
                        + "The measured response speed of the web page is very fast.",
                result.text
        );
    }

    @Test
    public void googleSkipsRepairWhenCompleteAndFallsBackPerLineForStubbornLines() throws Exception {
        java.util.concurrent.atomic.AtomicInteger cleanCalls = new java.util.concurrent.atomic.AtomicInteger();
        GoogleProvider cleanProvider = new GoogleProvider((url, headers, form) -> {
            cleanCalls.incrementAndGet();
            return "{\"src\":\"ja\",\"sentences\":[{\"orig\":\"こんにちは\",\"trans\":\"Hello\"}]}";
        });
        assertEquals("Hello", cleanProvider.translateText("こんにちは", null, "en").text);
        assertEquals(1, cleanCalls.get());

        // When batch repair leaves one stubborn line untranslated, retry that single line individually.
        java.util.List<String> queries = new java.util.ArrayList<>();
        GoogleProvider stubbornProvider = new GoogleProvider((url, headers, form) -> {
            String q = form.get("q");
            queries.add(q);
            if (queries.size() == 1) {
                return "{\"src\":\"zh-CN\",\"sentences\":["
                        + "{\"orig\":\"✅ 免费使用\\n\",\"trans\":\"✅ 免费使用\\n\"},"
                        + "{\"orig\":\"✅ 支持 API Key\",\"trans\":\"✅ 支持 API Key\"}]}";
            }
            if (queries.size() == 2) {
                return "{\"src\":\"zh-CN\",\"sentences\":[{\"trans\":\"Free to use\\n\\n支持 API Key\"}]}";
            }
            return "{\"src\":\"zh-CN\",\"sentences\":[{\"trans\":\"Supports API Key\"}]}";
        });
        TranslationResult repaired = stubbornProvider.translateText("✅ 免费使用\n✅ 支持 API Key", null, "en");
        assertEquals(3, queries.size());
        assertEquals("支持 API Key", queries.get(2));
        assertEquals("✅ Free to use\n✅ Supports API Key", repaired.text);

        // Verify affix peeling strips bullets/emojis/numbered prefixes without eating real content.
        GoogleProvider.LineAffixes check = GoogleProvider.peelLineAffixes("✅ 支持 DeepSeek\n");
        assertEquals("✅ ", check.prefix);
        assertEquals("支持 DeepSeek", check.core);
        assertEquals("\n", check.suffix);

        GoogleProvider.LineAffixes numbered = GoogleProvider.peelLineAffixes("1. 注册账号\n");
        assertEquals("1. ", numbered.prefix);
        assertEquals("注册账号", numbered.core);

        GoogleProvider.LineAffixes keycap = GoogleProvider.peelLineAffixes("1️⃣ 第一步");
        assertEquals("1️⃣ ", keycap.prefix);
        assertEquals("第一步", keycap.core);

        assertEquals("1u成本真低", GoogleProvider.peelLineAffixes("1u成本真低").core);
        assertEquals("1.5倍速度", GoogleProvider.peelLineAffixes("1.5倍速度").core);
        assertEquals("30 天 Plus 会员", GoogleProvider.peelLineAffixes("30 天 Plus 会员").core);
        assertEquals("-5°C 很冷", GoogleProvider.peelLineAffixes("-5°C 很冷").core);
    }

    @Test
    public void libreTranslateAndFxTwitterAvoidLiteralNullStrings() throws Exception {
        LibreTranslateProvider libre = new LibreTranslateProvider(new CustomProvider(
                "l1", CustomType.LIBRETRANSLATE, "Libre", "http://localhost:5000", "", ""
        ));
        TranslationResult libreResult = libre.parseResponse(
                "{\"translatedText\":\"Hello\",\"detectedLanguage\":{\"language\":null}}"
        );
        assertEquals("Hello", libreResult.text);
        assertNull(libreResult.sourceLanguage);

        TranslationResult fxResult = FxTwitterProvider.parseResponse(
                "{\"tweet\":{\"translation\":{\"text\":\"Hello\",\"source_lang\":null}}}"
        );
        assertEquals("Hello", fxResult.text);
        assertNull(fxResult.sourceLanguage);
    }

    @Test
    public void translationHttpHandlesNullJsonRedactionAndRetryMetadata() throws Exception {
        JSONObject json = new JSONObject("{\"a\":null,\"b\":\"ok\"}");
        assertNull(TranslationHttp.optNonNullString(json, "a"));
        assertEquals("fallback", TranslationHttp.optNonNullString(json, "a", "fallback"));
        assertEquals("ok", TranslationHttp.optNonNullString(json, "b"));

        String redacted = TranslationHttp.redactCredentials(
                "bad auth secret-bearer and api_key=lt-secret-key",
                Collections.singletonMap("Authorization", "Bearer secret-bearer"),
                "lt-secret-key"
        );
        assertFalse(redacted.contains("secret-bearer"));
        assertFalse(redacted.contains("lt-secret-key"));
        assertTrue(redacted.contains("[redacted]"));

        assertEquals(2000L, TranslationHttp.parseRetryAfterMs("2"));
        assertEquals(TranslationHttp.MAX_RETRY_DELAY_MS, TranslationHttp.parseRetryAfterMs("120"));
        assertEquals(-1L, TranslationHttp.parseRetryAfterMs("not-a-number"));
        assertEquals(-1L, TranslationHttp.parseRetryAfterMs(null));

        assertTrue(TranslationHttp.isRetryableStatus(429));
        assertTrue(TranslationHttp.isRetryableStatus(502));
        assertTrue(TranslationHttp.isRetryableStatus(503));
        assertTrue(TranslationHttp.isRetryableStatus(504));
        assertFalse(TranslationHttp.isRetryableStatus(400));
        assertFalse(TranslationHttp.isRetryableStatus(401));
        assertFalse(TranslationHttp.isRetryableStatus(500));
    }

    @Test
    public void googleSupportsNativeBatchAndTranslatesWithBaseCollisionAvoidance() throws Exception {
        assertTrue(new GoogleProvider().supportsNativeBatch());
        assertEquals(8, GoogleProvider.MAX_BATCH_ITEMS);
        assertEquals(1_200, GoogleProvider.MAX_BATCH_CODE_POINTS);
        assertEquals("<<<", GoogleProvider.BATCH_SENTINEL_PREFIX);
        assertEquals(">>>", GoogleProvider.BATCH_SENTINEL_SUFFIX);

        List<String> sentQueries = new ArrayList<>();
        GoogleProvider provider = new GoogleProvider((url, headers, form) -> {
            sentQueries.add(form.get("q"));
            return googleJson(
                    "fr",
                    "<<< 901101 >>>\n  Token 901001 kept  \n\n"
                            + "<<<901102>>>\nHello\n\n"
                            + "<<< 901103 >>>\nHi\n"
            );
        });

        List<TranslationResult> results = provider.translateBatch(
                Arrays.asList("Token 901001 kept", "Bonjour", "Salut"),
                null,
                "en"
        );
        assertEquals(1, sentQueries.size());
        assertTrue(sentQueries.get(0).contains("<<<901101>>>\nToken 901001 kept"));
        assertTrue(sentQueries.get(0).contains("<<<901102>>>\nBonjour"));
        assertTrue(sentQueries.get(0).contains("<<<901103>>>\nSalut"));

        assertEquals(3, results.size());
        assertEquals("Token 901001 kept", results.get(0).text);
        assertEquals("Hello", results.get(1).text);
        assertEquals("Hi", results.get(2).text);
        assertEquals("fr", results.get(0).sourceLanguage);
        assertEquals("fr", results.get(1).sourceLanguage);
        assertEquals("fr", results.get(2).sourceLanguage);
    }

    @Test
    public void googleBatchPartitionsByItemsCodePointsBlanksAndOversized() throws Exception {
        List<String> sentQueries = new ArrayList<>();
        GoogleProvider provider = new GoogleProvider((url, headers, form) -> {
            String q = form.get("q");
            sentQueries.add(q);
            if (q.startsWith("<<<")) {
                List<String> out = new ArrayList<>();
                String[] parts = q.split("\\n\\n(?=<<<\\d+>>>)");
                for (String part : parts) {
                    int nl = part.indexOf('\n');
                    String header = part.substring(0, nl);
                    String body = part.substring(nl + 1);
                    out.add(header + "\nTR:" + body);
                }
                return googleJson("es", String.join("\n\n", out));
            }
            return googleJson("es", "TR:" + q);
        });

        assertTrue(provider.translateBatch(Collections.emptyList(), null, "en").isEmpty());
        assertEquals(0, sentQueries.size());
        assertEquals(2, provider.translateBatch(Arrays.asList("", "   "), null, "en").size());
        assertEquals(0, sentQueries.size());

        assertThrows(IOException.class, () -> provider.translateBatch(Collections.singletonList("Hola"), null, ""));

        // 10 items + blank + null + oversized (> 1200 cp) + 2 tail items.
        List<String> inputs = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            inputs.add("msg-" + i);
        }
        inputs.add("   ");
        inputs.add(null);
        String oversized = repeatChar('z', 1_300);
        inputs.add(oversized);
        inputs.add("tail-0");
        inputs.add("tail-1");

        List<TranslationResult> results = provider.translateBatch(inputs, null, "en");
        assertEquals(inputs.size(), results.size());
        // Sub-batches: [msg-0..7] (batched), [msg-8] (single), [oversized] (single), [tail-0..1] (batched).
        assertEquals(4, sentQueries.size());
        assertTrue(sentQueries.get(0).contains("<<<901001>>>"));
        assertFalse(sentQueries.get(1).contains("<<<"));
        assertFalse(sentQueries.get(2).contains("<<<"));
        assertTrue(sentQueries.get(3).contains("<<<901001>>>"));

        for (int i = 0; i < 9; i++) {
            assertEquals("TR:msg-" + i, results.get(i).text);
        }
        assertEquals("   ", results.get(9).text);
        assertEquals("", results.get(10).text);
        assertEquals("TR:" + oversized, results.get(11).text);
        assertEquals("TR:tail-0", results.get(12).text);
        assertEquals("TR:tail-1", results.get(13).text);

        // Verify 1,200 code-point sub-batch cap splits [700, 700, 400] into [700] and [700, 400].
        sentQueries.clear();
        String cp700a = repeatChar('a', 700);
        String cp700b = repeatChar('b', 700);
        String cp400c = repeatChar('c', 400);
        List<TranslationResult> cpResults = provider.translateBatch(
                Arrays.asList(cp700a, cp700b, cp400c),
                null,
                "en"
        );
        assertEquals(2, sentQueries.size());
        assertFalse(sentQueries.get(0).contains("<<<"));
        assertTrue(sentQueries.get(1).contains("<<<901001>>>"));
        assertEquals("TR:" + cp700a, cpResults.get(0).text);
        assertEquals("TR:" + cp700b, cpResults.get(1).text);
        assertEquals("TR:" + cp400c, cpResults.get(2).text);
    }

    @Test
    public void googleBatchRepairsOnlyUntranslatedPiecesAndStopsRepairsOn429() throws Exception {
        List<String> queries = new ArrayList<>();
        GoogleProvider partialRepairProvider = new GoogleProvider((url, headers, form) -> {
            String q = form.get("q");
            queries.add(q);
            if (queries.size() == 1) {
                return googleJson(
                        "fr",
                        "<<<901001>>>\nHello\n\n<<<901002>>>\nこんにちは\n\n<<<901003>>>\nThank you"
                );
            }
            return googleJson("ja", "Good afternoon");
        });

        List<TranslationResult> repaired = partialRepairProvider.translateBatch(
                Arrays.asList("Bonjour", "Salut こんにちは", "Merci"),
                "fr",
                "en"
        );
        assertEquals(2, queries.size());
        assertEquals("Salut こんにちは", queries.get(1));
        assertEquals("Hello", repaired.get(0).text);
        assertEquals("fr", repaired.get(0).sourceLanguage);
        assertEquals("Good afternoon", repaired.get(1).text);
        assertEquals("ja", repaired.get(1).sourceLanguage);
        assertEquals("Thank you", repaired.get(2).text);
        assertEquals("fr", repaired.get(2).sourceLanguage);

        // When single-item repair hits 429, stop repairing remaining pieces and keep batch output.
        List<String> rateLimitedQueries = new ArrayList<>();
        GoogleProvider rateLimitedProvider = new GoogleProvider((url, headers, form) -> {
            String q = form.get("q");
            rateLimitedQueries.add(q);
            if (rateLimitedQueries.size() == 1) {
                return googleJson(
                        "zh-CN",
                        "<<<901001>>>\nGood\n\n<<<901002>>>\n世界 ทดสอบ\n\n<<<901003>>>\n你好世界"
                );
            }
            throw new TranslationHttp.HttpStatusException(429, -1L, "too many requests");
        });

        List<TranslationResult> rateLimitedResults = rateLimitedProvider.translateBatch(
                Arrays.asList("好", "世界 ทดสอบ", "你好世界"),
                "zh-CN",
                "en"
        );
        assertEquals(2, rateLimitedQueries.size());
        assertEquals("Good", rateLimitedResults.get(0).text);
        assertEquals("世界 ทดสอบ", rateLimitedResults.get(1).text);
        assertEquals("你好世界", rateLimitedResults.get(2).text);
    }

    @Test
    public void googleBatchSeparatesMixedScriptsWhenSourceIsAuto() throws Exception {
        assertEquals("JA_KANA", GoogleProvider.dominantScriptBucket("今日は日本語をテスト"));
        assertEquals("HAN", GoogleProvider.dominantScriptBucket("今天测试纯中文句子"));
        assertEquals("LATIN", GoogleProvider.dominantScriptBucket("Hola mundo"));
        assertEquals("HANGUL", GoogleProvider.dominantScriptBucket("안녕하세요"));

        Map<String, String> translated = new HashMap<>();
        translated.put("今日はテスト", "Today is a test");
        translated.put("ありがとう", "Thank you");
        translated.put("Hola mundo", "Hello world");
        translated.put("Adiós", "Goodbye");
        translated.put("纯中文句子", "Pure Chinese sentence");

        List<String> queries = new ArrayList<>();
        GoogleProvider provider = new GoogleProvider((url, headers, form) -> {
            String q = form.get("q");
            queries.add(q);
            if (q.startsWith("<<<")) {
                List<String> out = new ArrayList<>();
                for (String part : q.split("\\n\\n(?=<<<\\d+>>>)")) {
                    int nl = part.indexOf('\n');
                    String body = part.substring(nl + 1);
                    out.add(part.substring(0, nl) + "\n" + translated.get(body));
                }
                return googleJson("auto", String.join("\n\n", out));
            }
            return googleJson("auto", translated.get(q));
        });

        List<TranslationResult> results = provider.translateBatch(
                Arrays.asList("今日はテスト", "Hola mundo", "纯中文句子", "ありがとう", "Adiós"),
                null,
                "en"
        );
        // 3 script buckets: JA_KANA (2 batched), LATIN (2 batched), HAN (1 single).
        assertEquals(3, queries.size());
        assertTrue(queries.get(0).contains("今日はテスト") && queries.get(0).contains("ありがとう"));
        assertFalse(queries.get(0).contains("Hola"));
        assertTrue(queries.get(1).contains("Hola mundo") && queries.get(1).contains("Adiós"));
        assertEquals("纯中文句子", queries.get(2));
        assertEquals("Today is a test", results.get(0).text);
        assertEquals("Hello world", results.get(1).text);
        assertEquals("Pure Chinese sentence", results.get(2).text);
        assertEquals("Thank you", results.get(3).text);
        assertEquals("Goodbye", results.get(4).text);
    }

    @Test
    public void googleBatchFallsBackToSingleCallsOnMalformedReorderedOrEmptySentinels() throws Exception {
        String[] badResponses = {
                // Reordered markers
                "<<<901002>>>\nWorld\n\n<<<901001>>>\nHello",
                // Missing second marker
                "<<<901001>>>\nHello World",
                // Duplicated marker
                "<<<901001>>>\nA\n\n<<<901001>>>\nB\n\n<<<901002>>>\nC",
                // Empty first piece
                "<<<901001>>>\n\n<<<901002>>>\nWorld"
        };

        for (String badResponse : badResponses) {
            List<String> queries = new ArrayList<>();
            GoogleProvider provider = new GoogleProvider((url, headers, form) -> {
                String q = form.get("q");
                queries.add(q);
                if (queries.size() == 1) {
                    return googleJson("es", badResponse);
                }
                return googleJson("es", "SINGLE:" + q);
            });

            List<TranslationResult> results = provider.translateBatch(
                    Arrays.asList("Hola", "Mundo"),
                    null,
                    "en"
            );
            assertEquals(3, queries.size());
            assertEquals("SINGLE:Hola", results.get(0).text);
            assertEquals("SINGLE:Mundo", results.get(1).text);
        }
    }

    @Test
    public void googleParallelLineRepairCapsAtFourAndShortCircuitsOn429() throws Exception {
        // 6 missed lines failing batch repair -> max 4 individual repairs, running concurrently.
        AtomicInteger totalCalls = new AtomicInteger();
        AtomicInteger activeParallel = new AtomicInteger();
        AtomicInteger maxConcurrent = new AtomicInteger();
        CountDownLatch twoConcurrent = new CountDownLatch(2);

        GoogleProvider parallelProvider = new GoogleProvider((url, headers, form) -> {
            int call = totalCalls.incrementAndGet();
            String q = form.get("q");
            if (call == 1) {
                return googleSentenceJson(
                        "zh-CN",
                        "✅ 一\n", "✅ 一\n",
                        "✅ 二\n", "✅ 二\n",
                        "✅ 三\n", "✅ 三\n",
                        "✅ 四\n", "✅ 四\n",
                        "✅ 五\n", "✅ 五\n",
                        "✅ 六", "✅ 六"
                );
            }
            if (call == 2) {
                // Batch repair leaves all 6 untranslated so individual parallel repairs kick in.
                return googleJson("zh-CN", "一\n\n二\n\n三\n\n四\n\n五\n\n六");
            }
            int active = activeParallel.incrementAndGet();
            maxConcurrent.accumulateAndGet(active, Math::max);
            try {
                twoConcurrent.countDown();
                twoConcurrent.await(2, TimeUnit.SECONDS);
                return googleJson("zh-CN", "EN:" + q);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IOException(interrupted);
            } finally {
                activeParallel.decrementAndGet();
            }
        });

        TranslationResult parallelResult = parallelProvider.translateText(
                "✅ 一\n✅ 二\n✅ 三\n✅ 四\n✅ 五\n✅ 六",
                null,
                "en"
        );
        // 1 initial + 1 batch repair + at most 4 individual repairs.
        assertEquals(6, totalCalls.get());
        assertTrue("Expected concurrent repairs >= 2, got " + maxConcurrent.get(), maxConcurrent.get() >= 2);
        assertEquals("✅ EN:一\n✅ EN:二\n✅ EN:三\n✅ EN:四\n✅ 五\n✅ 六", parallelResult.text);

        // Short-circuit on HTTP 429 during parallel individual repairs without throwing or hanging.
        AtomicInteger calls429 = new AtomicInteger();
        GoogleProvider rateLimitedRepair = new GoogleProvider((url, headers, form) -> {
            int call = calls429.incrementAndGet();
            if (call == 1) {
                return googleSentenceJson(
                        "zh-CN",
                        "✅ 甲\n", "✅ 甲\n",
                        "✅ 乙\n", "✅ 乙\n",
                        "✅ 丙", "✅ 丙"
                );
            }
            if (call == 2) {
                return googleJson("zh-CN", "甲\n\n乙\n\n丙");
            }
            throw new TranslationHttp.HttpStatusException(429, -1L, "rate limit");
        });

        TranslationResult shortCircuitResult = rateLimitedRepair.translateText("✅ 甲\n✅ 乙\n✅ 丙", null, "en");
        assertEquals("✅ 甲\n✅ 乙\n✅ 丙", shortCircuitResult.text);
    }

    private static String googleJson(String src, String trans) {
        try {
            return new JSONObject()
                    .put("src", src)
                    .put("sentences", new JSONArray().put(new JSONObject().put("trans", trans)))
                    .toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private static String googleSentenceJson(String src, String... origAndTransPairs) {
        try {
            JSONArray sentences = new JSONArray();
            for (int i = 0; i < origAndTransPairs.length; i += 2) {
                sentences.put(new JSONObject()
                        .put("orig", origAndTransPairs[i])
                        .put("trans", origAndTransPairs[i + 1]));
            }
            return new JSONObject().put("src", src).put("sentences", sentences).toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private static String repeatChar(char c, int count) {
        char[] chars = new char[count];
        Arrays.fill(chars, c);
        return new String(chars);
    }
}
