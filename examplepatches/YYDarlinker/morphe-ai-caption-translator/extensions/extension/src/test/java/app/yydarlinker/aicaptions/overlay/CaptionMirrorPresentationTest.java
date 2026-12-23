package app.yydarlinker.aicaptions.overlay;

import static app.yydarlinker.aicaptions.overlay.CaptionMirrorPresentation.Change.*;
import static org.junit.Assert.*;

import android.graphics.Rect;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Edge;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Mode;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Row;
import java.util.Collections;
import java.util.EnumSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class CaptionMirrorPresentationTest {
    @Test public void nativeSamplesFollowWindowAndProfile() {
        var activity = org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup().get();
        var view = new android.view.View(activity);
        activity.setContentView(view);
        var adapter = new CaptionMirrorPresentation();
        var dual = new Mode(Row.BASE, Row.BASE, 110, 85, 80, false, -1);
        var single = snapshot(0).single();
        adapter.update(new ResolvedCaptionAppearance(single, dual, true, false, 2), ignored -> {});
        var metrics = view.getResources().getDisplayMetrics();
        var video = new Rect(0, 0, 1264, 2430);
        for (float pixels : new float[]{49f, 57f, 49.35f / 1.1f, 29f}) {
            for (boolean ordinary : new boolean[]{false, true}) {
                adapter.clearSample();
                assertTrue(adapter.sample(view, ordinary ? 36f : pixels, pixels * 1.1f, true, ordinary));
                assertEquals(pixels, adapter.textSize(video, metrics), .001f);
                assertEquals(pixels * 1.1f, adapter.rowSize(video, metrics, false), .001f);
                assertEquals(pixels * .85f, adapter.rowSize(video, metrics, true), .001f);
            }
        }
        adapter.update(new ResolvedCaptionAppearance(single, dual, false, true, 6),
                changes -> assertTrue(changes.contains(MEASUREMENT)));
        for (Edge edge : Edge.values()) {
            var row = new Row(1024, 1, 2, 3, edge, 4);
            var after = new Mode(Row.BASE, row, 110, 72, 80, false, -1);
            assertEquals(EnumSet.of(PAINT, MEASUREMENT), CaptionMirrorPresentation.changes(dual, after));
        }
    }

    @Test public void systemFontScaleUpdatesMeasurementAndBothRows() {
        var adapter = new CaptionMirrorPresentation();
        var mode = mode(Row.BASE, 100, 80, -1);
        var metrics = new android.util.DisplayMetrics();
        metrics.setToDefaults();
        var video = new Rect(0, 0, 120, 100);
        adapter.update(new ResolvedCaptionAppearance(mode, mode, false, false, -1, 1f), ignored -> {});
        adapter.update(new ResolvedCaptionAppearance(mode, mode, false, false, -1, 1.5f),
                changes -> assertTrue(changes.contains(MEASUREMENT)));
        assertEquals(21f, adapter.textSize(video, metrics), .001f);
        assertEquals(21f, adapter.rowSize(video, metrics, true), .001f);
    }

    @Test public void styleChangesSeparateMeasurementPaintAndPosition() {
        Row base = Row.BASE;
        Mode before = mode(base, 100, 80, 0);
        var tinted = new Row(0, 0x99FFFF00, base.lineColor(), base.windowColor(), Edge.NONE, 0);
        assertEquals(EnumSet.of(PAINT), CaptionMirrorPresentation.changes(before, mode(tinted, 100, 80, 0)));
        assertEquals(EnumSet.of(PLACEMENT), CaptionMirrorPresentation.changes(before, mode(base, 100, 80, 32)));
        assertEquals(EnumSet.of(MEASUREMENT), CaptionMirrorPresentation.changes(before, mode(base, 110, 80, 0)));
        assertEquals(EnumSet.of(MEASUREMENT), CaptionMirrorPresentation.changes(before, mode(base, 100, 75, 0)));
        var font = new Row(1, base.textColor(), base.lineColor(), base.windowColor(), Edge.NONE, base.edgeColor());
        var edge = new Row(0, base.textColor(), base.lineColor(), base.windowColor(), Edge.OUTLINE, base.edgeColor());
        assertTrue(CaptionMirrorPresentation.changes(before, mode(font, 100, 80, 0)).contains(MEASUREMENT));
        assertTrue(CaptionMirrorPresentation.changes(before, mode(edge, 100, 80, 0)).contains(MEASUREMENT));
    }

    @Test public void savedSlotsSurviveARecreatedPresentationAndRejectAnOldDragRevision() {
        var context = org.robolectric.RuntimeEnvironment.getApplication();
        var adapter = new CaptionMirrorPresentation();
        long drag = adapter.placementRevision();
        adapter.savePosition(context, drag, false, .52f);
        adapter.savePosition(context, drag, true, .67f);
        var recreated = new CaptionMirrorPresentation();
        recreated.update(snapshot(100), ignored -> {});
        assertEquals(.52f, AiCaptionConfig.captionPositionY(context, false), 0);
        assertEquals(.52f, AiCaptionConfig.captionPositionY(context, true), 0);
        assertEquals(.67f, AiCaptionConfig.shortsPosition(context), 0);
        adapter.invalidateDragPosition();
        AiCaptionConfig.resetCaptionPositions(context);
        adapter.savePosition(context, drag, false, .25f);
        assertTrue(Float.isNaN(AiCaptionConfig.savedCaptionPosition(context, false)));
        assertTrue(Float.isNaN(AiCaptionConfig.savedCaptionPosition(context, true)));
    }

    @Test public void automaticCenterUsesNativeAnchorThenPlayerModeFallback() {
        var adapter = new CaptionMirrorPresentation();
        var viewport = new Rect(0, 40, 480, 340);
        var automatic = mode(Row.BASE, 100, 80, -1);
        var dual = mode(Row.BASE, 100, 80, 100);
        adapter.update(new ResolvedCaptionAppearance(automatic, dual, true, false, 8), ignored -> {});
        assertEquals(190, adapter.center(viewport, 20, 4, false, false, false, 190), .001f);
        assertEquals(286, adapter.center(viewport, 20, 4, false, false, false, Float.NaN), .001f);
        assertEquals(280, adapter.center(viewport, 20, 4, true, false, false, Float.NaN), .001f);
        assertEquals(256, adapter.center(viewport, 20, 4, false, true, false, Float.NaN), .001f);
        assertEquals(64, adapter.center(viewport, 40, 4, false, false, true, 190), .001f);
        adapter.update(new ResolvedCaptionAppearance(automatic, mode(Row.BASE, 100, 80, 0),
                true, false, 8), ignored -> {});
        assertEquals(316, adapter.center(viewport, 40, 4, false, false, true, 190), .001f);
    }

    @Test public void samePlanRebindsToNewestGuardWithoutRecomputing() throws Exception {
        var executor = new CaptionPageExecutor();
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var delivered = new CountDownLatch(1);
        var stale = new AtomicInteger();
        var builds = new AtomicInteger();
        executor.request("page", () -> {
            builds.incrementAndGet();
            started.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test timeout");
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            return Collections.emptyList();
        }, ignored -> stale.incrementAndGet());
        try {
            assertTrue(started.await(5, TimeUnit.SECONDS));
            executor.request("page", () -> {
                builds.incrementAndGet();
                return Collections.emptyList();
            }, ignored -> delivered.countDown());
        } finally {
            release.countDown();
        }
        assertTrue(delivered.await(5, TimeUnit.SECONDS));
        assertEquals(1, builds.get());
        assertEquals(0, stale.get());
        // The worker finished between the overlay's cache lookup and subscription.
        var cached = new CountDownLatch(1);
        executor.request("page", () -> {
            builds.incrementAndGet();
            return Collections.emptyList();
        }, ignored -> {
            assertFalse(Thread.holdsLock(executor));
            cached.countDown();
        });
        assertTrue(cached.await(5, TimeUnit.SECONDS));
        assertEquals(1, builds.get());
    }

    @Test public void retiredJobCannotRefillCacheOrDeliverEvenIfSameKeyIsRequestedAgain() throws Exception {
        var executor = new CaptionPageExecutor();
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var delivered = new CountDownLatch(1);
        var stale = new AtomicInteger();
        executor.request("page", () -> {
            started.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test timeout");
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            return Collections.emptyList();
        }, ignored -> stale.incrementAndGet());
        try {
            assertTrue(started.await(5, TimeUnit.SECONDS));
            executor.retire();
            assertNull(executor.get("page"));
            executor.request("page", Collections::emptyList, ignored -> delivered.countDown());
        } finally {
            release.countDown();
        }
        assertTrue(delivered.await(5, TimeUnit.SECONDS));
        assertEquals(0, stale.get());
        assertNotNull(executor.get("page"));
    }

    private static Mode mode(Row row, int scale, int width, int position) {
        return new Mode(row, row, scale, -1, width, false, position);
    }

    private static ResolvedCaptionAppearance snapshot(int position) {
        Mode mode = mode(Row.BASE, 100, 80, position);
        return new ResolvedCaptionAppearance(mode, mode, false, false, -1);
    }
}
