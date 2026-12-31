package io.github.sabopura.violatv.playback;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOverlay;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

public class CaptionLayerTest {
    private Context ctx;
    private View player;
    private ViewGroup container;
    private View videoHost;
    private View rootHost;
    private View contentHost;
    private ViewOverlay overlay;
    private ViewOverlay contentOverlay;

    @Before
    public void setUp() {
        Switches.reset();
        CaptionLayer.previewPaints = null;
        ctx = mock(Context.class);
        Resources res = mock(Resources.class);
        DisplayMetrics dm = new DisplayMetrics();
        dm.density = 2f;
        when(res.getDisplayMetrics()).thenReturn(dm);
        when(res.getIdentifier(anyString(), anyString(), any())).thenReturn(7);
        when(ctx.getResources()).thenReturn(res);
        when(ctx.getPackageName()).thenReturn("tv.twitch.android.app");
        when(ctx.getApplicationContext()).thenReturn(ctx);

        overlay = mock(ViewOverlay.class);
        contentOverlay = mock(ViewOverlay.class);

        videoHost = mock(View.class);
        when(videoHost.getWidth()).thenReturn(1080);
        when(videoHost.getHeight()).thenReturn(608);
        when(videoHost.isAttachedToWindow()).thenReturn(true);
        when(videoHost.getOverlay()).thenReturn(overlay);

        contentHost = mock(View.class);
        when(contentHost.getWidth()).thenReturn(1080);
        when(contentHost.getHeight()).thenReturn(2400);
        when(contentHost.getOverlay()).thenReturn(contentOverlay);

        rootHost = mock(View.class);
        when(rootHost.getWidth()).thenReturn(1080);
        when(rootHost.getHeight()).thenReturn(2400);
        when(rootHost.findViewById(android.R.id.content)).thenReturn(contentHost);
        when(rootHost.getOverlay()).thenReturn(contentOverlay);

        player = mock(View.class);
        when(player.getContext()).thenReturn(ctx);
        when(player.getResources()).thenReturn(res);
        when(player.getRootView()).thenReturn(rootHost);

        container = mock(ViewGroup.class);
        when(container.getWidth()).thenReturn(1080);
        when(container.getHeight()).thenReturn(608);
        when(container.findViewById(7)).thenReturn(videoHost);
    }

    @After
    public void tearDown() {
        CaptionLayer.previewPaints = null;
        Switches.reset();
    }

