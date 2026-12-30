package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

/** Guards post text selection, bilingual formatting, auto-translate rules, poll degradation, and provider attribution. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class PostTranslatorTest {
    @Before
    public void resetCache() throws ReflectiveOperationException {
        TranslationCache.clear();
        PostTranslator.clearProviderCooldownsForTest();
        PostTranslator.availableBuilderForTest = null;
        PostTranslator.composeBridgeForTest = null;
        PostTranslator.postDetailsBridgeForTest = null;
        clearTestSettings();
    }

    @After
    public void tearDownSettings() throws ReflectiveOperationException {
        PostTranslator.clearProviderCooldownsForTest();
        PostTranslator.availableBuilderForTest = null;
        PostTranslator.composeBridgeForTest = null;
        PostTranslator.postDetailsBridgeForTest = null;
        TranslationCache.clear();
        clearTestSettings();
    }

    @Test
    public void noteTextIsNotClippedToTheCanonicalDisplayRange() {
        String note = "This is the complete note body, including every paragraph and its ending.";

        assertEquals(note, PostTranslator.selectVisibleText("This is the preview", note, 0, 20));
        assertEquals(note, PostTranslator.selectVisibleText(null, note, 0, 0));
    }

    @Test
    public void ordinaryPostKeepsItsCodePointRangeWhenNoteIsMissingOrBlank() {
        String text = "😀hello world";

        assertEquals("hello", PostTranslator.selectVisibleText(text, null, 1, 6));
        assertEquals("hello", PostTranslator.selectVisibleText(text, "   ", 1, 6));
    }

    @Test
    public void formatBilingualCombinesAndDeduplicatesCleanly() {
        assertEquals("Hello", PostTranslator.formatBilingual("Hello", "こんにちは", false));
        assertEquals("Hello\n\nこんにちは", PostTranslator.formatBilingual("Hello", "こんにちは", true));
        assertEquals("Hello world", PostTranslator.formatBilingual("Hello world", "  hello   world ", true));
        assertEquals("Original", PostTranslator.formatBilingual("", "Original", true));
    }

    @Test
    public void formatSheetContentIncludesPollsWhenPresent() {
        assertEquals("Post body", PostTranslator.formatSheetContent("Post body", Collections.emptyList()));
        assertEquals(
                "Post body\n\n• Option A\n• Option B",
                PostTranslator.formatSheetContent("Post body", Arrays.asList("Option A", "Option B"))
        );
        assertEquals(
                "• Yes\n• No",
                PostTranslator.formatSheetContent("", Arrays.asList("Yes", "No"))
        );
    }

    @Test
    public void shouldAutoTranslateChecksExcludedLanguagesAndUnicodeScriptFallback() {
        assertFalse(PostTranslator.shouldAutoTranslate("en", "Hello", Collections.emptyList(), "en-US", Collections.emptySet()));
        assertFalse(PostTranslator.shouldAutoTranslate("ja", "こんにちは", Collections.emptyList(), "en", Collections.singleton("ja")));
        assertTrue(PostTranslator.shouldAutoTranslate("ja", "こんにちは", Collections.emptyList(), "en", Collections.singleton("fr")));
        assertTrue(PostTranslator.shouldAutoTranslate("zh-CN", "你好", Collections.emptyList(), "zh-TW", Collections.emptySet()));

        // When X reports missing/und source language, fall back to Unicode script detection.
        assertTrue(PostTranslator.shouldAutoTranslate(null, "こんにちは世界", Collections.emptyList(), "en", Collections.emptySet()));
        assertFalse(PostTranslator.shouldAutoTranslate(null, "Hello world", Collections.emptyList(), "en", Collections.emptySet()));
        assertFalse(PostTranslator.shouldAutoTranslate(null, "こんにちは世界", Collections.emptyList(), "en", Collections.singleton("ja")));
        assertTrue(PostTranslator.shouldAutoTranslate(null, "", Arrays.asList("はい", "いいえ"), "en", Collections.emptySet()));
    }

    @Test
    public void shouldAutoTranslateOverridesMisTaggedMixedScriptReplies() {
        // X server often mis-tags short mixed CJK+Latin replies as "en".
        assertTrue(PostTranslator.shouldAutoTranslate("en", "eSIM那步最容易卡吧", Collections.emptyList(), "en", Collections.emptySet()));
        assertTrue(PostTranslator.shouldAutoTranslate("en", "1u成本真低", Collections.emptyList(), "en", Collections.emptySet()));
        assertTrue(PostTranslator.shouldAutoTranslate("en", "还要激活esim?", Collections.emptyList(), "en", Collections.emptySet()));
        assertTrue(PostTranslator.shouldAutoTranslate("en", "DeepSeek V4.1 Flash 1214 免费可用", Collections.emptyList(), "en", Collections.emptySet()));
        assertTrue(PostTranslator.shouldAutoTranslate(null, "eSIM那步最容易卡吧", Collections.emptyList(), "en", Collections.emptySet()));
        assertTrue(PostTranslator.shouldAutoTranslate(null, "还要激活esim?", Collections.emptyList(), "en", Collections.emptySet()));

        // Same-script foreign posts (missing or mis-tagged as target) also auto-translate.
        assertTrue(PostTranslator.shouldAutoTranslate(
                null,
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?",
                Collections.emptyList(),
                "en",
                Collections.emptySet()
        ));
        assertTrue(PostTranslator.shouldAutoTranslate(
                "en",
                "C'est une excellente mise à jour pour les utilisateurs de cette application.",
                Collections.emptyList(),
                "en",
                Collections.emptySet()
        ));

        // Pure-Han Chinese mis-tagged as excluded Japanese still overrides when Chinese is not excluded.
        assertTrue(PostTranslator.shouldAutoTranslate(
                "ja",
                "新用户福利：赠送 30 天 Plus 会员",
                Collections.emptyList(),
                "en",
                Collections.singleton("ja")
        ));

        // Pure target-language replies and explicitly excluded scripts remain skipped.
        assertFalse(PostTranslator.shouldAutoTranslate("en", "eSIM setup is easy", Collections.emptyList(), "en", Collections.emptySet()));
        assertFalse(PostTranslator.shouldAutoTranslate("en", "woah didn't expect ember 1.1 to be > argon", Collections.emptyList(), "en", Collections.emptySet()));
        assertFalse(PostTranslator.shouldAutoTranslate("en", "eSIM那步最容易卡吧", Collections.emptyList(), "en", Collections.singleton("zh")));
    }

    @Test
    public void effectiveSourceHintClearsMisTaggedSourceSoProvidersAutoDetect() {
        assertNull(PostTranslator.effectiveSourceHint("en", "eSIM那步最容易卡吧", Collections.emptyList(), "en", Collections.emptySet()));
        assertNull(PostTranslator.effectiveSourceHint("en", "1u成本真低", Collections.emptyList(), "en", Collections.emptySet()));
        assertNull(PostTranslator.effectiveSourceHint("en", "还要激活esim?", Collections.emptyList(), "en", Collections.emptySet()));
        // Pure-Han Chinese mis-tagged as Japanese clears hint so providers auto-detect Chinese.
        assertNull(PostTranslator.effectiveSourceHint("ja", "新用户福利：赠送 30 天 Plus 会员", Collections.emptyList(), "en", Collections.emptySet()));
        // Same-script foreign text mis-tagged as English clears hint.
        assertNull(PostTranslator.effectiveSourceHint(
                "en",
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?",
                Collections.emptyList(),
                "en",
                Collections.emptySet()
        ));

        assertEquals("en", PostTranslator.effectiveSourceHint("en", "Normal English reply", Collections.emptyList(), "en", Collections.emptySet()));
        assertEquals("ja", PostTranslator.effectiveSourceHint("ja", "こんにちは", Collections.emptyList(), "en", Collections.emptySet()));
        assertEquals("en", PostTranslator.effectiveSourceHint("en", "eSIM那步最容易卡吧", Collections.emptyList(), "en", Collections.singleton("zh")));
        assertNull(PostTranslator.effectiveSourceHint(null, "こんにちは", Collections.emptyList(), "en", Collections.emptySet()));
    }

    @Test
    public void shouldCreateTimelineTranslatorHonorsAutoAndNotificationsToggles() throws ReflectiveOperationException {
        assertFalse(PostTranslator.shouldCreateTimelineTranslator(false));
        assertTrue(PostTranslator.shouldCreateTimelineTranslator(true));

        putBooleanSetting(PostTranslator.NOTIFICATIONS_AUTO_SETTING, true);
        assertTrue(PostTranslator.shouldCreateTimelineTranslator(false));

        putBooleanSetting(PostTranslator.NOTIFICATIONS_AUTO_SETTING, false);
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        assertTrue(PostTranslator.shouldCreateTimelineTranslator(false));
    }

    @Test
    public void formatTimelineSourceLabelOnlyTagsPikoSynthesizedInstances() {
        Object serverGrokAvailable = new String("same-value");
        Object pikoAvailable = new String("same-value");
        PostTranslator.trackAvailable(pikoAvailable, "DeepL");

        // Native server Grok instance (even with value-equal content) must stay untouched.
        assertEquals("Japanese", PostTranslator.formatTimelineSourceLabel("Japanese", serverGrokAvailable));
        assertEquals("Japanese · DeepL", PostTranslator.formatTimelineSourceLabel("Japanese", pikoAvailable));
        // Does not double-append.
        assertEquals("Japanese · DeepL", PostTranslator.formatTimelineSourceLabel("Japanese · DeepL", pikoAvailable));

        // Blank, "und", or mis-tagged target-language labels are repaired from detected source.
        java.util.Locale previousLocale = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.US);
            Object repairedAvailable = new Object();
            PostTranslator.trackAvailable(repairedAvailable, "Google", "zh-CN");
            assertEquals("Chinese · Google", PostTranslator.formatTimelineSourceLabel("", repairedAvailable));
            assertEquals("Chinese · Google", PostTranslator.formatTimelineSourceLabel("und", repairedAvailable));
            assertEquals("Chinese · Google", PostTranslator.formatTimelineSourceLabel("English", repairedAvailable));
            assertEquals("Japanese · Google", PostTranslator.formatTimelineSourceLabel("Japanese", repairedAvailable));
        } finally {
            java.util.Locale.setDefault(previousLocale);
        }
    }

    @Test
    public void fallbackProvidersChainCoversGoogleBingAndCustomProviders() throws ReflectiveOperationException {
        List<TranslationProvider> fromGoogle = PostTranslator.fallbackProvidersFor(new GoogleProvider());
        assertEquals(1, fromGoogle.size());
        assertEquals(TranslatorConfig.BING_ID, fromGoogle.get(0).id());

        List<TranslationProvider> fromBing = PostTranslator.fallbackProvidersFor(new BingProvider());
        assertEquals(1, fromBing.size());
        assertEquals(TranslatorConfig.GOOGLE_ID, fromBing.get(0).id());

        List<TranslationProvider> fromCustom = PostTranslator.fallbackProvidersFor(new FxTwitterProvider());
        assertEquals(2, fromCustom.size());
        assertEquals(TranslatorConfig.GOOGLE_ID, fromCustom.get(0).id());
        assertEquals(TranslatorConfig.BING_ID, fromCustom.get(1).id());

        putBooleanSetting(PostTranslator.FALLBACK_GOOGLE_SETTING, false);
        assertTrue(PostTranslator.fallbackProvidersFor(new GoogleProvider()).isEmpty());
        assertTrue(PostTranslator.fallbackProvidersFor(new FxTwitterProvider()).isEmpty());
    }

    @Test
    public void safeSnapshotPollChoicesDegradesGracefullyOnMalformedOrFiveOptionPolls() {
        assertEquals(
                Arrays.asList("A", "B", "C", "D"),
                PostTranslator.safeSnapshotPollChoices(Arrays.asList("A", "B", "C", "D"))
        );
        assertTrue(PostTranslator.safeSnapshotPollChoices(Arrays.asList("1", "2", "3", "4", "5")).isEmpty());
        assertTrue(PostTranslator.safeSnapshotPollChoices(Arrays.asList("A", "   ")).isEmpty());
    }

    @Test
    public void translatePostAndPollsUsesSingleNativeBatchRequestWhenSupported() throws Exception {
        AtomicInteger batchCalls = new AtomicInteger();
        AtomicInteger textCalls = new AtomicInteger();
        TranslationProvider batchProvider = new TranslationProvider() {
            @Override
            public String id() {
                return "deepl-stub";
            }

            @Override
            public String displayName() {
                return "DeepL";
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public boolean supportsNativeBatch() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                textCalls.incrementAndGet();
                return new TranslationResult("SINGLE:" + text, "ja");
            }

            @Override
            public List<TranslationResult> translateBatch(List<String> texts, String sourceHint, String targetLanguage) {
                batchCalls.incrementAndGet();
                List<TranslationResult> results = new ArrayList<>(texts.size());
                for (String item : texts) {
                    results.add(new TranslationResult("BATCH:" + item, "ja"));
                }
                return results;
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };

        PostTranslator.PostTranslationOutput output = PostTranslator.translatePostAndPolls(
                batchProvider,
                "どちらが好き？",
                Arrays.asList("猫", "犬"),
                "ja",
                "en"
        );

        assertEquals(1, batchCalls.get());
        assertEquals(0, textCalls.get());
        assertEquals("BATCH:どちらが好き？", output.translatedText);
        assertEquals(Arrays.asList("BATCH:猫", "BATCH:犬"), output.translatedPolls);
        assertEquals("DeepL", output.providerName);
    }

    @Test
    public void circuitBreakerFailsOverOn429WithoutSleepAndRoutesDirectlyToBingDuringCooldown() throws Exception {
        AtomicInteger googleCalls = new AtomicInteger();
        AtomicInteger bingCalls = new AtomicInteger();
        AtomicBoolean failGoogle = new AtomicBoolean(true);
        AtomicBoolean googleSawFastFail = new AtomicBoolean();
        AtomicBoolean bingSawFastFail = new AtomicBoolean();

        TranslationProvider stubGoogle = new TranslationProvider() {
            @Override public String id() { return TranslatorConfig.GOOGLE_ID; }
            @Override public String displayName() { return "Google"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) throws IOException {
                googleSawFastFail.set(TranslationHttp.isFastFailActive());
                googleCalls.incrementAndGet();
                if (failGoogle.get()) {
                    throw new TranslationHttp.HttpStatusException(429, 3_000L, "rate limited");
                }
                return new TranslationResult("G:" + text, "ja");
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
                return translateText(postText, null, targetLanguage);
            }
        };
        TranslationProvider stubBing = new TranslationProvider() {
            @Override public String id() { return TranslatorConfig.BING_ID; }
            @Override public String displayName() { return "Bing"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                bingSawFastFail.set(TranslationHttp.isFastFailActive());
                bingCalls.incrementAndGet();
                return new TranslationResult("B:" + text, "ja");
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };

        PostTranslator.googleProviderForTest = stubGoogle;
        PostTranslator.bingProviderForTest = stubBing;
        long baseTime = 1_000_000L;
        PostTranslator.setClockForTest(baseTime);

        long startNs = System.nanoTime();
        PostTranslator.ProviderTextResult first = PostTranslator.translateTextCachedWithFallback(
                stubGoogle, "こんにちは", "ja", "en"
        );
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue("Expected zero-sleep fast failover on 429, took " + elapsedMs + "ms", elapsedMs < 500L);
        assertTrue(googleSawFastFail.get());
        assertFalse(bingSawFastFail.get());
        assertEquals("Bing", first.provider.displayName());
        assertEquals("B:こんにちは", first.result.text);
        assertTrue(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.GOOGLE_ID));
        assertFalse(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.BING_ID));
        assertEquals(1, googleCalls.get());
        assertEquals(1, bingCalls.get());

        assertEquals(30_000L, PostTranslator.RATE_LIMIT_COOLDOWN_MS);
        // During the 30s cooldown, requests route directly to Bing without touching Google.
        failGoogle.set(false);
        PostTranslator.setClockForTest(baseTime + 15_000L);
        List<TranslationProvider> ordered = PostTranslator.orderedProvidersForRequest(stubGoogle);
        assertEquals(Arrays.asList(stubBing, stubGoogle), ordered);

        PostTranslator.ProviderTextResult second = PostTranslator.translateTextCachedWithFallback(
                stubGoogle, "おはよう", "ja", "en"
        );
        assertEquals("Bing", second.provider.displayName());
        assertEquals("B:おはよう", second.result.text);
        assertEquals(1, googleCalls.get());
        assertEquals(2, bingCalls.get());

        // After 30s expiry, Google recovers and serves requests again.
        PostTranslator.setClockForTest(baseTime + PostTranslator.RATE_LIMIT_COOLDOWN_MS + 1L);
        assertFalse(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.GOOGLE_ID));

        PostTranslator.ProviderTextResult third = PostTranslator.translateTextCachedWithFallback(
                stubGoogle, "こんばんは", "ja", "en"
        );
        assertEquals("Google", third.provider.displayName());
        assertEquals("G:こんばんは", third.result.text);
        assertEquals(2, googleCalls.get());
        assertEquals(2, bingCalls.get());
    }

    @Test
    public void transientErrorUses10sCooldownAndBatchAndPollFailoverUsesBing() throws Exception {
        assertEquals(10_000L, PostTranslator.TRANSIENT_ERROR_COOLDOWN_MS);
        AtomicInteger googleBatchCalls = new AtomicInteger();
        AtomicInteger bingBatchCalls = new AtomicInteger();

        TranslationProvider stubGoogle = new TranslationProvider() {
            @Override public String id() { return TranslatorConfig.GOOGLE_ID; }
            @Override public String displayName() { return "Google"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) throws IOException {
                throw new IOException("socket timeout");
            }

            @Override
            public List<TranslationResult> translateBatch(List<String> texts, String sourceHint, String targetLanguage) throws IOException {
                googleBatchCalls.incrementAndGet();
                throw new TranslationHttp.HttpStatusException(429, 2_000L, "429");
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
                return translateText(postText, null, targetLanguage);
            }
        };
        TranslationProvider stubBing = new TranslationProvider() {
            @Override public String id() { return TranslatorConfig.BING_ID; }
            @Override public String displayName() { return "Bing"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                return new TranslationResult("B:" + text, "ja");
            }

            @Override
            public List<TranslationResult> translateBatch(List<String> texts, String sourceHint, String targetLanguage) {
                bingBatchCalls.incrementAndGet();
                List<TranslationResult> results = new ArrayList<>(texts.size());
                for (String item : texts) {
                    results.add(new TranslationResult("B:" + item, "ja"));
                }
                return results;
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };

        PostTranslator.googleProviderForTest = stubGoogle;
        PostTranslator.bingProviderForTest = stubBing;

        long t0 = 500_000L;
        PostTranslator.setClockForTest(t0);
        PostTranslator.recordProviderFailure(stubGoogle, new IOException("connection reset"));
        assertTrue(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.GOOGLE_ID));
        PostTranslator.setClockForTest(t0 + PostTranslator.TRANSIENT_ERROR_COOLDOWN_MS - 1L);
        assertTrue(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.GOOGLE_ID));
        PostTranslator.setClockForTest(t0 + PostTranslator.TRANSIENT_ERROR_COOLDOWN_MS);
        assertFalse(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.GOOGLE_ID));

        PostTranslator.PostTranslationOutput pollOut = PostTranslator.translatePostAndPolls(
                stubGoogle,
                "好き？",
                Arrays.asList("猫", "犬"),
                "ja",
                "en"
        );
        assertEquals("Bing", pollOut.providerName);
        assertEquals("B:好き？", pollOut.translatedText);
        assertEquals(Arrays.asList("B:猫", "B:犬"), pollOut.translatedPolls);
        assertEquals(1, googleBatchCalls.get());
        assertEquals(1, bingBatchCalls.get());
        assertTrue(PostTranslator.isProviderInCooldownForTest(TranslatorConfig.GOOGLE_ID));

        PostTranslator.ProviderBatchResult batchRes = PostTranslator.translateBatchWithFallback(
                stubGoogle,
                Arrays.asList("一つ", "二つ"),
                "ja",
                "en"
        );
        assertEquals("Bing", batchRes.provider.displayName());
        assertEquals(2, batchRes.results.size());
        assertEquals("B:一つ", batchRes.results.get(0).text);
        assertEquals("B:二つ", batchRes.results.get(1).text);
        assertEquals(1, googleBatchCalls.get());
        assertEquals(2, bingBatchCalls.get());
    }

    @Test
    public void buildCachedTimelineAvailableHitsBingFallbackAndIncludesPolls() {
        TranslationProvider google = new GoogleProvider();
        TranslationProvider bing = new BingProvider();
        PostTranslator.availableBuilderForTest = (displayText, post, polls) ->
                displayText + "|" + polls;

        TranslationCache.put(bing, "ja", "en", "こんにちは", new TranslationResult("Hello", "ja"));
        TranslationCache.put(bing, "ja", "en", "はい", new TranslationResult("Yes", "ja"));
        TranslationCache.put(bing, "ja", "en", "いいえ", new TranslationResult("No", "ja"));

        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            Object available = PostTranslator.buildCachedTimelineAvailable(
                    google,
                    new Object(),
                    "こんにちは",
                    Arrays.asList("はい", "いいえ"),
                    null,
                    "en",
                    false
            );
            assertNotNull(available);
            assertEquals("Hello|[Yes, No]", available);
            assertEquals("Bing", PostTranslator.providerNameForAvailable(available));
            assertEquals("Japanese · Bing", PostTranslator.formatTimelineSourceLabel("", available));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void translateSynchronousCacheHitSkipsLoadingAndExecutor() throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.INLINE_SETTING, true);

        TranslationProvider stubGoogle = new GoogleProvider();
        TranslationProvider stubBing = new BingProvider();
        PostTranslator.googleProviderForTest = stubGoogle;
        PostTranslator.bingProviderForTest = stubBing;

        AtomicInteger loadingCalls = new AtomicInteger();
        AtomicInteger completedCalls = new AtomicInteger();
        AtomicInteger errorCalls = new AtomicInteger();
        AtomicReference<String> deliveredText = new AtomicReference<>();
        AtomicReference<String> deliveredSource = new AtomicReference<>();

        PostTranslator.postDetailsBridgeForTest = new PostTranslator.PostDetailsBridgeForTest() {
            @Override public Object readPostModel(Object presenter) { return null; }
            @Override public String readText(Object presenter) { return "こんにちは"; }
            @Override public String readSourceLanguage(Object presenter) { return "und"; }
            @Override public List<String> readPollChoices(Object presenter) { return Collections.emptyList(); }
            @Override public Object buildEntityList(String displayText, Object postModel) { return "ENTITIES"; }
            @Override public void publishLoading(Object callback) { loadingCalls.incrementAndGet(); }

            @Override
            public void publishCompleted(
                    Object callback,
                    String displayText,
                    Object entityList,
                    List<String> translatedPolls,
                    String localizedSource
            ) {
                completedCalls.incrementAndGet();
                deliveredText.set(displayText);
                deliveredSource.set(localizedSource);
            }

            @Override public void publishError(Object callback) { errorCalls.incrementAndGet(); }
        };

        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();
            TranslationCache.put(stubBing, null, target, "こんにちは", new TranslationResult("Hello from Bing", "ja"));

            boolean handled = PostTranslator.translate(new Object(), new Object());
            assertTrue(handled);
            assertEquals(0, loadingCalls.get());
            assertEquals(1, completedCalls.get());
            assertEquals(0, errorCalls.get());
            assertEquals("Hello from Bing", deliveredText.get());
            assertEquals("Japanese · Bing", deliveredSource.get());
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void prefetchAndOnScreenBatchSizeIncreasedToTwelve() throws Exception {
        List<Integer> prefetchSizes = new ArrayList<>();
        TranslationProvider prefetchStub = new TranslationProvider() {
            @Override public String id() { return "google"; }
            @Override public String displayName() { return "Google"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                prefetchSizes.add(1);
                return new TranslationResult("T:" + text, "ja");
            }

            @Override
            public List<TranslationResult> translateBatch(List<String> texts, String sourceHint, String targetLanguage) {
                prefetchSizes.add(texts.size());
                List<TranslationResult> out = new ArrayList<>(texts.size());
                for (String item : texts) {
                    out.add(new TranslationResult("T:" + item, "ja"));
                }
                return out;
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };

        // 5 priority posts + 14 remaining "ja" posts -> batches of [5, 12, 2].
        List<PostTranslator.PrefetchPostInput> posts = new ArrayList<>();
        for (int i = 0; i < 19; i++) {
            posts.add(new PostTranslator.PrefetchPostInput("p-" + i, "テスト投稿" + i, "ja", Collections.emptyList()));
        }
        PostTranslator.prefetchBatchForTest(
                posts,
                Collections.emptyList(),
                prefetchStub,
                "en",
                false,
                Collections.emptySet(),
                Runnable::run
        );
        assertEquals(Arrays.asList(5, 12, 2), prefetchSizes);

        // Verify ON_SCREEN_BATCH_SIZE == 12 splits 14 queued items into [12, 2].
        PostTranslator.composeBridgeForTest = new PostTranslator.ComposeBridgeForTest() {
            @Override public Object createState(Object initialValue) { return new AtomicReference<>(initialValue); }
            @Override @SuppressWarnings("unchecked")
            public Object readState(Object holder) { return ((AtomicReference<Object>) holder).get(); }
            @Override @SuppressWarnings("unchecked")
            public void writeState(Object holder, Object value) { ((AtomicReference<Object>) holder).set(value); }
        };
        PostTranslator.availableBuilderForTest = (text, post, polls) -> "AVAIL:" + text;

        List<Integer> onScreenSizes = Collections.synchronizedList(new ArrayList<>());
        TranslationProvider onScreenStub = new TranslationProvider() {
            @Override public String id() { return "google"; }
            @Override public String displayName() { return "Google"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }
            @Override public TranslationResult translateText(String text, String s, String tg) {
                onScreenSizes.add(1);
                return new TranslationResult("T:" + text, "ja");
            }
            @Override public List<TranslationResult> translateBatch(List<String> texts, String s, String tg) {
                onScreenSizes.add(texts.size());
                List<TranslationResult> out = new ArrayList<>(texts.size());
                for (String item : texts) out.add(new TranslationResult("T:" + item, "ja"));
                return out;
            }
            @Override public TranslationResult translatePost(String id, String text, String tg) {
                return translateText(text, null, tg);
            }
        };
        PostTranslator.googleProviderForTest = onScreenStub;

        List<String> keys = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            String key = "batch12-" + i;
            keys.add(key);
            Object holder = PostTranslator.createComposeStateValue(null);
            PostTranslator.enqueueOnScreenBatchItemForTest(
                    PostTranslator.createOnScreenBatchItemForTest(
                            key, holder, onScreenStub, new Object(), "画面投稿" + i, "ja", "en", false
                    )
            );
        }
        shadowOf(Looper.getMainLooper()).idle();
        long deadline = System.currentTimeMillis() + 5_000L;
        while (System.currentTimeMillis() < deadline) {
            boolean anyInFlight = false;
            for (String key : keys) {
                if (PostTranslator.isTimelineInFlightForTest(key)) {
                    anyInFlight = true;
                    break;
                }
            }
            if (!anyInFlight && onScreenSizes.size() >= 2) break;
            Thread.sleep(5L);
        }
        shadowOf(Looper.getMainLooper()).idle();

        Collections.sort(onScreenSizes);
        assertEquals(Arrays.asList(2, 12), onScreenSizes);
    }

    private static void putBooleanSetting(String key, boolean value) throws ReflectiveOperationException {
        settings().put(key, new BooleanSetting(key, value, false));
    }

    private static void clearTestSettings() throws ReflectiveOperationException {
        Map<String, Object> map = settings();
        map.remove(PostTranslator.AUTO_SETTING);
        map.remove(PostTranslator.INLINE_SETTING);
        map.remove(PostTranslator.BILINGUAL_SETTING);
        map.remove(PostTranslator.NOTIFICATIONS_AUTO_SETTING);
        map.remove(PostTranslator.FALLBACK_GOOGLE_SETTING);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
