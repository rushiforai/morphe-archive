package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Looper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;

/** Guards quoted-post auto-translation enablement, script gating, caching, and bilingual mode. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class QuotedPostTranslatorTest {
    @Before
    public void setUp() throws ReflectiveOperationException {
        TranslationCache.clear();
        QuotedPostTranslator.clearStates();
        PostTranslator.clearProviderCooldownsForTest();
        PostTranslator.googleProviderForTest = null;
        PostTranslator.bingProviderForTest = null;
        PostTranslator.composeBridgeForTest = null;
        QuotedPostTranslator.quotedResultBuilderForTest = null;
        Utils.reset();
        clearTestSettings();
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        Utils.reset();
        PostTranslator.composeBridgeForTest = null;
        PostTranslator.googleProviderForTest = null;
        PostTranslator.bingProviderForTest = null;
        QuotedPostTranslator.quotedResultBuilderForTest = null;
        PostTranslator.clearProviderCooldownsForTest();
        QuotedPostTranslator.clearStates();
        TranslationCache.clear();
        clearTestSettings();
    }

    @Test
    public void isEnabledRequiresMainAutoTranslateAndHonorsQuotedToggle() throws ReflectiveOperationException {
        // Off by default when main auto-translate is off.
        assertFalse(QuotedPostTranslator.isEnabled());

        // Enabled automatically when main auto-translate turns on (quoted_auto defaults true).
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        assertTrue(QuotedPostTranslator.isEnabled());

        // Can be disabled independently while main auto-translate remains on.
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, false);
        assertFalse(QuotedPostTranslator.isEnabled());

        // Turning quoted_auto on without main auto-translate still stays off.
        putBooleanSetting(PostTranslator.AUTO_SETTING, false);
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, true);
        assertFalse(QuotedPostTranslator.isEnabled());
    }

    @Test
    public void isNestedEnabledRequiresMainAutoTranslateAndHonorsNestedToggle() throws ReflectiveOperationException {
        assertFalse(QuotedPostTranslator.isNestedEnabled());

        // Enabled automatically when main auto-translate turns on (nested_quoted_auto defaults true).
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        assertTrue(QuotedPostTranslator.isNestedEnabled());

        // Can be disabled independently while outer quoted_auto remains enabled.
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, true);
        putBooleanSetting(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING, false);
        assertTrue(QuotedPostTranslator.isEnabled());
        assertFalse(QuotedPostTranslator.isNestedEnabled());

        // Turning nested_quoted_auto on while quoted_auto is off stays enabled independently.
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, false);
        putBooleanSetting(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING, true);
        assertFalse(QuotedPostTranslator.isEnabled());
        assertTrue(QuotedPostTranslator.isNestedEnabled());

        // Turning main auto-translate off disables nested_quoted_auto regardless of sub-toggle.
        putBooleanSetting(PostTranslator.AUTO_SETTING, false);
        assertFalse(QuotedPostTranslator.isNestedEnabled());
    }

    @Test
    public void translateNestedQuotedPostHonorsNestedToggleIndependently() throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, false);
        putBooleanSetting(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING, true);

        TranslationProvider stubGoogle = new GoogleProvider();
        PostTranslator.googleProviderForTest = stubGoogle;
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();
            TranslationCache.put(
                    stubGoogle, null, target, "これはネストされた引用です",
                    new TranslationResult("Cached nested quote", "ja")
            );

            PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
            QuotedPostTranslator.quotedResultBuilderForTest = (display, origText, origRange, origEntities) ->
                    new QuotedPostTranslator.QuotedResult(display, "NESTED_RANGE", new Object());

            Object outer = QuotedPostTranslator.translateQuotedPost("これはネストされた引用です", "ORIG_RANGE", "ORIG_ENT");
            assertNull(outer);

            Object nested = QuotedPostTranslator.translateNestedQuotedPost(
                    "これはネストされた引用です",
                    "ORIG_RANGE",
                    "ORIG_ENT"
            );
            assertTrue(nested instanceof QuotedPostTranslator.QuotedResult);
            assertEquals("Cached nested quote", QuotedPostTranslator.resultText(nested));
            assertEquals("NESTED_RANGE", QuotedPostTranslator.resultDisplayTextRange(nested));

            // Disabling nested_quoted_auto restores original text, range, and entities on recomposition.
            putBooleanSetting(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING, false);
            Object restored = QuotedPostTranslator.translateNestedQuotedPost(
                    QuotedPostTranslator.resultText(nested),
                    QuotedPostTranslator.resultDisplayTextRange(nested),
                    QuotedPostTranslator.resultEntityList(nested)
            );
            assertTrue(restored instanceof QuotedPostTranslator.QuotedResult);
            assertEquals("これはネストされた引用です", QuotedPostTranslator.resultText(restored));
            assertEquals("ORIG_RANGE", QuotedPostTranslator.resultDisplayTextRange(restored));
            assertEquals("ORIG_ENT", QuotedPostTranslator.resultEntityList(restored));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void shouldAutoTranslateQuotedTextSkipsEmptyAndTargetLanguage() {
        assertFalse(QuotedPostTranslator.shouldAutoTranslateQuotedText(null, "en", Collections.emptySet()));
        assertFalse(QuotedPostTranslator.shouldAutoTranslateQuotedText("   ", "en", Collections.emptySet()));
        assertFalse(QuotedPostTranslator.shouldAutoTranslateQuotedText("Just an English quote", "en", Collections.emptySet()));
        assertFalse(QuotedPostTranslator.shouldAutoTranslateQuotedText("woah didn't expect ember 1.1 to be > argon", "en", Collections.emptySet()));

        assertTrue(QuotedPostTranslator.shouldAutoTranslateQuotedText("これは引用ポストです", "en", Collections.emptySet()));
        assertFalse(QuotedPostTranslator.shouldAutoTranslateQuotedText("これは引用ポストです", "en", Collections.singleton("ja")));
        assertTrue(QuotedPostTranslator.shouldAutoTranslateQuotedText("eSIM那步最容易卡吧", "en", Collections.emptySet()));
        assertTrue(QuotedPostTranslator.shouldAutoTranslateQuotedText("DeepSeek V4.1 Flash 1214 免费可用", "en", Collections.emptySet()));

        // Same-script foreign quoted posts (Spanish, French, Traditional Chinese -> Simplified).
        assertTrue(QuotedPostTranslator.shouldAutoTranslateQuotedText(
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?",
                "en",
                Collections.emptySet()
        ));
        assertFalse(QuotedPostTranslator.shouldAutoTranslateQuotedText(
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?",
                "en",
                Collections.singleton("es")
        ));
        assertTrue(QuotedPostTranslator.shouldAutoTranslateQuotedText(
                "C'est une excellente mise à jour pour les utilisateurs de cette application.",
                "en",
                Collections.emptySet()
        ));
        assertTrue(QuotedPostTranslator.shouldAutoTranslateQuotedText(
                "這個軟件開發團隊非常關注用戶體驗與質量",
                "zh-CN",
                Collections.emptySet()
        ));
    }

    @Test
    public void translateQuotedTextCachesAndSupportsBilingualMode() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider provider = stubProvider("quoted-stub", "ja", calls, text -> "This is a quoted post");

        String single = QuotedPostTranslator.translateQuotedText(
                provider,
                "これは引用ポストです",
                "en",
                Collections.emptySet(),
                false
        );
        assertEquals("This is a quoted post", single);
        assertEquals(1, calls.get());

        // Cached synchronous lookup should return both single and bilingual forms without extra calls.
        assertEquals(
                "This is a quoted post",
                QuotedPostTranslator.lookupCachedQuotedText(provider, "これは引用ポストです", "en", false)
        );
        assertEquals(
                "This is a quoted post\n\nこれは引用ポストです",
                QuotedPostTranslator.lookupCachedQuotedText(provider, "これは引用ポストです", "en", true)
        );

        String bilingual = QuotedPostTranslator.translateQuotedText(
                provider,
                "これは引用ポストです",
                "en",
                Collections.emptySet(),
                true
        );
        assertEquals("This is a quoted post\n\nこれは引用ポストです", bilingual);
        assertEquals(1, calls.get());
    }

    @Test
    public void translateQuotedTextSkipsTargetExcludedOrIdenticalResponses() throws Exception {
        AtomicInteger sameLangCalls = new AtomicInteger();
        TranslationProvider sameLangProvider = stubProvider("quoted-en", "en", sameLangCalls, text -> "Same");
        assertNull(QuotedPostTranslator.translateQuotedText(
                sameLangProvider,
                "これはテスト",
                "en",
                Collections.emptySet(),
                false
        ));
        assertEquals(1, sameLangCalls.get());

        AtomicInteger identicalCalls = new AtomicInteger();
        TranslationProvider identicalProvider = stubProvider("quoted-same", "ja", identicalCalls, text -> text);
        assertNull(QuotedPostTranslator.translateQuotedText(
                identicalProvider,
                "これはテスト",
                "en",
                Collections.emptySet(),
                false
        ));
        assertEquals(1, identicalCalls.get());

        // Excluded script is skipped before hitting the provider.
        AtomicInteger excludedCalls = new AtomicInteger();
        TranslationProvider excludedProvider = stubProvider("quoted-excl", "ja", excludedCalls, text -> "Translated");
        assertNull(QuotedPostTranslator.translateQuotedText(
                excludedProvider,
                "これはテスト",
                "en",
                Collections.singleton("ja"),
                false
        ));
        assertEquals(0, excludedCalls.get());
    }

    @Test
    public void extractQuotedVisibleTextHandlesNullRangeAndEntities() {
        assertNull(QuotedPostTranslator.extractQuotedVisibleText(null, null, null));
        assertEquals("", QuotedPostTranslator.extractQuotedVisibleText("", null, null));
        assertEquals(
                "Quoted body",
                QuotedPostTranslator.extractQuotedVisibleText("  Quoted body  ", null, null)
        );
    }

    @Test
    public void lookupCachedQuotedTextHitsFallbackProvider() {
        TranslationProvider google = new GoogleProvider();
        TranslationProvider bing = new BingProvider();
        TranslationCache.put(bing, null, "en", "これは引用ポストです", new TranslationResult("Bing quote", "ja"));

        assertEquals(
                "Bing quote",
                QuotedPostTranslator.lookupCachedQuotedText(google, "これは引用ポストです", "en", false)
        );
        assertEquals(
                "Bing quote\n\nこれは引用ポストです",
                QuotedPostTranslator.lookupCachedQuotedText(google, "これは引用ポストです", "en", true)
        );
    }

    @Test
    public void translateQuotedPostCacheHitSkipsCreatingNullStateHolder() throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, true);

        TranslationProvider stubGoogle = new GoogleProvider();
        PostTranslator.googleProviderForTest = stubGoogle;
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();
            TranslationCache.put(
                    stubGoogle, null, target, "これは引用ポストです", new TranslationResult("Cached quote", "ja")
            );

            List<Object> createdInitialValues = new ArrayList<>();
            PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(createdInitialValues);
            QuotedPostTranslator.quotedResultBuilderForTest = (display, origText, origRange, origEntities) ->
                    new QuotedPostTranslator.QuotedResult(display, "RANGE", "ENTITIES");

            Object res = QuotedPostTranslator.translateQuotedPost("これは引用ポストです", null, null);
            assertTrue(res instanceof QuotedPostTranslator.QuotedResult);
            assertEquals("Cached quote", ((QuotedPostTranslator.QuotedResult) res).text);

            // First created state may be the quoted epoch Long; the post state itself must be non-null QuotedResult.
            assertFalse(createdInitialValues.contains(null));
            assertTrue(createdInitialValues.stream().anyMatch(v -> v instanceof QuotedPostTranslator.QuotedResult));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void runQuotedTranslationChecksCacheBeforePlatformClassifier() {
        AtomicInteger classifierLookups = new AtomicInteger();
        Context spyContext = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override
            public Object getSystemService(String name) {
                if (Context.TEXT_CLASSIFICATION_SERVICE.equals(name)) {
                    classifierLookups.incrementAndGet();
                }
                return super.getSystemService(name);
            }
        };
        Utils.setContext(spyContext);

        PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
        QuotedPostTranslator.quotedResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new QuotedPostTranslator.QuotedResult(display, "RANGE", "ENTITIES");

        TranslationProvider stubGoogle = stubProvider("google", "ja", new AtomicInteger(), t -> "G:" + t);
        TranslationProvider stubBing = stubProvider("bing", "ja", new AtomicInteger(), t -> "B:" + t);
        PostTranslator.googleProviderForTest = stubGoogle;
        PostTranslator.bingProviderForTest = stubBing;

        // 1. Cache hit (even on Bing fallback) must skip platform classifier IPC completely.
        TranslationCache.put(stubBing, null, "en", "これは引用です", new TranslationResult("From Bing", "ja"));
        QuotedPostTranslator.runQuotedTranslationForTest(
                stubGoogle,
                "これは引用です",
                "これは引用です",
                null,
                null,
                "en",
                Collections.emptySet(),
                false
        );
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0, classifierLookups.get());

        // 2. Cache miss invokes the platform classifier off the UI thread.
        QuotedPostTranslator.runQuotedTranslationForTest(
                stubGoogle,
                "未キャッシュの文章です",
                "未キャッシュの文章です",
                null,
                null,
                "en",
                Collections.emptySet(),
                false
        );
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, classifierLookups.get());
    }

    @Test
    public void onPrefetchedTranslationUpdatesWaitingStateHolderAcrossFallback() {
        PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
        QuotedPostTranslator.quotedResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new QuotedPostTranslator.QuotedResult(display, "RANGE", "ENTITIES");

        TranslationProvider stubGoogle = stubProvider("google", "ja", new AtomicInteger(), t -> t);
        TranslationProvider stubBing = stubProvider("bing", "ja", new AtomicInteger(), t -> t);
        PostTranslator.googleProviderForTest = stubGoogle;
        PostTranslator.bingProviderForTest = stubBing;

        Object waitingHolder = QuotedPostTranslator.registerWaitingStateForTest(
                stubGoogle,
                "これは引用です",
                "en",
                false,
                "これは引用です",
                null,
                null
        );
        assertNull(PostTranslator.readComposeStateValue(waitingHolder));

        QuotedPostTranslator.onPrefetchedTranslation(
                stubBing,
                "これは引用です",
                "en",
                new TranslationResult("Prefetched Bing Quote", "ja")
        );
        shadowOf(Looper.getMainLooper()).idle();

        Object updated = PostTranslator.readComposeStateValue(waitingHolder);
        assertNotNull(updated);
        assertTrue(updated instanceof QuotedPostTranslator.QuotedResult);
        assertEquals("Prefetched Bing Quote", ((QuotedPostTranslator.QuotedResult) updated).text);
    }

    @Test
    public void onScreenBatchingCoalescesMultipleQuotesIntoSingleBatchCall() throws Exception {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, true);
        PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
        QuotedPostTranslator.quotedResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new QuotedPostTranslator.QuotedResult(display, "RANGE", "ENTITIES");

        AtomicInteger singleCalls = new AtomicInteger();
        List<Integer> batchSizes = Collections.synchronizedList(new ArrayList<>());
        TranslationProvider batchProvider = new TranslationProvider() {
            @Override public String id() { return "google"; }
            @Override public String displayName() { return "Google"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }
            @Override public boolean supportsMixedLanguageBatch() { return true; }
            @Override public TranslationResult translateText(String text, String s, String tg) {
                singleCalls.incrementAndGet();
                return new TranslationResult("T:" + text, "ja");
            }
            @Override public List<TranslationResult> translateBatch(List<String> texts, String s, String tg) {
                batchSizes.add(texts.size());
                List<TranslationResult> out = new ArrayList<>(texts.size());
                for (String t : texts) out.add(new TranslationResult("T:" + t, "ja"));
                return out;
            }
            @Override public TranslationResult translatePost(String id, String text, String tg) {
                return translateText(text, null, tg);
            }
        };
        PostTranslator.googleProviderForTest = batchProvider;

        List<String> texts = java.util.Arrays.asList("第一条引用内容", "二番目の引用テキスト", "세 번째 인용 글");
        for (String t : texts) {
            assertNull(QuotedPostTranslator.translateQuotedPost(t, null, null));
        }

        // Flush frame-boundary batch coalescer -> runs single 3-item batch on QUOTED_EXECUTOR.
        shadowOf(Looper.getMainLooper()).idle();
        long deadline = System.currentTimeMillis() + 5_000L;
        while (System.currentTimeMillis() < deadline && batchSizes.isEmpty()) {
            Thread.sleep(5L);
        }
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals(0, singleCalls.get());
        assertEquals(Collections.singletonList(3), batchSizes);

        for (String t : texts) {
            Object ready = QuotedPostTranslator.translateQuotedPost(t, null, null);
            assertTrue(ready instanceof QuotedPostTranslator.QuotedResult);
            assertEquals("T:" + t, ((QuotedPostTranslator.QuotedResult) ready).text);
        }
    }

    @Test
    public void skipsDuplicateRequestWhenPrefetchActiveAndRecoversOnPrefetchFailure() throws Exception {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, true);
        putBooleanSetting(PostTranslator.FALLBACK_GOOGLE_SETTING, false);
        PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
        QuotedPostTranslator.quotedResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new QuotedPostTranslator.QuotedResult(display, "RANGE", "ENTITIES");

        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger providerCalls = new AtomicInteger();
        TranslationProvider failingGated = new TranslationProvider() {
            @Override public String id() { return "google"; }
            @Override public String displayName() { return "Google"; }
            @Override public boolean supportsText() { return true; }
            @Override public boolean supportsNativeBatch() { return true; }
            @Override public TranslationResult translateText(String text, String s, String tg) throws java.io.IOException {
                providerCalls.incrementAndGet();
                entered.countDown();
                try {
                    release.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                throw new java.io.IOException("simulated error");
            }
            @Override public TranslationResult translatePost(String id, String text, String tg) throws java.io.IOException {
                return translateText(text, null, tg);
            }
        };
        PostTranslator.googleProviderForTest = failingGated;

        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();
            String qText = "これはプリフェッチ引用テストです";
            Thread bg = new Thread(() -> PostTranslator.prefetchBatchForTest(
                    Collections.emptyList(),
                    Collections.singletonList(qText),
                    failingGated,
                    target,
                    false,
                    Collections.emptySet(),
                    Runnable::run
            ));
            bg.start();
            assertTrue(entered.await(5, TimeUnit.SECONDS));
            assertTrue(PostTranslator.isTextPrefetchActive(failingGated, qText, target));

            // On-screen quote render sees active prefetch -> 0 duplicate provider calls.
            assertNull(QuotedPostTranslator.translateQuotedPost(qText, null, null));
            shadowOf(Looper.getMainLooper()).idle();
            assertEquals(1, providerCalls.get());

            // Release prefetch to fail -> waiting quoted holder records FailedEntry and avoids retrying immediately.
            release.countDown();
            bg.join(5_000L);
            shadowOf(Looper.getMainLooper()).idle();

            assertNull(QuotedPostTranslator.translateQuotedPost(qText, null, null));
            shadowOf(Looper.getMainLooper()).idle();
            assertEquals(1, providerCalls.get());
        } finally {
            Locale.setDefault(previous);
        }
    }

    private static final class InMemoryComposeBridge implements PostTranslator.ComposeBridgeForTest {
        private final List<Object> createdInitialValues;

        InMemoryComposeBridge(List<Object> createdInitialValues) {
            this.createdInitialValues = createdInitialValues;
        }

        @Override
        public Object createState(Object initialValue) {
            createdInitialValues.add(initialValue);
            return new AtomicReference<>(initialValue);
        }

        @Override
        @SuppressWarnings("unchecked")
        public Object readState(Object holder) {
            return ((AtomicReference<Object>) holder).get();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void writeState(Object holder, Object value) {
            ((AtomicReference<Object>) holder).set(value);
        }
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
        map.remove(PostTranslator.AUTO_SETTING);
        map.remove(PostTranslator.BILINGUAL_SETTING);
        map.remove(PostTranslator.FALLBACK_GOOGLE_SETTING);
        map.remove(QuotedPostTranslator.QUOTED_AUTO_SETTING);
        map.remove(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
