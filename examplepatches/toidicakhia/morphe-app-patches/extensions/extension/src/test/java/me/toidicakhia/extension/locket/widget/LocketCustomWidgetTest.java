package me.toidicakhia.extension.locket.widget;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import android.graphics.Bitmap;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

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
    void testCaptionsStayOnTheWidgetByDefault() {
        LocketSettings.markCustomWidgetPatchApplied();
        FakeCaption styled = new FakeCaption();

        // Hide badges is on by default, so the view is rebuilt: text and styling must both survive.
        FakeMlg text = shownByDefault("Hello world", null);
        assertEquals("Hello world", text.e);
        assertNull(text.f);
        FakeMlg overlay = shownByDefault("Hello world", styled);
        assertEquals("Hello world", overlay.e);
        assertSame(styled, overlay.f);
        FakeMlg none = shownByDefault("", null);
        assertEquals("", none.e);
        assertNull(none.f);

        FakeKig images = new FakeKig(null, null, null, null, Collections.emptyMap());
        assertSame(images, LocketCustomWidget.transformImages(null, images));
    }

    private static FakeMlg shownByDefault(String caption, FakeCaption overlay) {
        FakeMlg view = new FakeMlg("m", "u", "Sender", "url", caption, overlay, true, 4, 2, 7, 99L);
        FakeWig shown = (FakeWig) LocketCustomWidget.transformPresentation(null,
                new FakeWig(view, true, FakeCig.PINK, true, 1, null, null, 0));
        assertNotSame(view, shown.a);
        return shown.a;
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

    @Test
    void widgetNightDimmingUsesTheSleepWindowAndIsOffByDefault() {
        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(23));
        prefs.edit().putBoolean(LocketSettings.WIDGET_NIGHT_DIMMING.key(), true).apply();

        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(22));
        assertArrayEquals(new int[] {40, 100}, LocketCustomWidget.nightLevelsAtHour(23));
        assertArrayEquals(new int[] {40, 100}, LocketCustomWidget.nightLevelsAtHour(0));
        assertArrayEquals(new int[] {40, 100}, LocketCustomWidget.nightLevelsAtHour(5));
        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(6));

        prefs.edit().putInt(LocketSettings.WIDGET_NIGHT_BRIGHTNESS.key(), 65)
                .putInt(LocketSettings.WIDGET_NIGHT_OPACITY.key(), 25).apply();
        assertArrayEquals(new int[] {65, 25}, LocketCustomWidget.nightLevelsAtHour(1));
        prefs.edit().putBoolean(LocketSettings.WIDGET_NIGHT_DIMMING.key(), false).apply();
        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(1));
    }

    @Test
    void widgetNightDimmingHandlesDaytimeAndEmptyWindows() {
        prefs.edit().putBoolean(LocketSettings.WIDGET_NIGHT_DIMMING.key(), true)
                .putInt(LocketSettings.WIDGET_NIGHT_START_HOUR.key(), 9)
                .putInt(LocketSettings.WIDGET_NIGHT_END_HOUR.key(), 17)
                .putInt(LocketSettings.WIDGET_NIGHT_OPACITY.key(), 0).apply();
        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(8));
        assertArrayEquals(new int[] {40, 0}, LocketCustomWidget.nightLevelsAtHour(9));
        assertArrayEquals(new int[] {40, 0}, LocketCustomWidget.nightLevelsAtHour(16));
        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(17));

        prefs.edit().putInt(LocketSettings.WIDGET_NIGHT_END_HOUR.key(), 9).apply();
        assertArrayEquals(new int[] {100, 100}, LocketCustomWidget.nightLevelsAtHour(9));
    }

    @Test
    void widgetNightDimmingWithoutPhotoLeavesImagesUntouched() {
        LocketSettings.markCustomWidgetPatchApplied();
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        prefs.edit().putBoolean(LocketSettings.WIDGET_NIGHT_DIMMING.key(), true)
                .putInt(LocketSettings.WIDGET_NIGHT_START_HOUR.key(), (hour + 23) % 24)
                .putInt(LocketSettings.WIDGET_NIGHT_END_HOUR.key(), (hour + 2) % 24).apply();
        FakeKig images = new FakeKig(null, null, null, null, Collections.emptyMap());
        assertSame(images, LocketCustomWidget.transformImages(null, images));
    }

    @Test
    void widgetTimestampUsesRelativeAgeByDefault() {
        LocketSettings.markCustomWidgetPatchApplied();
        long now = Instant.parse("2026-01-02T00:30:00Z").toEpochMilli();
        assertEquals("Just now", formatTimestamp(now + 60_000L, now, "UTC"));
        assertEquals("1m ago", formatTimestamp(now - 60_000L, now, "UTC"));
        assertEquals("1h ago", formatTimestamp(now - 3_600_000L, now, "UTC"));
        assertEquals("14d ago", formatTimestamp(now - 14 * 86_400_000L, now, "UTC"));
        prefs.edit().putString(LocketSettings.DISPLAY_LANGUAGE.key(), "vi").apply();
        assertEquals("1 phút trước", formatTimestamp(now - 60_000L, now, "UTC"));
    }

    @Test
    void widgetTimestampSwitchesLiveAndUsesTheLocalDateAndTime() {
        LocketSettings.markCustomWidgetPatchApplied();
        long timestamp = Instant.parse("2026-01-02T00:30:00Z").toEpochMilli();
        long now = timestamp + 60_000L;
        prefs.edit().putBoolean(LocketSettings.WIDGET_EXACT_TIMESTAMP.key(), true).apply();
        assertEquals("2 Jan 2026, 00:30", formatTimestamp(timestamp, now, "UTC"));
        assertEquals("1 Jan 2026, 16:30", formatTimestamp(timestamp, now + 86_400_000L, "America/Los_Angeles"));

        prefs.edit().putBoolean(LocketSettings.WIDGET_EXACT_TIMESTAMP.key(), false).apply();
        assertEquals("1m ago", formatTimestamp(timestamp, now, "UTC"));
    }

    @Test
    void bottomRowRespectsBothBounds() {
        assertEquals(1.2f, LocketCustomWidget.overlayScale(200, 60, 300, 90), .001f);
        assertEquals(1.05f, LocketCustomWidget.overlayScale(200, 60, 210, 90), .001f);
        assertEquals(1f, LocketCustomWidget.overlayScale(200, 60, 300, 60), .001f);
        assertEquals(1f, LocketCustomWidget.overlayScale(0, 0, 300, 90), .001f);
    }

    @Test
    void longTimestampScalesWithoutEnlargingShortLabels() {
        assertEquals(1f, LocketWidgetTimestamp.fitScale(110, 300), .001f);
        assertEquals(.75f, LocketWidgetTimestamp.fitScale(400, 300), .001f);
        assertEquals("Caption. 2 Jan 2026, 00:30",
                LocketWidgetTimestamp.withTimestamp("Caption", "2 Jan 2026, 00:30"));
    }

    @Test
    void normalTimeUsesEmptyRightSpace() {
        assertEquals(1f, LocketWidgetTimestamp.fitScale(124, 372 - 168), .001f);
        assertEquals(168f, LocketWidgetTimestamp.pillLeft(400, 124, 168, 372, true), .01f);
        assertEquals(138f, LocketWidgetTimestamp.pillLeft(400, 124, 110, 372, true), .01f);
    }

    @Test
    void bothBadgesConstrainOnlyRealOverflow() {
        assertEquals(.6f, LocketWidgetTimestamp.fitScale(200, 288 - 168), .001f);
        assertEquals(168f, LocketWidgetTimestamp.pillLeft(400, 120, 168, 288, true), .01f);
        assertEquals(28f, LocketWidgetTimestamp.pillLeft(400, 124, 28, 288, false), .01f);
        assertEquals(238f, LocketWidgetTimestamp.pillLeft(600, 124, 168, 488, true), .01f);
        assertEquals(138f, LocketWidgetTimestamp.pillLeft(400, 124, 100, 288, true), .01f);
        assertEquals(96f, LocketWidgetTimestamp.pillLeft(400, 124, 80, 220, true), .01f);
    }

    @Test
    void hiddenTimePreservesExactModeAndDescription() {
        LocketSettings.markCustomWidgetPatchApplied();
        long timestamp = Instant.parse("2026-01-02T00:30:00Z").toEpochMilli();
        assertEquals("3h ago", formatTimestamp(timestamp, timestamp + 10_800_000L, "UTC"));
        prefs.edit().putBoolean("locket_extra_widget_hide_timestamp", true).apply();
        assertNull(formatTimestamp(timestamp, timestamp, "UTC"));
        prefs.edit().putBoolean(LocketSettings.WIDGET_EXACT_TIMESTAMP.key(), true).apply();
        String hidden = formatTimestamp(timestamp, timestamp, "UTC");
        assertNull(hidden);
        assertEquals("Sender. Caption", LocketWidgetTimestamp.withTimestamp("Sender. Caption", hidden));
        prefs.edit().putBoolean("locket_extra_widget_hide_timestamp", false).apply();
        assertEquals("2 Jan 2026, 00:30", formatTimestamp(timestamp, timestamp, "UTC"));
    }

    @Test
    void widgetTimestampRequiresAnActivePatchAndValidPostTime() {
        long now = Instant.parse("2026-01-02T00:30:00Z").toEpochMilli();
        assertNull(formatTimestamp(now, now, "UTC"));
        LocketSettings.markCustomWidgetPatchApplied();
        assertNull(formatTimestamp(null, now, "UTC"));
        assertNull(formatTimestamp(0L, now, "UTC"));
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        assertNull(formatTimestamp(now, now, "UTC"));
    }

    @Test
    void widgetDescriptionIncludesTheVisibleTimestamp() {
        assertEquals("Sender. Caption. 1m ago", LocketWidgetTimestamp.withTimestamp("Sender. Caption", "1m ago"));
        assertEquals("1m ago", LocketWidgetTimestamp.withTimestamp(null, "1m ago"));
        assertEquals("Sender. Caption", LocketWidgetTimestamp.withTimestamp("Sender. Caption", null));
    }

    private static String formatTimestamp(Long timestamp, long now, String zone) {
        return LocketWidgetTimestamp.format(timestamp, now, Locale.UK, ZoneId.of(zone));
    }

    private static void resetState(SharedPreferences mockPrefs) throws Exception {
        setStaticField(LocketPreferences.class, "appContext", null);
        setStaticField(LocketPreferences.class, "cachedPreferences", mockPrefs);
        LocketSettings.unmarkApplied("customWidget");
        setStaticField(LocketCustomWidget.class, "cachedPresentationHandles", null);
        setStaticField(LocketCustomWidget.class, "cachedImagesHandles", null);
    }

    private static void setStaticField(Class<?> cls, String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(cls, name);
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
}
