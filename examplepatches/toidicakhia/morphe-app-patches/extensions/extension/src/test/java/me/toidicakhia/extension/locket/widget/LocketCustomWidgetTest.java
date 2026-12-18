package me.toidicakhia.extension.locket.widget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import android.graphics.Bitmap;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

class LocketCustomWidgetTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetState(prefs);
    }

    @AfterEach
    void tearDown() throws Exception {
        resetState(null);
    }

    @Test
    void testBlurParamsClamping() {
        int[] low = LocketCustomWidget.computeBlurParams(0);
        assertEquals(3, low.length);
        assertEquals(128, low[0]);
        assertEquals(4, low[1]);
        assertEquals(48 + Math.round((20 / 100.0f) * 64.0f), low[2]);

        int[] mid = LocketCustomWidget.computeBlurParams(70);
        assertEquals(96, mid[0]);
        assertEquals(7, mid[1]);
        assertEquals(48 + Math.round((70 / 100.0f) * 64.0f), mid[2]);

        int[] high = LocketCustomWidget.computeBlurParams(100);
        assertEquals(72, high[0]);
        assertEquals(10, high[1]);
        assertEquals(48 + Math.round((100 / 100.0f) * 64.0f), high[2]);

        int[] over = LocketCustomWidget.computeBlurParams(250);
        assertEquals(72, over[0]);
        assertEquals(10, over[1]);
        assertEquals(high[2], over[2]);
    }

    @Test
    void testBoxBlurPassSmoothsImpulseAndPreservesAlpha() {
        int w = 9;
        int h = 9;
        int[] pixels = new int[w * h];
        int[] scratch = new int[w * h];
        int[] expectedAlphas = new int[w * h];

        for (int i = 0; i < pixels.length; i++) {
            int alpha = ((i * 17 + 0x20) & 0xFF) << 24;
            expectedAlphas[i] = alpha;
            pixels[i] = alpha;
        }
        int center = 4 * w + 4;
        pixels[center] = expectedAlphas[center] | 0x00FFFFFF;

        LocketCustomWidget.boxBlurPass(pixels, scratch, w, h, 2);

        int centerR = (pixels[center] >> 16) & 0xFF;
        int centerG = (pixels[center] >> 8) & 0xFF;
        int centerB = pixels[center] & 0xFF;
        assertTrue(centerR > 0 && centerR < 255, "center red should spread cleanly: " + centerR);
        assertEquals(centerR, centerG);
        assertEquals(centerR, centerB);

        int neighbor = 4 * w + 5;
        int neighborR = (pixels[neighbor] >> 16) & 0xFF;
        assertTrue(neighborR > 0, "adjacent pixel should receive blurred energy");
        assertEquals(centerR, neighborR, "box filter should spread uniformly within radius");

        int corner = 0;
        assertEquals(0, pixels[corner] & 0x00FFFFFF, "far corner outside radius should remain 0");

        for (int i = 0; i < pixels.length; i++) {
            assertEquals(expectedAlphas[i], pixels[i] & 0xFF000000,
                    "alpha channel must be preserved at pixel " + i);
        }
    }

    @Test
    void testTransformFailOpenOnNullOrUnknownObject() {
        assertNull(LocketCustomWidget.transformPresentation(null, null));
        assertNull(LocketCustomWidget.transformImages(null, null));

        Object unknownPresentation = new Object();
        Object unknownImages = new Object();
        assertSame(unknownPresentation,
                LocketCustomWidget.transformPresentation(null, unknownPresentation));
        assertSame(unknownImages,
                LocketCustomWidget.transformImages(null, unknownImages));

        // Even when the patch is active, unknown model classes must fail open without throwing.
        LocketSettings.markCustomWidgetPatchApplied();
        assertSame(unknownPresentation,
                LocketCustomWidget.transformPresentation(null, unknownPresentation));
        assertSame(unknownImages,
                LocketCustomWidget.transformImages(null, unknownImages));
    }

    @Test
    void testTransformPresentationMasksFieldsAndRespectsNonNullStrings() {
        LocketSettings.markCustomWidgetPatchApplied();
        prefs.edit()
                .putBoolean(LocketSettings.WIDGET_HIDE_CAPTIONS.key(), true)
                .putBoolean(LocketSettings.WIDGET_HIDE_SENDER_AVATAR.key(), true)
                .putBoolean(LocketSettings.WIDGET_HIDE_BADGES.key(), true)
                .putBoolean(LocketSettings.WIDGET_HIDE_FRAME.key(), true)
                .putBoolean(LocketSettings.WIDGET_PRIVACY_BLUR.key(), false)
                .apply();

        FakeCaption richCaption = new FakeCaption();
        FakeCampaign campaign = new FakeCampaign();
        FakeMlg origView = new FakeMlg(
                "moment-1", "uid-1", "Akira", "photo-url", "Hello world",
                richCaption, true, 9, 5, 12, 123456L
        );
        FakeWig orig = new FakeWig(
                origView, true, FakeCig.PINK, true, 3, campaign, "Rewind", 2
        );

        Object transformedObj = LocketCustomWidget.transformPresentation(null, orig);
        assertNotSame(orig, transformedObj);
        FakeWig transformed = (FakeWig) transformedObj;
        assertSame(FakeCig.c, transformed.c);
        assertFalse(transformed.d);
        assertEquals(3, transformed.e);
        assertNull(transformed.f);
        assertEquals("Rewind", transformed.g);
        assertEquals(2, transformed.h);

        FakeMlg view = transformed.a;
        assertNotSame(origView, view);
        assertEquals("moment-1", view.a);
        assertEquals("uid-1", view.b);
        assertEquals("", view.c);
        assertEquals("photo-url", view.d);
        assertEquals("", view.e);
        assertNull(view.f);
        assertTrue(view.g);
        assertEquals(0, view.h);
        assertEquals(0, view.i);
        assertEquals(0, view.j);
        assertEquals(Long.valueOf(123456L), view.k);
    }

    @Test
    void testTransformPresentationBlurForcesHideCaptionsAndAvatarAndRespectsPause() {
        LocketSettings.markCustomWidgetPatchApplied();
        prefs.edit()
                .putBoolean(LocketSettings.WIDGET_HIDE_CAPTIONS.key(), false)
                .putBoolean(LocketSettings.WIDGET_HIDE_SENDER_AVATAR.key(), false)
                .putBoolean(LocketSettings.WIDGET_HIDE_BADGES.key(), false)
                .putBoolean(LocketSettings.WIDGET_HIDE_FRAME.key(), false)
                .putBoolean(LocketSettings.WIDGET_PRIVACY_BLUR.key(), true)
                .apply();

        FakeCampaign campaign = new FakeCampaign();
        FakeMlg origView = new FakeMlg(
                "m", "u", "Sender", "url", "Secret caption",
                new FakeCaption(), false, 4, 2, 7, 99L
        );
        FakeWig orig = new FakeWig(
                origView, true, FakeCig.PINK, true, 1, campaign, null, 0
        );

        FakeWig blurred = (FakeWig) LocketCustomWidget.transformPresentation(null, orig);
        assertEquals("", blurred.a.c);
        assertEquals("", blurred.a.e);
        assertNull(blurred.a.f);
        // Badges & frame remain preserved when only privacy blur is ON.
        assertEquals(4, blurred.a.h);
        assertEquals(2, blurred.a.i);
        assertEquals(7, blurred.a.j);
        assertTrue(blurred.d);
        assertSame(FakeCig.PINK, blurred.c);
        assertSame(campaign, blurred.f);

        // When paused, returns original instance untouched.
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        assertSame(orig, LocketCustomWidget.transformPresentation(null, orig));
    }

    @Test
    void testTransformImagesClearsCampaignsWhenHideFrameEnabled() {
        LocketSettings.markCustomWidgetPatchApplied();
        prefs.edit()
                .putBoolean(LocketSettings.WIDGET_HIDE_CAPTIONS.key(), false)
                .putBoolean(LocketSettings.WIDGET_HIDE_SENDER_AVATAR.key(), false)
                .putBoolean(LocketSettings.WIDGET_HIDE_FRAME.key(), true)
                .putBoolean(LocketSettings.WIDGET_PRIVACY_BLUR.key(), false)
                .apply();

        Map<String, Object> campaigns = Collections.singletonMap("promo", new Object());
        FakeKig orig = new FakeKig(null, null, null, null, campaigns);

        FakeKig transformed = (FakeKig) LocketCustomWidget.transformImages(null, orig);
        assertNotSame(orig, transformed);
        assertTrue(transformed.e.isEmpty());

        // When all image flags are off, returns original instance untouched.
        prefs.edit().putBoolean(LocketSettings.WIDGET_HIDE_FRAME.key(), false).apply();
        assertSame(orig, LocketCustomWidget.transformImages(null, orig));
    }

    private static void resetState(SharedPreferences mockPrefs) throws Exception {
        setStaticField(LocketPreferences.class, "appContext", null);
        setStaticField(LocketPreferences.class, "cachedPreferences", mockPrefs);
        LocketSettings.unmarkApplied("customWidget");
        setStaticField(LocketCustomWidget.class, "cachedPresentationHandles", null);
        setStaticField(LocketCustomWidget.class, "cachedImagesHandles", null);
    }

    private static void setStaticField(Class<?> cls, String name, Object value) throws Exception {
        Field field = cls.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private enum FakeCig {
        NONE,
        PINK;

        static final FakeCig c = NONE;
    }

    private static final class FakeCaption {
    }

    private static final class FakeCampaign {
    }

    private static final class FakeMlg {
        final String a;
        final String b;
        final String c;
        final String d;
        final String e;
        final FakeCaption f;
        final boolean g;
        final int h;
        final int i;
        final int j;
        final Long k;

        FakeMlg(String a, String b, String c, String d, String e, FakeCaption f,
                boolean g, int h, int i, int j, Long k) {
            Objects.requireNonNull(c, "Lttg.c is non-null in Locket 2.5.2");
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
            this.g = g;
            this.h = h;
            this.i = i;
            this.j = j;
            this.k = k;
        }
    }

    private static final class FakeWig {
        final FakeMlg a;
        final boolean b;
        final FakeCig c;
        final boolean d;
        final int e;
        final FakeCampaign f;
        final String g;
        final int h;

        FakeWig(FakeMlg a, boolean b, FakeCig c, boolean d, int e,
                FakeCampaign f, String g, int h) {
            Objects.requireNonNull(c, "Ljqg.c is non-null in Locket 2.5.1");
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
            this.g = g;
            this.h = h;
        }
    }

    private static final class FakeKig {
        final Bitmap a;
        final Bitmap b;
        final Bitmap c;
        final Bitmap d;
        final Map<?, ?> e;

        FakeKig(Bitmap a, Bitmap b, Bitmap c, Bitmap d, Map<?, ?> e) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
        }
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = values.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = values.get(key);
            return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = values.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = values.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = values.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = values.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new InMemoryEditor(values);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
        }
    }

    private static final class InMemoryEditor implements SharedPreferences.Editor {
        private final Map<String, Object> target;
        private final Map<String, Object> staged = new HashMap<>();
        private final Set<String> removals = new HashSet<>();
        private boolean clear;

        InMemoryEditor(Map<String, Object> target) {
            this.target = target;
        }

        @Override
        public SharedPreferences.Editor putString(String key, String value) {
            if (value == null) {
                removals.add(key);
            } else {
                staged.put(key, value);
                removals.remove(key);
            }
            return this;
        }

        @Override
        public SharedPreferences.Editor putStringSet(String key, Set<String> values) {
            if (values == null) {
                removals.add(key);
            } else {
                staged.put(key, new HashSet<>(values));
                removals.remove(key);
            }
            return this;
        }

        @Override
        public SharedPreferences.Editor putInt(String key, int value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putLong(String key, long value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putFloat(String key, float value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putBoolean(String key, boolean value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor remove(String key) {
            removals.add(key);
            staged.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            apply();
            return true;
        }

        @Override
        public void apply() {
            if (clear) {
                target.clear();
            }
            for (String key : removals) {
                target.remove(key);
            }
            target.putAll(staged);
        }
    }
}
