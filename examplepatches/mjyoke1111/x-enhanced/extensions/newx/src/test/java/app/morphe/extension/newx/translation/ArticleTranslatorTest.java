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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class ArticleTranslatorTest {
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
    public void buildBatchesIsolatesParagraphBreaksAndSkipsAlreadyTranslated() {
        List<String> texts = Arrays.asList(
                "Title",
                "Short para 1",
                "Short para 2",
                "Multi\n\nparagraph block",
                "Short para 3"
        );
        String[] already = new String[texts.size()];
        already[0] = "Translated Title";

        List<List<Integer>> batches = ArticleTranslator.buildBatches(texts, already);
        assertEquals(3, batches.size());
        assertEquals(Arrays.asList(1, 2), batches.get(0));
        assertEquals(Collections.singletonList(3), batches.get(1));
        assertEquals(Collections.singletonList(4), batches.get(2));
    }

    @Test
    public void translateBatchUsesSingleCallWhenParagraphCountMatches() throws Exception {
        List<String> texts = Arrays.asList("Hola", "Mundo", "Adios");
        String[] output = new String[3];
        AtomicInteger batchCalls = new AtomicInteger();
        AtomicInteger singleCalls = new AtomicInteger();
        Map<String, String> cached = new HashMap<>();

        ArticleTranslator.translateBatchInto(
                Arrays.asList(0, 1, 2),
                texts,
                output,
                joined -> {
                    batchCalls.incrementAndGet();
                    return new TranslationResult("Hello\n\nWorld\n\nGoodbye", "es");
                },
                single -> {
                    singleCalls.incrementAndGet();
                    return new TranslationResult("single:" + single, "es");
                },
                (orig, res) -> cached.put(orig, res.text)
        );

        assertEquals(1, batchCalls.get());
        assertEquals(0, singleCalls.get());
        assertEquals("Hello", output[0]);
        assertEquals("World", output[1]);
        assertEquals("Goodbye", output[2]);
        assertEquals("World", cached.get("Mundo"));
    }

    @Test
    public void translateBatchFallsBackToSingleCallsWhenProviderMergesParagraphs() throws Exception {
        List<String> texts = Arrays.asList("Hola", "Mundo");
        String[] output = new String[2];
        AtomicInteger singleCalls = new AtomicInteger();

        ArticleTranslator.translateBatchInto(
                Arrays.asList(0, 1),
                texts,
                output,
                joined -> new TranslationResult("Hello World (merged)", "es"),
                single -> {
                    singleCalls.incrementAndGet();
                    return new TranslationResult("T:" + single, "es");
                },
                null
        );

        assertEquals(2, singleCalls.get());
        assertEquals("T:Hola", output[0]);
        assertEquals("T:Mundo", output[1]);
    }

    @Test
    public void normalizedEqualsIgnoresCaseAndWhitespace() {
        assertTrue(ArticleTranslator.normalizedEquals("  Hello   World ", "hello world"));
        assertFalse(ArticleTranslator.normalizedEquals("Bonjour", "Hello"));
        assertFalse(ArticleTranslator.normalizedEquals(null, "Hello"));
    }

    @Test
    public void buildBatchesIsolatesCrLfBlankLinesWhitespaceLinesAndCodeFences() {
        List<String> texts = Arrays.asList(
                "Short 1",
                "Line A\r\n\r\nLine B",
                "Line C\n   \nLine D",
                "Intro\n```java\nint x = 1;\n```",
                "Short 2"
        );
        String[] already = new String[texts.size()];

        List<List<Integer>> batches = ArticleTranslator.buildBatches(texts, already);
        assertEquals(5, batches.size());
        assertEquals(Collections.singletonList(0), batches.get(0));
        assertEquals(Collections.singletonList(1), batches.get(1));
        assertEquals(Collections.singletonList(2), batches.get(2));
        assertEquals(Collections.singletonList(3), batches.get(3));
        assertEquals(Collections.singletonList(4), batches.get(4));
    }

    @Test
    public void selectProbeIndexPrefersLongestNonMarkdownBodyOverEnglishTitle() {
        List<ArticleTranslator.SlotKind> kinds = Arrays.asList(
                ArticleTranslator.SlotKind.TITLE,
                ArticleTranslator.SlotKind.MARKDOWN_BLOCK,
                ArticleTranslator.SlotKind.TEXT_BLOCK,
                ArticleTranslator.SlotKind.TEXT_BLOCK
        );
        List<String> texts = Arrays.asList(
                "Release Notes 2026",
                "```python\nprint('very very long markdown block with lots of code')\n```",
                "短い段落",
                "これは記事本文の中で最も長い日本語の段落であり、タイトルが英語でも誤ってスキップされないようにプローブ対象になります。"
        );
        assertEquals(3, ArticleTranslator.selectProbeIndex(kinds, texts));

        // Falls back cleanly when no body text blocks exist.
        assertEquals(
                1,
                ArticleTranslator.selectProbeIndex(
                        Arrays.asList(ArticleTranslator.SlotKind.TITLE, ArticleTranslator.SlotKind.CONTENT_SUMMARY),
                        Arrays.asList("English Title", "Resumen del articulo en espanol")
                )
        );
        assertEquals(
                1,
                ArticleTranslator.selectProbeIndex(
                        Arrays.asList(ArticleTranslator.SlotKind.TITLE, ArticleTranslator.SlotKind.MARKDOWN_BLOCK),
                        Arrays.asList("English Title", "Markdown paragraph in French")
                )
        );
    }

    @Test
    public void shouldSkipDraftSkipsDraftArticlesAndEmptyIds() {
        assertTrue(ArticleTranslator.shouldSkipDraft(true, "article-123"));
        assertTrue(ArticleTranslator.shouldSkipDraft(false, ""));
        assertTrue(ArticleTranslator.shouldSkipDraft(false, null));
        assertFalse(ArticleTranslator.shouldSkipDraft(false, "article-123"));
    }

    @Test
    public void isTranslatableUsesCodePointsForSupplementaryLetters() {
        // U+20000 (CJK Unified Ideographs Extension B) requires surrogate pair handling.
        assertTrue(ArticleTranslator.isTranslatable("\uD840\uDC00"));
        assertTrue(ArticleTranslator.isTranslatable("123 abc"));
        assertFalse(ArticleTranslator.isTranslatable("1234567890"));
        assertFalse(ArticleTranslator.isTranslatable("\uD83D\uDE80\uD83D\uDD25 !!!"));
        assertFalse(ArticleTranslator.isTranslatable("   "));
        assertFalse(ArticleTranslator.isTranslatable(null));
    }

    @Test
    public void translateMarkdownPreservingCodeFencesKeepsCodeBlocksVerbatim() throws Exception {
        String markdown = "最初の説明文です。\n\n```java\nString greeting = \"こんにちは\";\nSystem.out.println(greeting);\n```\n\n次の段落です。";
        AtomicInteger calls = new AtomicInteger();

        String translated = ArticleTranslator.translateMarkdownPreservingCodeFences(
                markdown,
                prose -> {
                    calls.incrementAndGet();
                    return new TranslationResult("[TR:" + prose + "]", "ja");
                }
        );

        assertEquals(2, calls.get());
        assertEquals(
                "[TR:最初の説明文です。]\n\n```java\nString greeting = \"こんにちは\";\nSystem.out.println(greeting);\n```\n\n[TR:次の段落です。]",
                translated
        );

        // Pure fenced code block must not call the translator at all.
        AtomicInteger codeOnlyCalls = new AtomicInteger();
        String codeOnly = "```python\nprint('hello')\n```";
        assertEquals(
                codeOnly,
                ArticleTranslator.translateMarkdownPreservingCodeFences(
                        codeOnly,
                        prose -> {
                            codeOnlyCalls.incrementAndGet();
                            return new TranslationResult("BAD", "en");
                        }
                )
        );
        assertEquals(0, codeOnlyCalls.get());
    }

    @Test
    public void perArticleOverrideTogglesIndependentlyOfGlobalSetting() throws ReflectiveOperationException {
        // Global OFF: can force-translate a single article without affecting others.
        putBooleanSetting(ArticleTranslator.ARTICLE_AUTO_SETTING, false);
        assertFalse(ArticleTranslator.shouldTranslateArticle("art-1"));
        assertFalse(ArticleTranslator.isArticleShowingTranslation("art-1"));

        assertTrue(ArticleTranslator.toggleArticleTranslation("art-1"));
        assertTrue(ArticleTranslator.shouldTranslateArticle("art-1"));
        assertTrue(ArticleTranslator.isArticleShowingTranslation("art-1"));
        assertFalse(ArticleTranslator.shouldTranslateArticle("art-2"));

        assertFalse(ArticleTranslator.toggleArticleTranslation("art-1"));
        assertFalse(ArticleTranslator.shouldTranslateArticle("art-1"));

        // Global ON: can temporarily view original for one article without affecting others.
        ArticleTranslator.clearArticleOverrides();
        putBooleanSetting(ArticleTranslator.ARTICLE_AUTO_SETTING, true);
        assertTrue(ArticleTranslator.shouldTranslateArticle("art-1"));
        assertFalse(ArticleTranslator.toggleArticleTranslation("art-1"));
        assertFalse(ArticleTranslator.shouldTranslateArticle("art-1"));
        assertTrue(ArticleTranslator.shouldTranslateArticle("art-2"));

        // Clearing overrides returns the article to following the global setting.
        ArticleTranslator.clearArticleOverrides();
        assertTrue(ArticleTranslator.shouldTranslateArticle("art-1"));
    }

    @Test
    public void shouldAutoTranslatePreviewCardsFollowsArticleOrMainAutoToggle() throws ReflectiveOperationException {
        assertFalse(ArticleTranslator.shouldAutoTranslatePreviewCards());

        putBooleanSetting(ArticleTranslator.ARTICLE_AUTO_SETTING, true);
        assertTrue(ArticleTranslator.shouldAutoTranslatePreviewCards());

        putBooleanSetting(ArticleTranslator.ARTICLE_AUTO_SETTING, false);
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        assertTrue(ArticleTranslator.shouldAutoTranslatePreviewCards());
    }

    @Test
    public void translatePreviewCardFieldsTranslatesTitleAndPreviewAndPopulatesCache() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider stub = stubProvider("stub-card", "ja", calls, text -> "EN:" + text);

        ArticleTranslator.PreviewCardTranslation translated = ArticleTranslator.translatePreviewCardFields(
                stub,
                "日本語の記事タイトル",
                "これは長い記事のプレビュー本文です。",
                "en",
                Collections.emptySet()
        );

        assertNotNull(translated);
        assertEquals("EN:日本語の記事タイトル", translated.title);
        assertEquals("EN:これは長い記事のプレビュー本文です。", translated.previewText);
        assertEquals(2, calls.get());

        // Synchronous cache lookup should hit immediately without making any network calls.
        ArticleTranslator.PreviewCardTranslation cached = ArticleTranslator.buildCachedPreviewCardTranslation(
                stub,
                "日本語の記事タイトル",
                "これは長い記事のプレビュー本文です。",
                "en"
        );
        assertNotNull(cached);
        assertEquals("EN:日本語の記事タイトル", cached.title);
        assertEquals("EN:これは長い記事のプレビュー本文です。", cached.previewText);

        ArticleTranslator.PreviewCardTranslation secondRun = ArticleTranslator.translatePreviewCardFields(
                stub,
                "日本語の記事タイトル",
                "これは長い記事のプレビュー本文です。",
                "en",
                Collections.emptySet()
        );
        assertNotNull(secondRun);
        assertEquals("EN:日本語の記事タイトル", secondRun.title);
        assertEquals("EN:これは長い記事のプレビュー本文です。", secondRun.previewText);
        assertEquals(2, calls.get());
    }

    @Test
    public void translatePreviewCardFieldsSkipsTargetExcludedAndNonTranslatableCards() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider englishStub = stubProvider("stub-en", "en", calls, text -> text);

        assertNull(ArticleTranslator.translatePreviewCardFields(
                englishStub,
                "Already English",
                "Preview text in English",
                "en",
                Collections.emptySet()
        ));
        assertEquals(1, calls.get());

        AtomicInteger excludedCalls = new AtomicInteger();
        TranslationProvider jaStub = stubProvider("stub-ja", "ja", excludedCalls, text -> "EN:" + text);
        assertNull(ArticleTranslator.translatePreviewCardFields(
                jaStub,
                "日本語タイトル",
                "日本語のプレビュー",
                "en",
                Collections.singleton("ja")
        ));
        assertEquals(1, excludedCalls.get());

        AtomicInteger emptyCalls = new AtomicInteger();
        TranslationProvider unusedStub = stubProvider("stub-empty", "ja", emptyCalls, text -> "EN:" + text);
        assertNull(ArticleTranslator.translatePreviewCardFields(
                unusedStub,
                "   ",
                "12345 !!!",
                "en",
                Collections.emptySet()
        ));
        assertEquals(0, emptyCalls.get());
    }

    @Test
    public void translatePreviewCardFieldsTranslatesForeignTitleEvenWhenLongerPreviewIsEnglish() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider mixedStub = new TranslationProvider() {
            @Override
            public String id() {
                return "stub-mixed-card";
            }

            @Override
            public String displayName() {
                return "Mixed";
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                calls.incrementAndGet();
                if (text.contains("DeepSeek 1214 API release notes")) {
                    return new TranslationResult(text, "en");
                }
                return new TranslationResult("EN:" + text, "zh-CN");
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };

        ArticleTranslator.PreviewCardTranslation translated = ArticleTranslator.translatePreviewCardFields(
                mixedStub,
                "深度探索新模型免费发布",
                "DeepSeek 1214 API release notes and benchmarks for developers.",
                "en",
                Collections.emptySet()
        );
        assertNotNull(translated);
        assertEquals("EN:深度探索新模型免费发布", translated.title);
        assertEquals("DeepSeek 1214 API release notes and benchmarks for developers.", translated.previewText);
        assertEquals(2, calls.get());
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
