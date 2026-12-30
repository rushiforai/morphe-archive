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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;

/**
 * Verifies the master {@code newx.translation.auto_all} switch across every translation surface
 * and {@link VideoCaptionTranslator#translateBioCaption(String, Object, java.util.List)}.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class AutoTranslateEverywhereTest {

    @Before
    public void setUp() throws ReflectiveOperationException {
        TranslationCache.clear();
        VideoCaptionTranslator.clearStates();
        ArticleTranslator.clearArticleOverrides();
        PostTranslator.clearProviderCooldownsForTest();
        PostTranslator.googleProviderForTest = null;
        PostTranslator.bingProviderForTest = null;
        PostTranslator.composeBridgeForTest = null;
        VideoCaptionTranslator.videoResultBuilderForTest = null;
        Utils.reset();
        clearTestSettings();
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        Utils.reset();
        PostTranslator.composeBridgeForTest = null;
        PostTranslator.googleProviderForTest = null;
        PostTranslator.bingProviderForTest = null;
        VideoCaptionTranslator.videoResultBuilderForTest = null;
        PostTranslator.clearProviderCooldownsForTest();
        ArticleTranslator.clearArticleOverrides();
        VideoCaptionTranslator.clearStates();
        TranslationCache.clear();
        clearTestSettings();
    }

    @Test
    public void masterSwitchOffLeavesAllSectionDefaultsUnchanged() throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_ALL_SETTING, false);

        assertFalse(PostTranslator.autoTranslateAllEnabled());
        assertFalse(PostTranslator.autoTranslateEnabled());
        assertFalse(PostTranslator.communityNotesAutoTranslateEnabled());
        assertFalse(PostTranslator.bioAutoTranslateEnabled());
        assertFalse(PostTranslator.notificationsAutoTranslateEnabled());
        assertFalse(QuotedPostTranslator.isEnabled());
        assertFalse(QuotedPostTranslator.isNestedEnabled());
        assertFalse(VideoCaptionTranslator.isEnabled());
        assertFalse(ArticleTranslator.articleAutoTranslateEnabled());
        assertFalse(DmTranslator.dmAutoTranslateEnabled());
    }

    @Test
    public void masterSwitchOnEnablesEveryTranslationSurfaceEvenWhenSubTogglesOff()
            throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_SETTING, false);
        putBooleanSetting(QuotedPostTranslator.QUOTED_AUTO_SETTING, false);
        putBooleanSetting(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING, false);
        putBooleanSetting(VideoCaptionTranslator.VIDEO_AUTO_SETTING, false);
        putBooleanSetting(ArticleTranslator.ARTICLE_AUTO_SETTING, false);
        putBooleanSetting(DmTranslator.DM_AUTO_SETTING, false);
        putBooleanSetting(PostTranslator.COMMUNITY_NOTES_AUTO_SETTING, false);
        putBooleanSetting(PostTranslator.BIO_AUTO_SETTING, false);
        putBooleanSetting(PostTranslator.NOTIFICATIONS_AUTO_SETTING, false);

        putBooleanSetting(PostTranslator.AUTO_ALL_SETTING, true);

        assertTrue(PostTranslator.autoTranslateAllEnabled());
        assertTrue(PostTranslator.autoTranslateEnabled());
        assertTrue(PostTranslator.communityNotesAutoTranslateEnabled());
        assertTrue(PostTranslator.bioAutoTranslateEnabled());
        assertTrue(PostTranslator.notificationsAutoTranslateEnabled());
        assertTrue(QuotedPostTranslator.isEnabled());
        assertTrue(QuotedPostTranslator.isNestedEnabled());
        assertTrue(VideoCaptionTranslator.isEnabled());
        assertTrue(ArticleTranslator.articleAutoTranslateEnabled());
        assertTrue(DmTranslator.dmAutoTranslateEnabled());

        assertTrue(PostTranslator.inlineEnabled());
        assertTrue(PostTranslator.shouldShowButton(false));
        assertTrue(PostTranslator.shouldEnableFeature(false));
        assertTrue(PostTranslator.shouldCreateTimelineTranslator(false));
        assertTrue(PostTranslator.overrideSurfaceFeatureFlag(
                "grok_translations_community_note_auto_translation_is_enabled", false));
        assertTrue(PostTranslator.overrideSurfaceFeatureFlag(
                "grok_translations_android_bio_auto_translation_is_enabled", false));
        assertTrue(ArticleTranslator.shouldTranslateArticle("123"));
    }

    @Test
    public void masterSwitchStillRespectsPerArticleOriginalOverride() throws ReflectiveOperationException {
        putBooleanSetting(PostTranslator.AUTO_ALL_SETTING, true);

        assertTrue(ArticleTranslator.shouldTranslateArticle("42"));
        assertFalse(ArticleTranslator.toggleArticleTranslation("42"));
        assertFalse(ArticleTranslator.shouldTranslateArticle("42"));
        assertTrue(ArticleTranslator.toggleArticleTranslation("42"));
        assertTrue(ArticleTranslator.shouldTranslateArticle("42"));
    }

    @Test
    public void translateBioCaptionHonorsBioToggleAndMasterSwitch() throws Exception {
        String bioText = "日本語のプロフィール自己紹介です";
        PostTranslator.composeBridgeForTest = new InMemoryComposeBridge();
        VideoCaptionTranslator.videoResultBuilderForTest = (display, origText, origRange, origEntities) ->
                new VideoCaptionTranslator.VideoCaptionResult(display, origRange, new ArrayList<>());

        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger calls = new AtomicInteger();
        PostTranslator.googleProviderForTest = new TranslationProvider() {
            @Override
            public String id() {
                return "bio-stub";
            }

            @Override
            public String displayName() {
                return "bio-stub";
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                calls.incrementAndGet();
                latch.countDown();
                return new TranslationResult("Japanese profile bio", "ja");
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return translateText(postText, null, targetLanguage);
            }
        };

        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);

            // Both off -> untouched.
            assertNull(VideoCaptionTranslator.translateBioCaption(bioText, null, Collections.emptyList()));
            assertEquals(0, calls.get());

            // Master switch on (even with bio_auto explicitly false) -> translates via stub provider.
            putBooleanSetting(PostTranslator.BIO_AUTO_SETTING, false);
            putBooleanSetting(PostTranslator.AUTO_ALL_SETTING, true);

            assertNull(VideoCaptionTranslator.translateBioCaption(bioText, null, Collections.emptyList()));
            assertTrue(latch.await(5, TimeUnit.SECONDS));

            Object res = null;
            for (int i = 0; i < 50; i++) {
                shadowOf(Looper.getMainLooper()).idle();
                res = VideoCaptionTranslator.translateBioCaption(bioText, null, Collections.emptyList());
                if (res != null) break;
                Thread.sleep(10L);
            }
            assertNotNull(res);
            assertEquals("Japanese profile bio", VideoCaptionTranslator.resultText(res));
            assertEquals(1, calls.get());

            // Turning master off & bio_auto on keeps cached translated bio working.
            putBooleanSetting(PostTranslator.AUTO_ALL_SETTING, false);
            putBooleanSetting(PostTranslator.BIO_AUTO_SETTING, true);
            Object bioOnlyRes = VideoCaptionTranslator.translateBioCaption(bioText, null, Collections.emptyList());
            assertNotNull(bioOnlyRes);
            assertEquals("Japanese profile bio", VideoCaptionTranslator.resultText(bioOnlyRes));

            // Turning both off restores original bio text when unwrapping a previously translated bundle.
            putBooleanSetting(PostTranslator.BIO_AUTO_SETTING, false);
            Object restored = VideoCaptionTranslator.translateBioCaption(
                    VideoCaptionTranslator.resultText(bioOnlyRes),
                    VideoCaptionTranslator.resultDisplayTextRange(bioOnlyRes),
                    VideoCaptionTranslator.resultEntities(bioOnlyRes)
            );
            assertNotNull(restored);
            assertEquals(bioText, VideoCaptionTranslator.resultText(restored));
        } finally {
            Locale.setDefault(previous);
        }
    }

    private static final class InMemoryComposeBridge implements PostTranslator.ComposeBridgeForTest {
        @Override
        public Object createState(Object initialValue) {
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

    private static void putBooleanSetting(String key, boolean value) throws ReflectiveOperationException {
        settings().put(key, new BooleanSetting(key, value, false));
    }

    private static void clearTestSettings() throws ReflectiveOperationException {
        Map<String, Object> map = settings();
        map.remove(PostTranslator.AUTO_ALL_SETTING);
        map.remove(PostTranslator.AUTO_SETTING);
        map.remove(PostTranslator.FALLBACK_GOOGLE_SETTING);
        map.remove(PostTranslator.BILINGUAL_SETTING);
        map.remove(PostTranslator.COMMUNITY_NOTES_AUTO_SETTING);
        map.remove(PostTranslator.BIO_AUTO_SETTING);
        map.remove(PostTranslator.NOTIFICATIONS_AUTO_SETTING);
        map.remove(QuotedPostTranslator.QUOTED_AUTO_SETTING);
        map.remove(QuotedPostTranslator.NESTED_QUOTED_AUTO_SETTING);
        map.remove(VideoCaptionTranslator.VIDEO_AUTO_SETTING);
        map.remove(ArticleTranslator.ARTICLE_AUTO_SETTING);
        map.remove(DmTranslator.DM_AUTO_SETTING);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
