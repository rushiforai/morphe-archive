package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;

/** Guards video-caption auto-translation enablement, script/range/entity handling, caching, and bilingual mode. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class VideoCaptionTranslatorTest {
    @Before
    public void setUp() throws ReflectiveOperationException {
        TranslationCache.clear();
        VideoCaptionTranslator.clearStates();
        PostTranslator.clearProviderCooldownsForTest();
        PostTranslator.googleProviderForTest = null;
        PostTranslator.bingProviderForTest = null;
        PostTranslator.composeBridgeForTest = null;
        VideoCaptionTranslator.videoResultBuilderForTest = null;
        PostEntitySpanner.flatEntitySpannerForTest = null;
        Utils.reset();
        clearTestSettings();
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        Utils.reset();
        PostEntitySpanner.flatEntitySpannerForTest = null;
        PostTranslator.composeBridgeForTest = null;
        PostTranslator.googleProviderForTest = null;
        PostTranslator.bingProviderForTest = null;
        VideoCaptionTranslator.videoResultBuilderForTest = null;
        PostTranslator.clearProviderCooldownsForTest();
        VideoCaptionTranslator.clearStates();
        TranslationCache.clear();
        clearTestSettings();
    }

    @Test
    public void isEnabledRequiresMainAutoTranslateAndHonorsVideoToggle() throws ReflectiveOperationException {
        assertFalse(VideoCaptionTranslator.isEnabled());

        // Enabled automatically when main auto-translate turns on (video_auto defaults true).
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        assertTrue(VideoCaptionTranslator.isEnabled());

        // Can be disabled independently while main auto-translate remains on.
        putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, false);
        assertFalse(VideoCaptionTranslator.isEnabled());

        // Turning video_auto on without main auto-translate stays off.
        putBooleanSetting(PostTranslator.AUTO_SETTING, false);
        putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, true);
        assertFalse(VideoCaptionTranslator.isEnabled());
    }

    @Test
    public void shouldAutoTranslateVideoTextSkipsEmptyTargetAndExcluded() {
        assertFalse(VideoCaptionTranslator.shouldAutoTranslateVideoText(null, "en", Collections.emptySet()));
        assertFalse(VideoCaptionTranslator.shouldAutoTranslateVideoText("   ", "en", Collections.emptySet()));
        assertFalse(VideoCaptionTranslator.shouldAutoTranslateVideoText("Just an English caption", "en", Collections.emptySet()));

        assertTrue(VideoCaptionTranslator.shouldAutoTranslateVideoText("これは動画のキャプションです", "en", Collections.emptySet()));
        assertFalse(VideoCaptionTranslator.shouldAutoTranslateVideoText("これは動画のキャプションです", "en", Collections.singleton("ja")));
        assertTrue(VideoCaptionTranslator.shouldAutoTranslateVideoText("eSIM那步最容易卡吧", "en", Collections.emptySet()));
        assertTrue(VideoCaptionTranslator.shouldAutoTranslateVideoText(
                "¿Qué opinas sobre este nuevo video de prueba para todos?",
                "en",
                Collections.emptySet()
        ));
        assertFalse(VideoCaptionTranslator.shouldAutoTranslateVideoText(
                "¿Qué opinas sobre este nuevo video de prueba para todos?",
                "en",
                Collections.singleton("es")
        ));
    }

    @Test
    public void translateVideoTextCachesAndSupportsBilingualMode() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        TranslationProvider provider = stubProvider("video-stub", "ja", calls, text -> "This is a video caption");

        String single = VideoCaptionTranslator.translateVideoText(
                provider,
                "これは動画のキャプションです",
                "en",
                Collections.emptySet(),
                false
        );
        assertEquals("This is a video caption", single);
        assertEquals(1, calls.get());

        assertEquals(
                "This is a video caption",
                VideoCaptionTranslator.lookupCachedVideoText(provider, "これは動画のキャプションです", "en", false)
        );
        assertEquals(
                "This is a video caption\n\nこれは動画のキャプションです",
                VideoCaptionTranslator.lookupCachedVideoText(provider, "これは動画のキャプションです", "en", true)
        );

        String bilingual = VideoCaptionTranslator.translateVideoText(
                provider,
                "これは動画のキャプションです",
                "en",
                Collections.emptySet(),
                true
        );
        assertEquals("This is a video caption\n\nこれは動画のキャプションです", bilingual);
        assertEquals(1, calls.get());
    }

    @Test
    public void translateVideoTextSkipsTargetExcludedOrIdenticalResponses() throws Exception {
        AtomicInteger sameLangCalls = new AtomicInteger();
        TranslationProvider sameLangProvider = stubProvider("video-en", "en", sameLangCalls, text -> "Same");
        assertNull(VideoCaptionTranslator.translateVideoText(
                sameLangProvider,
                "これはテスト",
                "en",
                Collections.emptySet(),
                false
        ));
        assertEquals(1, sameLangCalls.get());

        AtomicInteger identicalCalls = new AtomicInteger();
        TranslationProvider identicalProvider = stubProvider("video-same", "ja", identicalCalls, text -> text);
        assertNull(VideoCaptionTranslator.translateVideoText(
                identicalProvider,
                "これはテスト",
                "en",
                Collections.emptySet(),
                false
        ));
        assertEquals(1, identicalCalls.get());

        AtomicInteger excludedCalls = new AtomicInteger();
        TranslationProvider excludedProvider = stubProvider("video-excl", "ja", excludedCalls, text -> "Translated");
        assertNull(VideoCaptionTranslator.translateVideoText(
                excludedProvider,
                "これはテスト",
                "en",
                Collections.singleton("ja"),
                false
        ));
        assertEquals(0, excludedCalls.get());
    }

    @Test
    public void translateVideoCaptionHandlesNullAndNonNullRangeAndRestoresOriginalWithoutEmptyListCollision()
            throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, true);

        TranslationProvider stubGoogle = new GoogleProvider();
        PostTranslator.googleProviderForTest = stubGoogle;
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();
            TranslationCache.put(stubGoogle, null, target, "動画1です", new TranslationResult("Video 1", "ja"));
            TranslationCache.put(stubGoogle, null, target, "動画2です", new TranslationResult("Video 2", "ja"));

            PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
            VideoCaptionTranslator.videoResultBuilderForTest = (display, origText, origRange, origEntities) -> {
                Object newRange = origRange == null ? null : "RANGE:" + display.codePointCount(0, display.length());
                return new VideoCaptionTranslator.VideoCaptionResult(display, newRange, new ArrayList<>());
            };

            // 1. Null DisplayTextRange stays null on translated result.
            List<?> origEmpty1 = Collections.emptyList();
            Object res1 = VideoCaptionTranslator.translateVideoCaption("動画1です", null, origEmpty1);
            assertNotNull(res1);
            assertEquals("Video 1", VideoCaptionTranslator.resultText(res1));
            assertNull(VideoCaptionTranslator.resultDisplayTextRange(res1));
            assertNotSame(origEmpty1, VideoCaptionTranslator.resultEntities(res1));

            // 2. Second post also using Collections.emptyList() must NOT collide with first post's ORIGINAL_BUNDLES.
            Object nonNullOrigRange = new Object();
            List<?> origEmpty2 = Collections.emptyList();
            Object res2 = VideoCaptionTranslator.translateVideoCaption("動画2です", nonNullOrigRange, origEmpty2);
            assertNotNull(res2);
            assertEquals("Video 2", VideoCaptionTranslator.resultText(res2));
            assertEquals("RANGE:7", VideoCaptionTranslator.resultDisplayTextRange(res2));
            assertNotSame(VideoCaptionTranslator.resultEntities(res1), VideoCaptionTranslator.resultEntities(res2));

            // 3. Disabling video_auto restores exact original text, range, and entity list when unwrapped.
            putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, false);
            Object restored2 = VideoCaptionTranslator.translateVideoCaption(
                    VideoCaptionTranslator.resultText(res2),
                    VideoCaptionTranslator.resultDisplayTextRange(res2),
                    VideoCaptionTranslator.resultEntities(res2)
            );
            assertNotNull(restored2);
            assertEquals("動画2です", VideoCaptionTranslator.resultText(restored2));
            assertSame(nonNullOrigRange, VideoCaptionTranslator.resultDisplayTextRange(restored2));
            assertSame(origEmpty2, VideoCaptionTranslator.resultEntities(restored2));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void translateVideoCaptionCacheHitSkipsCreatingNullStateHolder() throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, true);

        TranslationProvider stubGoogle = new GoogleProvider();
        PostTranslator.googleProviderForTest = stubGoogle;
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();
            TranslationCache.put(
                    stubGoogle, null, target, "これは動画です", new TranslationResult("Cached video", "ja")
            );

            List<Object> createdInitialValues = new ArrayList<>();
            PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(createdInitialValues);
            VideoCaptionTranslator.videoResultBuilderForTest = (display, origText, origRange, origEntities) ->
                    new VideoCaptionTranslator.VideoCaptionResult(display, null, new ArrayList<>());

            Object res = VideoCaptionTranslator.translateVideoCaption("これは動画です", null, Collections.emptyList());
            assertTrue(res instanceof VideoCaptionTranslator.VideoCaptionResult);
            assertEquals("Cached video", VideoCaptionTranslator.resultText(res));

            assertFalse(createdInitialValues.contains(null));
            assertTrue(createdInitialValues.stream().anyMatch(v -> v instanceof VideoCaptionTranslator.VideoCaptionResult));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void runVideoTranslationChecksCacheBeforePlatformClassifier() {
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
        VideoCaptionTranslator.videoResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new VideoCaptionTranslator.VideoCaptionResult(display, null, new ArrayList<>());

        TranslationProvider stubGoogle = stubProvider("google", "ja", new AtomicInteger(), t -> "G:" + t);
        TranslationProvider stubBing = stubProvider("bing", "ja", new AtomicInteger(), t -> "B:" + t);
        PostTranslator.googleProviderForTest = stubGoogle;
        PostTranslator.bingProviderForTest = stubBing;

        TranslationCache.put(stubBing, null, "en", "これは動画です", new TranslationResult("From Bing", "ja"));
        VideoCaptionTranslator.runVideoTranslationForTest(
                stubGoogle,
                "これは動画です",
                "これは動画です",
                null,
                Collections.emptyList(),
                "en",
                Collections.emptySet(),
                false
        );
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0, classifierLookups.get());

        VideoCaptionTranslator.runVideoTranslationForTest(
                stubGoogle,
                "未キャッシュの動画キャプションです",
                "未キャッシュの動画キャプションです",
                null,
                Collections.emptyList(),
                "en",
                Collections.emptySet(),
                false
        );
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, classifierLookups.get());
    }

    @Test
    public void respanFlatEntitiesHandlesNullEmptyFailSoftAndTestBridge() {
        assertTrue(PostEntitySpanner.respanFlatEntities(null, null).isEmpty());
        assertTrue(PostEntitySpanner.respanFlatEntities("", Collections.emptyList()).isEmpty());

        // Without patched Dalvik bridges on JVM, respanFlatEntities fails soft to an empty list.
        assertTrue(PostEntitySpanner.respanFlatEntities("Hello @alice #video", Collections.emptyList()).isEmpty());

        PostEntitySpanner.flatEntitySpannerForTest = (translatedText, origEntities) -> {
            PostEntitySpanner.ParsedEntities parsed = PostEntitySpanner.scan(translatedText, null);
            List<String> flat = new ArrayList<>();
            for (PostEntitySpanner.MentionSpan m : parsed.mentions) flat.add("@" + m.screenName);
            for (PostEntitySpanner.HashtagSpan h : parsed.hashtags) flat.add("#" + h.text);
            for (PostEntitySpanner.CashtagSpan c : parsed.cashtags) flat.add("$" + c.text);
            for (PostEntitySpanner.UrlSpan u : parsed.urls) flat.add(u.url);
            return flat;
        };
        List<?> respanned = PostEntitySpanner.respanFlatEntities(
                "Watch @XPulsel on #AI and $TSLA at https://example.com/clip",
                Collections.emptyList()
        );
        assertEquals(4, respanned.size());
        assertTrue(respanned.contains("@XPulsel"));
        assertTrue(respanned.contains("#AI"));
        assertTrue(respanned.contains("$TSLA"));
        assertTrue(respanned.contains("https://example.com/clip"));
    }

    @Test
    public void onPrefetchedTranslationUpdatesWaitingHolderAndFailureMarksFailedEntry()
            throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_SETTING, true);
        putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, true);
        PostTranslator.composeBridgeForTest = new InMemoryComposeBridge(new ArrayList<>());
        VideoCaptionTranslator.videoResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new VideoCaptionTranslator.VideoCaptionResult(display, "RANGE", Collections.emptyList());

        AtomicInteger calls = new AtomicInteger();
        TranslationProvider stubGoogle = stubProvider("google", "ja", calls, t -> "T:" + t);
        PostTranslator.googleProviderForTest = stubGoogle;

        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            String target = PostTranslator.resolveTargetLanguage();

            String okCaption = "これは動画のキャプションです";
            Object okHolder = VideoCaptionTranslator.registerWaitingStateForTest(
                    stubGoogle, okCaption, target, false, okCaption, null, Collections.emptyList()
            );
            VideoCaptionTranslator.onPrefetchedTranslation(
                    stubGoogle, okCaption, target, new TranslationResult("Prefetched Video Caption", "ja")
            );
            shadowOf(Looper.getMainLooper()).idle();

            Object okVal = PostTranslator.readComposeStateValue(okHolder);
            assertTrue(okVal instanceof VideoCaptionTranslator.VideoCaptionResult);
            assertEquals("Prefetched Video Caption", ((VideoCaptionTranslator.VideoCaptionResult) okVal).text);

            String failCaption = "これは失敗する動画キャプション";
            Object failHolder = VideoCaptionTranslator.registerWaitingStateForTest(
                    stubGoogle, failCaption, target, false, failCaption, null, Collections.emptyList()
            );
            VideoCaptionTranslator.onPrefetchedFailure(stubGoogle, failCaption, target);
            shadowOf(Looper.getMainLooper()).idle();

            Object failVal = PostTranslator.readComposeStateValue(failHolder);
            assertNotNull(failVal);
            assertEquals("FailedEntry", failVal.getClass().getSimpleName());
            // Within RETRY_TTL_MS, re-rendering returns null without launching a duplicate provider call.
            assertNull(VideoCaptionTranslator.translateVideoCaption(failCaption, null, Collections.emptyList()));
            assertEquals(0, calls.get());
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
        map.remove(VideoCaptionTranslator.VIDEO_AUTO_SETTING);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
