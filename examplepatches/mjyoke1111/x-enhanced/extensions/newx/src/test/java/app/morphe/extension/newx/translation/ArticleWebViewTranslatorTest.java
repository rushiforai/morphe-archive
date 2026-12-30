package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class ArticleWebViewTranslatorTest {
    @Before
    public void setUp() throws ReflectiveOperationException {
        TranslationCache.clear();
        ArticleTranslator.clearArticleOverrides();
        clearTestSettings();
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        ArticleTranslator.clearArticleOverrides();
        clearTestSettings();
    }

    @Test
    public void isArticleUrlAndExtractIdMatchXAndTwitterArticleUrlsOnly() {
        assertTrue(ArticleWebViewTranslator.isArticleUrl("https://x.com/i/article/2132893198662107136"));
        assertTrue(ArticleWebViewTranslator.isArticleUrl("https://mobile.x.com/MonidHQ/article/987654321?s=20#top"));
        assertTrue(ArticleWebViewTranslator.isArticleUrl("https://twitter.com/i/article/1234567890"));
        assertTrue(ArticleWebViewTranslator.isArticleUrl("http://x.com/some_user/article/555/"));

        assertFalse(ArticleWebViewTranslator.isArticleUrl("https://x.com/i/webview-preload"));
        assertFalse(ArticleWebViewTranslator.isArticleUrl("https://x.com/i/webview-preload?theme=dark"));
        assertFalse(ArticleWebViewTranslator.isArticleUrl("https://x.com/MonidHQ/status/2132893198662107136"));
        assertFalse(ArticleWebViewTranslator.isArticleUrl("https://example.com/i/article/2132893198662107136"));
        assertFalse(ArticleWebViewTranslator.isArticleUrl("about:blank"));
        assertFalse(ArticleWebViewTranslator.isArticleUrl(null));

        assertEquals(
                "2132893198662107136",
                ArticleWebViewTranslator.extractArticleIdFromUrl("https://x.com/i/article/2132893198662107136?t=1")
        );
        assertEquals(
                "987654321",
                ArticleWebViewTranslator.extractArticleIdFromUrl("https://mobile.x.com/MonidHQ/article/987654321#sec")
        );
        assertNull(ArticleWebViewTranslator.extractArticleIdFromUrl("https://x.com/i/webview-preload"));
        assertNull(ArticleWebViewTranslator.extractArticleIdFromUrl("https://example.com/i/article/123"));
    }

    @Test
    public void isSkippableWebTextFiltersHandlesUrlsCountersAndPunctuationOnly() {
        assertTrue(ArticleWebViewTranslator.isSkippableWebText(null));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("   "));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("@MonidHQ"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("https://clay.com/pricing"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("http://example.org"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("21h"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("9m"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("40.2K"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("1.5M"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("128"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("·"));
        assertTrue(ArticleWebViewTranslator.isSkippableWebText("$7.1"));

        assertFalse(ArticleWebViewTranslator.isSkippableWebText("Clay"));
        assertFalse(ArticleWebViewTranslator.isSkippableWebText("The Next Web"));
        assertFalse(ArticleWebViewTranslator.isSkippableWebText("How to Replace Clay with Claude Code: A 4-Step GTM Playbook"));
        assertFalse(ArticleWebViewTranslator.isSkippableWebText("is doing over $100 million in ARR"));
        assertFalse(ArticleWebViewTranslator.isSkippableWebText("9 min read"));
        assertFalse(ArticleWebViewTranslator.isSkippableWebText("日本語のテキスト"));
    }

    @Test
    public void parseScanResultUnwrapsEvaluateJavascriptQuotedPayload() {
        String quoted = "\"{\\\"status\\\":\\\"OK\\\",\\\"rev\\\":4,\\\"total\\\":2,"
                + "\\\"items\\\":[[\\\"1\\\",\\\"Hello\\\\nworld\\\"],[\\\"2\\\",\\\"The Next Web\\\"]]}\"";
        ArticleWebViewTranslator.ScanResult ok = ArticleWebViewTranslator.parseScanResult(quoted);
        assertNotNull(ok);
        assertEquals("OK", ok.status);
        assertEquals(4L, ok.rev);
        assertEquals(2, ok.total);
        assertEquals(2, ok.items.size());
        assertEquals("1", ok.items.get(0).id);
        assertEquals("Hello\nworld", ok.items.get(0).text);
        assertEquals("2", ok.items.get(1).id);
        assertEquals("The Next Web", ok.items.get(1).text);

        ArticleWebViewTranslator.ScanResult preload =
                ArticleWebViewTranslator.parseScanResult("\"{\\\"status\\\":\\\"PRELOAD\\\"}\"");
        assertNotNull(preload);
        assertEquals("PRELOAD", preload.status);
        assertTrue(preload.items.isEmpty());

        assertNull(ArticleWebViewTranslator.parseScanResult("null"));
        assertNull(ArticleWebViewTranslator.parseScanResult(""));
        assertNull(ArticleWebViewTranslator.parseScanResult(null));
    }

    @Test
    public void jsBuildersSafelyEscapeSpecialCharactersAndIncludeExpectedHooks() {
        Map<String, String> batch = new LinkedHashMap<>();
        batch.put("1", "Quote \"hi\" \\ slash </script>\nline2\u2028\u2029");
        String applyJs = ArticleWebViewTranslator.buildApplyJs(7L, batch);
        assertTrue(applyJs.startsWith("window.__xeArt&&window.__xeArt.apply(7,{"));
        assertFalse(applyJs.contains("</script>"));
        assertTrue(applyJs.contains("<\\/script>"));
        assertTrue(applyJs.contains("\\n"));
        assertTrue(applyJs.contains("\\u2028"));
        assertTrue(applyJs.contains("\\u2029"));

        String clearJs = ArticleWebViewTranslator.buildClearPendingJs(7L, Arrays.asList("1", "2"));
        assertTrue(clearJs.contains("clearPending(7,[\"1\",\"2\"])"));

        String resetJs = ArticleWebViewTranslator.buildResetJs();
        assertTrue(resetJs.contains("__xeArt.reset()"));

        String showOrigJs = ArticleWebViewTranslator.buildShowModeJs(false);
        String showTransJs = ArticleWebViewTranslator.buildShowModeJs(true);
        assertTrue(showOrigJs.contains("showOriginal()"));
        assertTrue(showTransJs.contains("showTranslated()"));

        String scanJs = ArticleWebViewTranslator.buildScanAndExtractJs(3L, true, 120);
        assertTrue(scanJs.contains("__xeArt"));
        assertTrue(scanJs.contains("createTreeWalker"));
        assertTrue(scanJs.contains("User-Name"));
        assertTrue(scanJs.contains(".scan(3,120)"));
    }

    @Test
    public void translateItemsSyncTranslatesProgressivelyPopulatesCacheAndReusesCache() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider provider = stubProvider("stub-en-bn", "en", calls, text -> "BN:" + text);

        List<ArticleWebViewTranslator.DomSegment> items = Arrays.asList(
                new ArticleWebViewTranslator.DomSegment("1", "How to Replace Clay with Claude Code"),
                new ArticleWebViewTranslator.DomSegment("2", "Clay"),
                new ArticleWebViewTranslator.DomSegment("3", "is doing over $100 million in ARR and just raised at a $7.1 billion valuation."),
                new ArticleWebViewTranslator.DomSegment("4", "@MonidHQ")
        );
        List<Map<String, String>> appliedBatches = new ArrayList<>();
        ArticleWebViewTranslator.TranslateOutcome first = ArticleWebViewTranslator.translateItemsSync(
                items,
                provider,
                "bn",
                Collections.emptySet(),
                null,
                () -> true,
                batch -> appliedBatches.add(new LinkedHashMap<>(batch))
        );

        assertFalse(first.skipped);
        assertEquals("en", first.detectedSourceLanguage);
        assertFalse(appliedBatches.isEmpty());

        Map<String, String> merged = new LinkedHashMap<>();
        for (Map<String, String> batch : appliedBatches) {
            merged.putAll(batch);
        }
        assertEquals("BN:How to Replace Clay with Claude Code", merged.get("1"));
        assertEquals("BN:Clay", merged.get("2"));
        assertEquals("BN:is doing over $100 million in ARR and just raised at a $7.1 billion valuation.", merged.get("3"));
        assertFalse(merged.containsKey("4"));

        // Second pass with same items must hit TranslationCache with zero provider network calls.
        int callsAfterFirst = calls.get();
        List<Map<String, String>> cachedBatches = new ArrayList<>();
        ArticleWebViewTranslator.TranslateOutcome second = ArticleWebViewTranslator.translateItemsSync(
                items.subList(0, 3),
                provider,
                "bn",
                Collections.emptySet(),
                first.detectedSourceLanguage,
                () -> true,
                batch -> cachedBatches.add(new LinkedHashMap<>(batch))
        );
        assertFalse(second.skipped);
        assertEquals(callsAfterFirst, calls.get());
        assertEquals(1, cachedBatches.size());
        assertEquals("BN:Clay", cachedBatches.get(0).get("2"));
    }

    @Test
    public void translateItemsSyncSkipsTargetOrExcludedLanguageWithoutApplying() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider englishStub = stubProvider("stub-en", "en", calls, text -> text);
        List<ArticleWebViewTranslator.DomSegment> items = Arrays.asList(
                new ArticleWebViewTranslator.DomSegment("1", "Short title"),
                new ArticleWebViewTranslator.DomSegment("2", "This article body is already written in English.")
        );
        List<Map<String, String>> applied = new ArrayList<>();
        ArticleWebViewTranslator.TranslateOutcome outcome = ArticleWebViewTranslator.translateItemsSync(
                items,
                englishStub,
                "en",
                Collections.emptySet(),
                null,
                () -> true,
                applied::add
        );
        assertTrue(outcome.skipped);
        assertTrue(applied.isEmpty());
        assertEquals(1, calls.get());

        // Excluded language is also skipped without translating remaining blocks.
        AtomicInteger jaCalls = new AtomicInteger();
        TranslationProvider jaStub = stubProvider("stub-ja", "ja", jaCalls, text -> "BN:" + text);
        List<ArticleWebViewTranslator.DomSegment> jaItems = Arrays.asList(
                new ArticleWebViewTranslator.DomSegment("1", "日本語タイトル"),
                new ArticleWebViewTranslator.DomSegment("2", "これは日本語の長い記事本文です。")
        );
        List<Map<String, String>> jaApplied = new ArrayList<>();
        ArticleWebViewTranslator.TranslateOutcome jaOutcome = ArticleWebViewTranslator.translateItemsSync(
                jaItems,
                jaStub,
                "bn",
                Collections.singleton("ja"),
                null,
                () -> true,
                jaApplied::add
        );
        assertTrue(jaOutcome.skipped);
        assertTrue(jaApplied.isEmpty());
        assertEquals(1, jaCalls.get());
    }

    @Test
    public void translateItemsSyncStopsBeforeWritingWhenGenerationChanges() throws Exception {
        AtomicLong activeGen = new AtomicLong(1L);
        long expectedGen = 1L;
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider cancelingStub = stubProvider("stub-cancel", "en", calls, text -> {
            // Simulate WebView released / bound to a different article after the first probe call.
            activeGen.set(2L);
            return "BN:" + text;
        });

        List<ArticleWebViewTranslator.DomSegment> items = Arrays.asList(
                new ArticleWebViewTranslator.DomSegment("1", "Title"),
                new ArticleWebViewTranslator.DomSegment("2", "This long body segment runs first as the language probe."),
                new ArticleWebViewTranslator.DomSegment("3", "Follow-up paragraph that must not be applied after release.")
        );
        List<Map<String, String>> applied = new ArrayList<>();
        ArticleWebViewTranslator.translateItemsSync(
                items,
                cancelingStub,
                "bn",
                Collections.emptySet(),
                null,
                () -> activeGen.get() == expectedGen,
                applied::add
        );
        assertTrue(applied.isEmpty());
        assertEquals(1, calls.get());
    }

    @Test
    public void translateItemsSyncEmitsMultipleBatchesAndHonorsPerArticleOverride() throws Exception {
        putBooleanSetting(ArticleTranslator.ARTICLE_AUTO_SETTING, true);
        assertTrue(ArticleTranslator.shouldTranslateArticle("2132893198662107136"));
        assertFalse(ArticleTranslator.toggleArticleTranslation("2132893198662107136"));
        assertFalse(ArticleTranslator.shouldTranslateArticle("2132893198662107136"));
        assertTrue(ArticleTranslator.toggleArticleTranslation("2132893198662107136"));
        assertTrue(ArticleTranslator.shouldTranslateArticle("2132893198662107136"));

        List<ArticleWebViewTranslator.DomSegment> manyItems = new ArrayList<>();
        for (int i = 1; i <= 11; i++) {
            manyItems.add(new ArticleWebViewTranslator.DomSegment(
                    String.valueOf(i),
                    "Paragraph number " + i + " about building automated GTM pipelines."
            ));
        }
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider provider = stubProvider("stub-multi", "en", calls, text -> "BN:" + text);
        List<Map<String, String>> batches = new ArrayList<>();
        ArticleWebViewTranslator.TranslateOutcome outcome = ArticleWebViewTranslator.translateItemsSync(
                manyItems,
                provider,
                "bn",
                Collections.emptySet(),
                null,
                () -> true,
                batch -> batches.add(new LinkedHashMap<>(batch))
        );

        assertFalse(outcome.skipped);
        assertTrue("Expected progressive multi-batch delivery", batches.size() >= 2);
        Map<String, String> all = new LinkedHashMap<>();
        for (Map<String, String> b : batches) all.putAll(b);
        assertEquals(11, all.size());
        assertEquals("BN:Paragraph number 11 about building automated GTM pipelines.", all.get("11"));
    }

    private interface TextMapper {
        String map(String input);
    }

    private static TranslationProvider stubProvider(
            String id,
            String detectedSource,
            AtomicInteger calls,
            TextMapper mapper
    ) {
        return new TranslationProvider() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public String displayName() {
                return id;
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                calls.incrementAndGet();
                if (text != null && text.contains("\n\n")) {
                    String[] parts = text.split("\n\n", -1);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < parts.length; i++) {
                        if (i > 0) sb.append("\n\n");
                        sb.append(mapper.map(parts[i]));
                    }
                    return new TranslationResult(sb.toString(), detectedSource);
                }
                return new TranslationResult(mapper.map(text), detectedSource);
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };
    }

    private static void putBooleanSetting(String key, boolean value) throws ReflectiveOperationException {
        settings().put(key, new BooleanSetting(key, value, false));
    }

    private static void clearTestSettings() throws ReflectiveOperationException {
        Map<String, Object> map = settings();
        map.remove(ArticleTranslator.ARTICLE_AUTO_SETTING);
        map.remove(PostTranslator.AUTO_SETTING);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