    @Test
    public void textSizesOpacityAndColorsMapCleanly() {
        assertEquals(25f, CaptionLayer.textSizePx(2f, "small"), 0.01f);
        assertEquals(30f, CaptionLayer.textSizePx(2f, "normal"), 0.01f);
        assertEquals(36f, CaptionLayer.textSizePx(2f, "large"), 0.01f);
        assertEquals(42f, CaptionLayer.textSizePx(2f, "xlarge"), 0.01f);

        assertEquals(0, CaptionLayer.bgAlpha("medium", "outline"));
        assertEquals(0, CaptionLayer.bgAlpha("none", "pill"));
        assertEquals(120, CaptionLayer.bgAlpha("light", "pill"));
        assertEquals(196, CaptionLayer.bgAlpha("medium", "pill"));
        assertEquals(235, CaptionLayer.bgAlpha("dark", "box"));

        assertEquals(0xFFFFFF, CaptionLayer.mainColorRgb("white"));
        assertEquals(0xFFEB8A, CaptionLayer.mainColorRgb("yellow"));
        assertEquals(0xD7CBFF, CaptionLayer.mainColorRgb("lavender"));
        assertEquals(0x9CEEFF, CaptionLayer.mainColorRgb("cyan"));

        CaptionLayer.Slot s1 = new CaptionLayer.Slot("a", "b");
        CaptionLayer.Slot s2 = new CaptionLayer.Slot("a", "b");
        CaptionLayer.Slot s3 = new CaptionLayer.Slot("a", "c");
        assertTrue(CaptionLayer.Slot.same(s1, s1));
        assertTrue(CaptionLayer.Slot.same(s1, s2));
        assertFalse(CaptionLayer.Slot.same(s1, s3));
        assertFalse(CaptionLayer.Slot.same(s1, null));
        assertFalse(CaptionLayer.Slot.same(null, s1));

        CaptionLayer.Look l1 = CaptionLayer.Look.current(null);
        assertSame(l1, CaptionLayer.Look.current(l1));
        assertTrue(l1.same(l1));
        assertTrue(l1.same(CaptionLayer.Look.current(null)));
        assertFalse(l1.same(null));
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_COLOR, "yellow");
        CaptionLayer.Look l2 = CaptionLayer.Look.current(l1);
        assertNotSame(l1, l2);
        assertFalse(l1.same(l2));
    }

    @Test
    public void pushFinalProvisionalHintBelowDockAndZeroAllocSteadyFramesWork() {
        AtomicInteger breakCalls = new AtomicInteger();
        AtomicInteger measureCalls = new AtomicInteger();
        try (org.mockito.MockedConstruction<Paint> paints = org.mockito.Mockito.mockConstruction(Paint.class, (mp, c) -> {
            when(mp.breakText(anyString(), anyInt(), anyInt(), anyBoolean(), anyFloat(), any())).thenAnswer(inv -> {
                breakCalls.incrementAndGet();
                String t = inv.getArgument(0);
                int s = inv.getArgument(1);
                int e = inv.getArgument(2);
                return Math.max(0, e - s);
            });
            when(mp.measureText(anyString())).thenAnswer(inv -> {
                measureCalls.incrementAndGet();
                return 100f;
            });
            Paint.FontMetrics fm = new Paint.FontMetrics();
            fm.ascent = -20f;
            fm.descent = 5f;
            when(mp.getFontMetrics()).thenReturn(fm);
        })) {
            CaptionLayer layer = new CaptionLayer(player, container);
            assertEquals(ctx, layer.appContext());
            layer.setAlpha(128);
            layer.setColorFilter(null);
            assertEquals(PixelFormat.TRANSLUCENT, layer.getOpacity());

            // Empty hint/push/provisional do not attach; refreshLook while unattached updates cachedLook only when changed
            layer.pushFinal("", "");
            layer.showProvisional("   ");
            layer.showHint("");
            layer.showHint(null);
            layer.refreshLook();
            layer.refreshLook();
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_COLOR, "yellow");
            layer.refreshLook();
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_COLOR, "white");
            assertFalse(layer.attached);

            // Hint renders when no caption slots exist and reuses PreparedFrame across 120Hz frames
            layer.showHint("Loading model…");
            assertTrue(layer.attached);
            Canvas canvas = mock(Canvas.class);
            layer.draw(canvas);
            assertEquals(5, paints.constructed().size());
            int hintBreaks = breakCalls.get();
            int hintMeasures = measureCalls.get();
            for (int i = 0; i < 60; i++) layer.draw(canvas);
            assertEquals(5, paints.constructed().size());
            assertEquals(hintBreaks, breakCalls.get());
            assertEquals(hintMeasures, measureCalls.get());
            layer.showHint("");

            // Provisional then finalized rolling
            layer.showProvisional("Partial line");
            layer.draw(canvas);
            layer.pushFinal("First ja", "First en");
            assertNull(layer.prevSlot);
            assertEquals("First ja", layer.currSlot.primary);

            layer.pushFinal("Second ja", "Second en");
            assertNotNull(layer.prevSlot);
            assertEquals("First ja", layer.prevSlot.primary);
            assertEquals("Second ja", layer.currSlot.primary);
            layer.pushFinal("Second ja", "Second en");
            assertEquals("First ja", layer.prevSlot.primary);
            assertEquals("Second ja", layer.currSlot.primary);
            layer.draw(canvas);
            verify(overlay, atLeastOnce()).add(layer);

            // 120 steady frames allocate 0 new Paint objects and execute 0 wrap/measure calls
            int steadyBreaks = breakCalls.get();
            int steadyMeasures = measureCalls.get();
            Canvas steadyCanvas = mock(Canvas.class);
            for (int frame = 0; frame < 120; frame++) {
                layer.draw(steadyCanvas);
            }
            assertEquals("no new Paint across 120 frames", 5, paints.constructed().size());
            assertEquals("no wrapLines across 120 steady frames", steadyBreaks, breakCalls.get());
            assertEquals("no measureText across 120 steady frames", steadyMeasures, measureCalls.get());
            verify(steadyCanvas, times(240)).drawRoundRect(any(RectF.class), anyFloat(), anyFloat(), any(Paint.class));
            verify(steadyCanvas, times(480)).drawText(anyString(), anyFloat(), anyFloat(), any(Paint.class));

            // No-op refreshLook() while attached keeps PreparedFrame intact and skips redundant overlayHost.invalidate()
            org.mockito.Mockito.clearInvocations(videoHost);
            layer.refreshLook();
            assertNotNull(layer.prepared);
            verify(videoHost, org.mockito.Mockito.never()).invalidate();

            // Resize via refreshLook() or draw() invalidates PreparedFrame cleanly
            when(videoHost.getWidth()).thenReturn(1200);
            layer.refreshLook();
            assertNull(layer.prepared);
            verify(videoHost, times(1)).invalidate();
            layer.draw(canvas);
            when(videoHost.getHeight()).thenReturn(700);
            layer.refreshLook();
            assertNull(layer.prepared);
            layer.draw(canvas);
            when(videoHost.getWidth()).thenReturn(1280);
            when(videoHost.getHeight()).thenReturn(720);
            layer.draw(canvas);
            assertTrue(breakCalls.get() > steadyBreaks);

            // Switch to below-video portrait dock -> re-attaches onto contentHost and draws in dock region
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "below");
            layer.refreshLook();
            verify(contentOverlay).add(layer);
            layer.draw(canvas);
            layer.draw(canvas); // cached dock frame

            // RootView fallback (no android.R.id.content) and container fallback (rootView == null)
            when(rootHost.findViewById(android.R.id.content)).thenReturn(null);
            layer.refreshLook();
            when(player.getRootView()).thenReturn(null);
            layer.refreshLook();

            // Restore rootView and test top + outline + 1-line + box modes
            when(player.getRootView()).thenReturn(rootHost);
            when(rootHost.findViewById(android.R.id.content)).thenReturn(contentHost);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "top");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, "outline");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES, "one");
            layer.refreshLook();
            layer.draw(canvas);

            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, "box");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES, "two");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_OPACITY, "none");
            layer.draw(canvas);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_OPACITY, "dark");
            layer.draw(canvas);

            // Narrow host caches empty frame without crashing
            when(videoHost.getWidth()).thenReturn(40);
            layer.draw(canvas);
            layer.draw(canvas);
            when(videoHost.getWidth()).thenReturn(0);
            layer.draw(canvas);
            when(videoHost.getWidth()).thenReturn(1080);
            layer.draw(canvas);

            Canvas broken = mock(Canvas.class);
            doThrow(new RuntimeException("canvas error")).when(broken).drawText(anyString(), anyFloat(), anyFloat(), any(Paint.class));
            layer.draw(broken);
            assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

            layer.leave();
            assertFalse(layer.attached);
            assertNull(layer.prevSlot);
            assertNull(layer.currSlot);
            layer.draw(canvas);
        }
    }

    @Test
    public void findVideoHostViaParentChainAndNullSafety() {
        View parentHost = mock(View.class, org.mockito.Mockito.withSettings().extraInterfaces(android.view.ViewParent.class));
        when(parentHost.getId()).thenReturn(7);
        when(parentHost.getWidth()).thenReturn(1080);
        when(parentHost.getHeight()).thenReturn(608);
        when(parentHost.getOverlay()).thenReturn(overlay);
        when(player.getParent()).thenReturn((android.view.ViewParent) parentHost);
        when(player.getResources()).thenReturn(null);

        CaptionLayer layer = new CaptionLayer(player, null);
        layer.pushFinal("Parent matched", "");
        // Unmocked Paint returns breakText == 0 and getFontMetrics == null -> covers empty totalLines branch
        layer.draw(mock(Canvas.class));
        assertTrue(layer.attached);

        // When neither parent chain nor container matches any host ID, findVideoHost falls back to container (null).
        View orphan = mock(View.class);
        when(orphan.getContext()).thenReturn(ctx);
        CaptionLayer unhosted = new CaptionLayer(orphan, null);
        unhosted.pushFinal("No host", "");
        assertFalse(unhosted.attached);
    }

    @Test
    public void drawPreviewAndWrapLinesCoverAllBranches() {
        Canvas canvas = mock(Canvas.class);
        RectF video = new RectF(0, 0, 800, 450);
        RectF below = new RectF(0, 450, 800, 620);

        try (org.mockito.MockedConstruction<Paint> paints = org.mockito.Mockito.mockConstruction(Paint.class, (mp, c) -> {
            when(mp.breakText(anyString(), anyInt(), anyInt(), anyBoolean(), anyFloat(), any())).thenAnswer(inv -> {
                String t = inv.getArgument(0);
                int s = inv.getArgument(1);
                int e = inv.getArgument(2);
                return Math.max(0, e - s);
            });
            when(mp.measureText(anyString())).thenReturn(80f);
            when(mp.getFontMetrics()).thenReturn(null);
        })) {
            for (String style : new String[]{"original", "translated", "both"}) {
                Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, style);
                for (String theme : new String[]{"pill", "outline", "box"}) {
                    Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, theme);
                    for (String pos : new String[]{"bottom", "top", "below"}) {
                        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, pos);
                        CaptionLayer.drawPreview(canvas, video, below, 2f, true);
                        CaptionLayer.drawPreview(canvas, video, below, 2f, false);
                    }
                }
            }
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES, "one");
            CaptionLayer.drawPreview(canvas, video, null, 2f, true);
            CaptionLayer.drawPreview(canvas, null, null, 2f, true);
        }

        // Narrow region and empty region return cleanly
        CaptionLayer.drawPreview(canvas, new RectF(0, 0, 50, 50), null, 2f, true);
        CaptionLayer.drawPreview(canvas, new RectF(0, 0, 0, 0), null, 2f, true);

        // wrapLines: empty, null, non-positive width, multi-line word break, and ellipsis truncation
        Paint p = mock(Paint.class);
        assertTrue(CaptionLayer.wrapLines(null, p, 200f, 2).isEmpty());
        assertTrue(CaptionLayer.wrapLines("", p, 200f, 2).isEmpty());
        assertTrue(CaptionLayer.wrapLines("hi", p, 0f, 2).isEmpty());
        when(p.breakText(anyString(), anyInt(), anyInt(), anyBoolean(), anyFloat(), any())).thenReturn(8);
        List<String> wrapped = CaptionLayer.wrapLines("alpha beta gamma delta epsilon", p, 200f, 2);
        assertEquals(2, wrapped.size());
        assertTrue(wrapped.get(1).endsWith("…"));
    }

    @Test public void captionBorderFollowsTheCurrentDensity() {
        Canvas canvas = mock(Canvas.class);
        try (MockedConstruction<Paint> ignored = Mockito.mockConstruction(Paint.class)) {
            CaptionLayer.PaintSet paints = new CaptionLayer.PaintSet();
            paints.border(canvas, 2f, 20f);
            verify(paints.borderPaint).setStrokeWidth(2f);
            verify(canvas).drawRoundRect(paints.boxRect, 20f, 20f, paints.borderPaint);
            paints.border(canvas, .75f, 7.5f);
            verify(paints.borderPaint).setStrokeWidth(1f);
            verify(canvas).drawRoundRect(paints.boxRect, 7.5f, 7.5f, paints.borderPaint);
        }
    }
}
