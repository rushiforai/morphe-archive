/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5968
 * https://github.com/MorpheApp/morphe-patches/pull/6076
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10 (adapted port, page colors only).
 */

package app.morphe.extension.youtube.ambientlight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class PageAmbientColorsTest {

    @Test
    public void pageAnalyzeExtractsPrimaryAndAccentIgnoresExistingGlowAndRejectsGrayFeeds() {
        int w = 48, h = 100;
        int[] glow = new int[w * h];
        Arrays.fill(glow, 0xFF551515); // existing reddish glow background

        // 1. Frame containing ONLY the existing glow + dark gray UI -> rejected (no stale feedback loop).
        int[] onlyGlow = glow.clone();
        int[] out = new int[2];
        assertFalse(AmbientColorMath.pageColors(onlyGlow, glow, w, h, false, true, out));

        // 2. Feed with vivid cyan primary thumbnail on top and warm gold secondary thumbnail on right.
        int[] feed = glow.clone();
        for (int y = 8; y < 55; y++) {
            for (int x = 4; x < 30; x++) feed[y * w + x] = 0xFF10B8F0; // cyan
            for (int x = 30; x < 44; x++) feed[y * w + x] = 0xFFF0B018; // gold
        }
        assertTrue(AmbientColorMath.pageColors(feed, glow, w, h, false, true, out));
        int primary = out[0];
        int accent = out[1];
        assertNotEquals(primary, accent);
        // Primary should be cyan/blue-dominant; accent should be warm red/green-dominant.
        assertTrue((primary & 0xFF) > ((primary >>> 16) & 0xFF));
        assertTrue(((accent >>> 16) & 0xFF) > (accent & 0xFF));

        // 3. Small vivid avatar on a dark Channel page (<1% of screen, >=0.3%) succeeds for channel, fails for feed.
        int[] smallAvatar = new int[w * h];
        Arrays.fill(smallAvatar, 0xFF0F0F0F);
        int[] darkGlow = smallAvatar.clone();
        for (int y = 10; y < 17; y++) {
            for (int x = 10; x < 16; x++) smallAvatar[y * w + x] = 0xFF20E060;
        }
        assertFalse(AmbientColorMath.pageColors(smallAvatar, darkGlow, w, h, false, true, out));
        assertTrue(AmbientColorMath.pageColors(smallAvatar, darkGlow, w, h, true, true, out));
    }

    @Test
    public void channelSamplingRegionsExcludeCustomForegroundTextAndPreserveMatchingBannerColor() {
        int w = 48, h = 25;
        int bg = 0xFF000F27;
        int customYellow = 0xFFFFC800;
        int[] glow = new int[w * h];
        Arrays.fill(glow, bg);

        // Banner (top rows 0..13): dark with a small vivid green logo; Avatar (0..9, 16..25): dark.
        // Title text beside avatar (12..48, 15..22): bright custom foreground yellow.
        int[] pixels = glow.clone();
        for (int y = 2; y < 11; y++) {
            for (int x = 2; x < 7; x++) pixels[y * w + x] = 0xFF3CB424; // green logo
        }
        for (int y = 15; y < 22; y++) {
            for (int x = 12; x < 46; x++) pixels[y * w + x] = customYellow; // yellow title & handle
        }

        int[] out = new int[2];
        // Without region masking, the bright yellow title overwhelms the small green banner logo.
        assertTrue(AmbientColorMath.pageColors(pixels, glow, w, h, true, true, out));
        assertTrue(((out[0] >>> 16) & 0xFF) > ((out[0] >>> 8) & 0xFF)); // yellow/warm dominates

        // With banner + avatar regions, the yellow title is outside the mask and green wins.
        int[] regions = {0, 0, w, 13, 0, 16, 9, 25};
        assertTrue(AmbientColorMath.pageColors(pixels, glow, w, h, true, true, 0, regions, out));
        int greenR = (out[0] >>> 16) & 0xFF;
        int greenG = (out[0] >>> 8) & 0xFF;
        int greenB = out[0] & 0xFF;
        assertTrue("Expected green primary, got #" + Integer.toHexString(out[0]), greenG > greenR && greenG > greenB);

        // If the banner itself happens to match the custom yellow foreground, masking still keeps yellow.
        int[] yellowBanner = glow.clone();
        for (int y = 2; y < 11; y++) {
            for (int x = 4; x < 44; x++) yellowBanner[y * w + x] = customYellow;
        }
        assertTrue(AmbientColorMath.pageColors(yellowBanner, glow, w, h, true, true, 0, regions, out));
        assertTrue(((out[0] >>> 16) & 0xFF) > 100 && ((out[0] >>> 8) & 0xFF) > 80 && (out[0] & 0xFF) < 40);
    }

    @Test
    public void fallbackChannelForegroundFilterIgnoresColoredUiTextAndAntialiasedEdges() {
        int w = 48, h = 25;
        int bg = 0xFF000F27;
        int customYellow = 0xFFFFC800;
        int[] glow = new int[w * h];
        Arrays.fill(glow, bg);

        int[] pixels = glow.clone();
        // Blue banner/avatar detail.
        for (int y = 2; y < 10; y++) {
            for (int x = 4; x < 16; x++) pixels[y * w + x] = 0xFF3C68A8;
        }
        // Solid custom yellow button + 50% anti-aliased yellow text over the dark navy background.
        int blendedYellow = AmbientColorMath.mix(bg, customYellow, 0.5f);
        for (int y = 14; y < 18; y++) {
            for (int x = 10; x < 46; x++) pixels[y * w + x] = blendedYellow;
        }
        for (int y = 19; y < 24; y++) {
            for (int x = 4; x < 44; x++) pixels[y * w + x] = customYellow;
        }

        int[] out = new int[2];
        assertTrue(AmbientColorMath.pageColors(pixels, glow, w, h, true, true, customYellow, null, out));
        int r = (out[0] >>> 16) & 0xFF;
        int b = out[0] & 0xFF;
        assertTrue("Expected blue primary after filtering yellow UI, got #" + Integer.toHexString(out[0]), b > r);

        // Achromatic foreground (white) never disables sampling.
        int[] onlyYellow = glow.clone();
        for (int y = 19; y < 24; y++) {
            for (int x = 4; x < 44; x++) onlyYellow[y * w + x] = customYellow;
        }
        assertFalse(AmbientColorMath.pageColors(onlyYellow, glow, w, h, true, true, customYellow, null, out));
        assertTrue(AmbientColorMath.pageColors(onlyYellow, glow, w, h, true, true, 0xFFFFFFFF, null, out));
    }

    @Test
    public void pureBlackPageLithoColorIsNeverZero() {
        // Pure-black AMOLED theme (#FF000000) must preserve 1 LSB (0x00000001) when made transparent
        // so Litho's ColorDrawable does not ignore 0 and leave recycled feed/channel headers opaque.
        int transparentBlack = AmbientColorMath.seeThroughLithoColor(0xFF000000, 0);
        assertNotEquals(0, transparentBlack);
        assertEquals(0, transparentBlack >>> 24);
        assertEquals(0x00000001, transparentBlack);

        // Dark gray (#FF0F0F0F) and raised translucent veils stay transparent/translucent as expected.
        int transparentDark = AmbientColorMath.seeThroughLithoColor(0xFF0F0F0F, 0);
        assertEquals(0, transparentDark >>> 24);
        assertNotEquals(0, transparentDark);
        assertEquals(0x28FFFFFF, AmbientColorMath.seeThroughLithoColor(0xFF272727, 0x28FFFFFF));
    }
}
