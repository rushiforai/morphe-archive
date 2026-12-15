/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import android.content.pm.PackageInfo;
import android.os.Looper;
import android.text.StaticLayout;
import android.text.TextPaint;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.util.ReflectionHelpers;

import java.lang.ref.WeakReference;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CaptionGeneratedLayoutTest {
    @Test
    public void narrowKoreanCueUsesWholeWordsInsteadOfAnEmergencyWordBreak() {
        TextPaint paint = captionPaint();
        String word = "늦더라도";
        String text = word + " 갑니다.";
        int width = (int) Math.ceil(paint.measureText(word) * .9f);
        StaticLayout layout = layout(text, paint, width);

        assertEquals(2, layout.getLineCount());
        assertTrue(layout.getPaint().getTextSize() < paint.getTextSize());
        assertTrue(layout.getPaint().getTextSize() >= paint.getTextSize() * .8f);
        assertUnbrokenText(text, layout);
    }

    @Test
    public void denseProviderRowUsesMoreLinesInsteadOfShrinkingBelowEightyPercent() {
        TextPaint paint = captionPaint();
        String text = "행복은 우리 자신에게 달려 있습니다, 늦더라도 시장은 계속 성장하고 있습니다.";
        int width = (int) Math.ceil(paint.measureText("늦더라도 시장은"));
        StaticLayout layout = layout(text, paint, width);

        assertTrue(layout.getLineCount() >= 3);
        assertEquals(paint.getTextSize() * .8f, layout.getPaint().getTextSize(), 0);
        assertEquals(paint.getTextScaleX(), layout.getPaint().getTextScaleX(), 0);
        assertUnbrokenText(text, layout);
    }

    @Test
    public void anIndivisibleWordWiderThanTheViewportIsNotSplit() {
        TextPaint paint = captionPaint();
        String word = "늦더라도";
        int width = (int) (paint.measureText(word) * .65f);
        StaticLayout layout = layout(word + " 갑니다.", paint, width);

        assertEquals(2, layout.getLineCount());
        assertEquals(paint.getTextSize() * .8f, layout.getPaint().getTextSize(), 0);
        assertUnbrokenText(word + " 갑니다.", layout);
    }

    @Test
    public void nativeAndRefreshedWindowsReuseTheSameGeneratedCueGeometry() {
        var rows = CaptionSessionTest.generatedRows(0, 2400, 2400, 5000);
        var session = new CaptionSession(rows, "en", "ko", null,
                (from, to, batch) -> java.util.List.of("늦더라도 계속해서 읽을 수 있습니다.", "다음 문장이 나옵니다."),
                Runnable::run, () -> {}, () -> {});
        session.demand(0);
        TextPaint paint = captionPaint();
        int width = (int) Math.ceil(paint.measureText("늦더라도 계속해서 읽을"));
        int epoch = session.presentationEpoch();
        var first = session.presentGenerated(100, epoch, 6000, CaptionDisplayPlan.FALLBACK_FIT);
        StaticLayout nativeLayout = session.layouts.get(true, first.firstKey, first.primary, width, paint);

        session.advancePresentation(900);
        var refreshed = session.presentGenerated(800, epoch, 6000, CaptionDisplayPlan.FALLBACK_FIT);
        StaticLayout refreshedLayout = session.layouts.get(true, refreshed.firstKey, refreshed.primary, width,
                new TextPaint(paint));
        assertSame(nativeLayout, refreshedLayout);
        assertUnbrokenText(first.primary, refreshedLayout);

        StaticLayout wider = session.layouts.get(true, refreshed.firstKey, refreshed.primary, width + 1, paint);
        assertNotSame(refreshedLayout, wider);
        paint.setTextSize(24);
        StaticLayout resized = session.layouts.get(true, refreshed.firstKey, refreshed.primary, width + 1, paint);
        assertNotSame(wider, resized);
        assertEquals(24, resized.getPaint().getTextSize(), 0);
    }

    @Test
    public void generatedCarrierHasNoSourceTextButNativeAuthoredWindowKeepsIt() {
        var state = new StableCaptionBlocks.State(false);
        state.translation = new CaptionSession(CaptionSessionTest.generatedRows(0, 2000), "en", "ko", null,
                (from, to, batch) -> java.util.List.of("번역"), Runnable::run, () -> {}, () -> {});
        String source = "Mannheim. Though almost half";
        var generated = new StableCaptionBlocks.Frame(state, 1000, 1000);
        var authored = new StableCaptionBlocks.Frame(state, 1000, 1, 0, true);

        CharSequence carrier = StableCaptionBlocks.carryFrame(source, generated);
        assertSame(generated, StableCaptionBlocks.frameOf(carrier));
        assertEquals(0, captionPaint().measureText(carrier, 0, carrier.length()), 0);
        assertEquals(source, StableCaptionBlocks.carryFrame(source, authored).toString());
    }

    @Test
    public void generatedCaptionSeeksRecoverBothModesWithinOneTick() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.49.128";
        info.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);

        int originalOffset = Settings.CAPTION_TIMING_OFFSET.get();
        VideoState previous = VideoState.getCurrent();
        Settings.CAPTION_TIMING_OFFSET.save(-3800);
        try {
            for (boolean dual : new boolean[]{false, true}) {
                assertSeek(dual, false, true, 0, true); // Native acknowledgment first.
                assertSeek(dual, true, true, 376, false);
                assertSeek(dual, false, false, 1500, false);
                assertSeek(dual, true, false, 0, false); // Unhooked ±10-second jumps.
                assertSeek(dual, false, false, 0, false);
                assertSeek(dual, true, true, 0, false);
                assertSeek(dual, false, true, 0, false);
            }
        } finally {
            Settings.CAPTION_TIMING_OFFSET.save(originalOffset);
            VideoState.setFromString(previous == null ? "" : previous.name());
            ReflectionHelpers.setStaticField(VideoInformation.class, "exoPlayerImplRef", new WeakReference<>(null));
            ReflectionHelpers.setStaticField(CaptionTracks.class, "uploadedHandler", new WeakReference<>(null));
            ReflectionHelpers.setStaticField(CaptionTracks.class, "installedState", new WeakReference<>(null));
            clearCaptionClock();
        }
    }

    private static void clearCaptionClock() {
        CaptionPlaybackClock clock = ReflectionHelpers.getStaticField(CaptionTracks.class, "playbackClock");
        clock.clear();
        ReflectionHelpers.setStaticField(CaptionTracks.class, "nativeCaptionTime", -1L);
    }

    private void assertSeek(boolean dual, boolean forward, boolean paused, long landingError, boolean nativeFirst) {
        clearCaptionClock();
        VideoState.setFromString((paused ? VideoState.PAUSED : VideoState.PLAYING).name());

        var rows = CaptionSessionTest.generatedRows(23_800, 26_300, 26_300, 29_000, 33_800, 36_300, 36_300, 39_000);
        var outputs = List.of("처음 위치에서 긴 문장을 읽습니다.", "처음 위치에서 다음 문장을 읽습니다.",
                "새로운 위치에서 긴 문장을 읽습니다.", "새로운 위치에서 다음 문장을 읽습니다.");
        var session = new CaptionSession(rows, "en", dual ? "en" : "ko", dual ? "ko" : null,
                (from, to, batch) -> batch.stream().map(text -> switch (text) {
                    case "source 0" -> outputs.get(0);
                    case "source 2" -> outputs.get(1);
                    case "source 4" -> outputs.get(2);
                    default -> outputs.get(3);
                }).toList(), Runnable::run, () -> {}, () -> {});
        session.demand(23_800);
        var state = new StableCaptionBlocks.State(true);
        state.translation = session;
        var player = Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{VideoInformation.ExoPlayerImpl.class}, (object, method, args) -> null);

        var samples = new ArrayList<Long>();
        var frames = new ArrayList<CaptionSession.Snapshot>();
        var handler = new CaptionTracks.CaptionTrackHandlerInterface() {
            @Override public void patch_updateCaption(long time, float speed) {
                samples.add(time);
                long source = CaptionTimingPatch.sampleTime(time, true);
                var frame = session.presentGenerated(source, session.presentationEpoch(), 50_000,
                        CaptionDisplayPlan.FALLBACK_FIT);
                frames.add(frame);
                state.refreshSourceAt = frame == null ? Long.MAX_VALUE : frame.refreshAt;
            }

            @Override public void patch_fetchCaption(Object track, CaptionTracks.UploadedCaptionCallback callback) {
                throw new AssertionError("Seeks resample the installed track, not the caption loader");
            }

            @Override public void patch_reloadCaption() {
                throw new AssertionError("Seeks resample the installed track, not the caption loader");
            }
        };
        ReflectionHelpers.setStaticField(VideoInformation.class, "exoPlayerImplRef", new WeakReference<>(player));
        ReflectionHelpers.setStaticField(CaptionTracks.class, "uploadedHandler", new WeakReference<>(handler));
        ReflectionHelpers.setStaticField(CaptionTracks.class, "installedState", new WeakReference<>(state));

        long origin = forward ? 20_000 : 30_000;
        long target = forward ? 30_000 : 20_000;
        long landed = target + landingError;
        int destination = forward ? 2 : 0;
        handler.patch_updateCaption(origin, 1);
        CaptionTracks.refreshCaptionBoundary(origin);
        assertEquals(outputs.get(forward ? 0 : 2), korean(frames.get(0), dual));

        int beforeSeek = session.presentationEpoch();
        state.refreshSourceAt = Long.MAX_VALUE; // A missing window or lost boundary must not block recovery.
        if (nativeFirst || landingError > 0) {
            CaptionTracks.onCaptionSeekRequested(player, target);
            CaptionTracks.refreshCaptionBoundary(origin);
            assertEquals(List.of(origin), samples);
        }
        if (nativeFirst) {
            CaptionTracks.onNativeCaptionTime(handler, landed);
            CaptionTracks.refreshCaptionBoundary(origin); // Queued pre-seek tick.
            shadowOf(Looper.getMainLooper()).idle();
        }
        CaptionTracks.refreshCaptionBoundary(landed);
        assertEquals(List.of(origin, landed), samples);
        assertEquals(outputs.get(destination), korean(frames.get(1), dual));
        if (dual) assertTrue(frames.get(1).primary.contains("source " + destination * 2));
        long oldSource = CaptionTimingPatch.sampleTime(origin, true);
        assertNull(session.presentGenerated(oldSource, beforeSeek, 50_000, CaptionDisplayPlan.FALLBACK_FIT));

        int afterSeek = session.presentationEpoch();
        VideoState.setFromString(VideoState.PLAYING.name());
        CaptionTracks.refreshCaptionBoundary(landed - 450);
        assertEquals(afterSeek, session.presentationEpoch());
        assertEquals(List.of(origin, landed), samples);

        long next = target + 2500;
        ShadowSystemClock.advanceBy(Duration.ofMillis(next - landed + 450));
        CaptionTracks.refreshCaptionBoundary(next);
        assertEquals(List.of(origin, landed, next), samples);
        assertEquals(afterSeek, session.presentationEpoch());
        assertEquals(outputs.get(destination + 1), korean(frames.get(2), dual));
        long laggingSource = CaptionTimingPatch.sampleTime(next - 450, true);
        assertEquals(outputs.get(destination + 1), korean(session.presentGenerated(laggingSource, afterSeek,
                50_000, CaptionDisplayPlan.FALLBACK_FIT), dual));
    }

    private static String korean(CaptionSession.Snapshot frame, boolean dual) {
        return dual ? frame.secondary : frame.primary;
    }

    private static TextPaint captionPaint() {
        TextPaint paint = new TextPaint();
        paint.setTextSize(32);
        return paint;
    }

    private static StaticLayout layout(String text, TextPaint paint, int width) {
        return StableCaptionBlocks.generatedLayout(text, paint, width,
                (lines, sized) -> StaticLayout.Builder.obtain(lines, 0, lines.length(), sized, width).build());
    }

    private static void assertUnbrokenText(String original, StaticLayout layout) {
        CharSequence visible = layout.getText();
        var lines = new java.util.StringJoiner(" ");
        for (int i = 0; i < layout.getLineCount(); i++) {
            lines.add(visible.subSequence(layout.getLineStart(i), layout.getLineEnd(i)).toString().strip());
        }
        assertEquals(original, lines.toString());
    }
}
