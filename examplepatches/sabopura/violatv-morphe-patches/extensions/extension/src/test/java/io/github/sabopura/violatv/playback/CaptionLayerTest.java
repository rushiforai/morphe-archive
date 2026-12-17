package io.github.sabopura.violatv.playback;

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

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    }

    @Test
    public void pushFinalProvisionalHintBelowDockAndRefreshWork() {
        CaptionLayer layer = new CaptionLayer(player, container);
        assertEquals(ctx, layer.appContext());
        layer.setAlpha(128);
        layer.setColorFilter(null);
        assertEquals(PixelFormat.TRANSLUCENT, layer.getOpacity());

        // Empty hint/push/provisional do not attach
        layer.pushFinal("", "");
        layer.showProvisional("   ");
        layer.showHint("");
        assertFalse(layer.attached);

        // Hint renders when no caption slots exist
        layer.showHint("Loading model…");
        assertTrue(layer.attached);
        Canvas canvas = mock(Canvas.class);
        layer.draw(canvas);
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
        layer.draw(canvas);
        verify(overlay, org.mockito.Mockito.atLeastOnce()).add(layer);

        // Switch to below-video portrait dock -> re-attaches onto contentHost and draws in dock region
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "below");
        layer.refreshLook();
        verify(contentOverlay).add(layer);
        layer.draw(canvas);

        // Also test rootView fallback (no android.R.id.content) and container fallback (rootView == null)
        when(rootHost.findViewById(android.R.id.content)).thenReturn(null);
        layer.refreshLook();
        when(player.getRootView()).thenReturn(null);
        layer.refreshLook();

        // Top placement + outline + 1-line mode
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "top");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, "outline");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES, "one");
        layer.refreshLook();
        layer.draw(canvas);

        // Error inside draw is caught by Guard (Paint.breakText returns 0 in stub; mock Paint via MockedConstruction)
        try (org.mockito.MockedConstruction<Paint> paints = org.mockito.Mockito.mockConstruction(Paint.class, (mp, c) -> {
            when(mp.breakText(anyString(), anyInt(), anyInt(), anyBoolean(), anyFloat(), any())).thenAnswer(inv -> {
                String t = inv.getArgument(0);
                int s = inv.getArgument(1);
                int e = inv.getArgument(2);
                return Math.max(0, e - s);
            });
            when(mp.measureText(anyString())).thenReturn(100f);
        })) {
            // Draw in pill, outline, box, bottom, top, and belowDocked modes with real text rendering
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, "pill");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES, "two");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "bottom");
            layer.refreshLook();
            layer.draw(canvas);
            when(player.getRootView()).thenReturn(rootHost);
            when(rootHost.findViewById(android.R.id.content)).thenReturn(contentHost);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "below");
            layer.refreshLook();
            layer.draw(canvas);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION, "top");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, "outline");
            layer.refreshLook();
            layer.draw(canvas);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME, "box");
            layer.draw(canvas);

            Canvas broken = mock(Canvas.class);
            doThrow(new RuntimeException("canvas error")).when(broken).drawText(anyString(), anyFloat(), anyFloat(), any(Paint.class));
            layer.draw(broken);
            assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
        }

        layer.leave();
        assertFalse(layer.attached);
        assertNull(layer.prevSlot);
        assertNull(layer.currSlot);
        layer.draw(canvas);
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
        layer.draw(mock(Canvas.class));
        assertTrue(layer.attached);
    }

    @Test
    public void drawPreviewAndWrapLinesCoverAllBranches() {
        Canvas canvas = mock(Canvas.class);
        RectF video = new RectF(0, 0, 800, 450);
        RectF below = new RectF(0, 450, 800, 620);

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
        // Narrow region and empty region return cleanly
        CaptionLayer.drawPreview(canvas, new RectF(0, 0, 50, 50), null, 2f, true);
        CaptionLayer.drawPreview(canvas, new RectF(0, 0, 0, 0), null, 2f, true);

        // wrapLines: empty, multi-line word break, and ellipsis truncation
        Paint p = mock(Paint.class);
        assertTrue(CaptionLayer.wrapLines("", p, 200f, 2).isEmpty());
        when(p.breakText(anyString(), anyInt(), anyInt(), anyBoolean(), anyFloat(), any())).thenReturn(8);
        List<String> wrapped = CaptionLayer.wrapLines("alpha beta gamma delta epsilon", p, 200f, 2);
        assertEquals(2, wrapped.size());
        assertTrue(wrapped.get(1).endsWith("…"));
    }
}
