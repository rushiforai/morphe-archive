/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-12-01.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Color;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.patches.glassmenus.GlassVideoTone.VideoSample;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class GlassVideoToneTest {
    private static final int WATCH_PLAYER_ID = 4242;
    private static final int SHORTS_PLAYER_ID = 4243;
    private static final int RED = Color.rgb(220, 40, 40);
    private static final int TEAL = Color.rgb(30, 160, 200);
    private static final int GRAY = Color.rgb(128, 128, 128);

    @Test
    public void aFewVividPixelsOutweighAMostlyGrayFrame() {
        GlassVideoTone.Sampler sampler = new GlassVideoTone.Sampler();
        for (int count = 0; count < 90; count++) sampler.add(GRAY);
        for (int count = 0; count < 10; count++) sampler.add(RED);

        VideoSample sample = sampler.result();
        assertNotNull(sample);
        assertTrue(Color.red(sample.color()) > Color.green(sample.color()) + 30);
        // The brightness is a plain average, so the red object does not make a dim frame look bright.
        assertEquals(0.5f, sample.luma(), 0.05f);
    }

    @Test
    public void aGrayFrameStaysGrayAndAnEmptySampleHasNoColor() {
        assertNull(new GlassVideoTone.Sampler().result());

        GlassVideoTone.Sampler sampler = new GlassVideoTone.Sampler();
        sampler.add(GRAY);
        sampler.add(GRAY);
        assertEquals(GRAY, sampler.result().color());
    }

    @Test
    public void darkTintKeepsTheHueAndStaysDark() {
        float[] source = new float[3];
        float[] tint = new float[3];
        for (float luma : new float[]{0f, 0.4f, 1f}) {
            Color.colorToHSV(TEAL, source);
            Color.colorToHSV(GlassVideoTone.tintColor(flat(TEAL, luma), true), tint);

            assertEquals(source[0], tint[0], 10f);
            assertTrue("value " + tint[2], tint[2] >= 0.13f && tint[2] <= 0.31f);
            assertTrue("saturation " + tint[1], tint[1] <= 0.71f);
        }
    }

    @Test
    public void lightTintStaysPale() {
        float[] tint = new float[3];
        Color.colorToHSV(GlassVideoTone.tintColor(flat(RED, 0.4f), false), tint);

        assertTrue("value " + tint[2], tint[2] >= 0.88f);
        assertTrue("saturation " + tint[1], tint[1] <= 0.23f);
    }

    @Test
    public void aDarkVideoKeepsTheChosenOpacityAndABrightOneRaisesItOnlyAsFarAsNeeded() {
        int tint = GlassVideoTone.tintColor(flat(RED, 0.5f), true);

        assertEquals(0.3f, GlassVideoTone.readableOpacity(0.3f, 0.2f, tint, true), 0f);
        assertEquals(0.3f, GlassVideoTone.readableOpacity(0.3f, 0.32f, tint, true), 0f);

        float raised = GlassVideoTone.readableOpacity(0.3f, 0.55f, tint, true);
        assertTrue("raised " + raised, raised > 0.3f && raised < 0.75f);

        assertEquals(0.75f, GlassVideoTone.readableOpacity(0.3f, 1f, tint, true), 0f);
        assertEquals(0.9f, GlassVideoTone.readableOpacity(0.9f, 1f, tint, true), 0f);
    }

    @Test
    public void aLightGlassOverADarkVideoIsRaisedTheOtherWay() {
        int tint = GlassVideoTone.tintColor(flat(RED, 0.5f), false);

        assertEquals(0.3f, GlassVideoTone.readableOpacity(0.3f, 0.9f, tint, false), 0f);
        float raised = GlassVideoTone.readableOpacity(0.3f, 0.3f, tint, false);
        assertTrue("raised " + raised, raised > 0.3f && raised <= 0.75f);
    }

    @Test
    public void aSmallBrightBandRaisesTheTintEvenWhenTheFrameAverageIsDim() {
        int sky = Color.rgb(215, 220, 222);
        int ground = Color.rgb(40, 48, 50);
        GlassVideoTone.Sampler sampler = new GlassVideoTone.Sampler();
        for (int count = 0; count < 82; count++) sampler.add(ground);
        for (int count = 0; count < 18; count++) sampler.add(sky);

        VideoSample sample = sampler.result();
        assertNotNull(sample);
        assertTrue("average " + sample.luma(), sample.luma() < 0.32f);
        assertTrue("bright " + sample.brightLuma(), sample.brightLuma() > 0.8f);
        assertTrue("dark " + sample.darkLuma(), sample.darkLuma() < 0.2f);

        int tint = GlassVideoTone.tintColor(sample, true);
        assertEquals(0.3f, GlassVideoTone.readableOpacity(0.3f, sample.luma(), tint, true), 0f);
        float raised = GlassVideoTone.readableOpacity(0.3f, sample.readabilityLuma(true), tint, true);
        assertTrue("raised " + raised, raised > 0.5f && raised <= 0.75f);
    }

    @Test
    public void aSnapshotIsBlankOnlyWhenItIsBlackAllOver() {
        assertTrue(GlassVideoTone.isBlank(sampleOf(Color.BLACK, 100, Color.BLACK, 0)));
        // The dark theme's own background is not black: a frame of it is a real picture.
        assertFalse(GlassVideoTone.isBlank(sampleOf(Color.rgb(15, 15, 15), 100, Color.BLACK, 0)));
        // A black letterbox with a small lit picture is not blank either.
        assertFalse(GlassVideoTone.isBlank(sampleOf(Color.BLACK, 80, GRAY, 20)));
    }

    @Test
    public void edgeLumaReadsTheBrightestAndDarkestShareFromTheHistogram() {
        int[] bins = {50, 0, 0, 50};

        assertEquals(0.875f, GlassVideoTone.edgeLuma(bins, 100, 0.15f, true), 0f);
        assertEquals(0.125f, GlassVideoTone.edgeLuma(bins, 100, 0.15f, false), 0f);
        // A share smaller than one pixel still reads the most extreme pixel.
        assertEquals(0.875f, GlassVideoTone.edgeLuma(new int[]{0, 0, 0, 1}, 1, 0.15f, true), 0f);
        // A share that spans several bins reads the bin where it is used up.
        assertEquals(0.625f, GlassVideoTone.edgeLuma(new int[]{40, 0, 30, 30}, 100, 0.4f, true), 0f);
    }

    @Test
    public void compositesAndBlendsOpaqueColors() {
        assertEquals(Color.RED, GlassVideoTone.over(Color.RED, Color.BLUE));
        assertEquals(Color.BLUE, GlassVideoTone.over(Color.TRANSPARENT, Color.BLUE));
        assertEquals(Color.rgb(128, 0, 127), GlassVideoTone.over(Color.argb(128, 255, 0, 0), Color.BLUE));

        assertEquals(Color.RED, GlassVideoTone.blend(Color.RED, Color.BLUE, 0f));
        assertEquals(Color.BLUE, GlassVideoTone.blend(Color.RED, Color.BLUE, 1f));
        assertEquals(Color.rgb(127, 0, 128), GlassVideoTone.blend(Color.RED, Color.BLUE, 0.5f));
    }

    @Test
    public void findsOnlyShownPlainSurfacesAndTexturesInsideAPlayerView() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout decor = new FrameLayout(context);

        // The watch page player is hidden while a Short plays; the Short's player has its own id and is shown.
        FrameLayout hiddenPlayer = player(context, decor, WATCH_PLAYER_ID);
        SurfaceView hiddenSurface = new SurfaceView(context);
        hiddenPlayer.addView(hiddenSurface);
        hiddenPlayer.setVisibility(View.GONE);

        FrameLayout shortsPlayer = player(context, decor, SHORTS_PLAYER_ID);
        SurfaceView video = new SurfaceView(context);
        shortsPlayer.addView(video);
        shortsPlayer.addView(new LightSurface(context));
        SurfaceView fading = new SurfaceView(context);
        fading.setAlpha(0.5f);
        shortsPlayer.addView(fading);

        // A surface beside the player is not the video.
        decor.addView(new SurfaceView(context));

        int[] playerIds = {WATCH_PLAYER_ID, SHORTS_PLAYER_ID};
        List<View> found = new ArrayList<>();
        PlayerVideo.collectVideoViews(decor, playerIds, false, found);
        assertEquals(List.of(video), found);

        found.clear();
        PlayerVideo.collectVideoViews(decor, new int[]{WATCH_PLAYER_ID}, false, found);
        assertTrue("an unknown player id finds nothing", found.isEmpty());

        TextureView texture = new TextureView(context);
        shortsPlayer.removeAllViews();
        shortsPlayer.addView(texture);
        found.clear();
        PlayerVideo.collectVideoViews(decor, playerIds, false, found);
        assertEquals(List.of(texture), found);

        found.clear();
        PlayerVideo.collectVideoViews(decor, new int[0], false, found);
        assertTrue(found.isEmpty());
    }

    private static VideoSample sampleOf(int first, int firstCount, int second, int secondCount) {
        GlassVideoTone.Sampler sampler = new GlassVideoTone.Sampler();
        for (int count = 0; count < firstCount; count++) sampler.add(first);
        for (int count = 0; count < secondCount; count++) sampler.add(second);
        VideoSample sample = sampler.result();
        assertNotNull(sample);
        return sample;
    }

    private static VideoSample flat(int color, float luma) {
        return new VideoSample(color, luma, luma, luma);
    }

    private static FrameLayout player(Context context, FrameLayout decor, int id) {
        FrameLayout player = new FrameLayout(context);
        player.setId(id);
        decor.addView(player);
        return player;
    }

    /** Stands in for the ambient light surface that is drawn beside the video. */
    private static final class LightSurface extends SurfaceView {
        LightSurface(Context context) {
            super(context);
        }
    }
}
