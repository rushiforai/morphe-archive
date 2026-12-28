/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.RectF;
import android.os.SystemClock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class LiquidGlassLookTest {
    private static final float DELTA = 0.001f;
    private static final float CAPSULE_HEIGHT = 56;

    @Before
    public void setUp() throws Exception {
        LiquidGlassTestApp.install();
    }

    @Test
    public void opacityGoesFromClearOverTheDefaultToTheMostTint() {
        assertEquals(0, LiquidGlassSettings.tint(0), 0);
        assertEquals(0, LiquidGlassSettings.readabilityTint(0), 0);

        assertEquals(0.22f, LiquidGlassSettings.tint(50), DELTA);
        assertEquals(1, LiquidGlassSettings.readabilityTint(50), 0);

        assertEquals(0.78f, LiquidGlassSettings.tint(100), DELTA);
        assertEquals(1, LiquidGlassSettings.readabilityTint(100), 0);
    }

    /**
     * Setting a uniform the shader does not have, or with another size, only fails on the device.
     */
    @Test
    public void everyUniformOfTheShaderIsSetWithItsSize() {
        Map<String, Integer> declared = new HashMap<>();
        Matcher matcher = Pattern.compile("uniform float([234]?) (\\w+);").matcher(LiquidGlassEngine.LIQUID_GLASS_AGSL);
        while (matcher.find()) {
            String size = matcher.group(1);
            declared.put(matcher.group(2), size.isEmpty() ? 1 : Integer.parseInt(size));
        }

        Map<String, Integer> set = new HashMap<>();
        assertEquals(LiquidGlassEngine.UNIFORMS.length, LiquidGlassEngine.UNIFORM_SIZES.length);
        for (int i = 0; i < LiquidGlassEngine.UNIFORMS.length; i++) {
            set.put(LiquidGlassEngine.UNIFORMS[i], LiquidGlassEngine.UNIFORM_SIZES[i]);
        }
        assertEquals(declared, set);
    }

    @Test
    public void previewFollowsBothSlidersWithoutRestarting() {
        int opacity = Settings.NAVIGATION_BAR_GLASS_OPACITY.get();
        int tint = Settings.LIQUID_GLASS_TINT_OPACITY.get();
        try {
            var params = new LiquidGlassEngine.Params();
            Settings.NAVIGATION_BAR_GLASS_OPACITY.save(50);
            Settings.LIQUID_GLASS_TINT_OPACITY.save(44);
            LiquidGlassCapsule.setPreviewLook(params, CAPSULE_HEIGHT, true, 1, 1);
            assertEquals(0.44f, params.tintAlpha, DELTA);

            Settings.NAVIGATION_BAR_GLASS_OPACITY.save(0);
            LiquidGlassCapsule.setPreviewLook(params, CAPSULE_HEIGHT, true, 1, 1);
            assertEquals(0, params.tintAlpha, DELTA);
            assertEquals(0, params.contrastTint, DELTA);

            Settings.NAVIGATION_BAR_GLASS_OPACITY.save(100);
            Settings.LIQUID_GLASS_TINT_OPACITY.save(0);
            LiquidGlassCapsule.setPreviewLook(params, CAPSULE_HEIGHT, true, 1, 1);
            assertEquals(0, params.tintAlpha, DELTA);
            assertEquals(0, params.contrastTint, DELTA);
        } finally {
            Settings.NAVIGATION_BAR_GLASS_OPACITY.save(opacity);
            Settings.LIQUID_GLASS_TINT_OPACITY.save(tint);
        }
    }

    @Test
    public void searchButtonIsCenteredWithACapsuleThatFits() {
        RectF capsule = new RectF(80, 10, 320, 10 + CAPSULE_HEIGHT);
        RectF search = new RectF();

        assertTrue(LiquidGlassCapsule.makeRoomForSearch(400, 1, capsule, search));

        assertEquals(240, capsule.width(), DELTA);
        assertEquals(CAPSULE_HEIGHT, search.width(), DELTA);
        assertEquals(CAPSULE_HEIGHT, search.height(), DELTA);
        assertTrue(search.left > capsule.right);
        assertEquals(capsule.left, 400 - search.right, DELTA);
    }

    @Test
    public void wideCapsuleGetsNarrowerSoTheSearchButtonStaysOnTheScreen() {
        RectF capsule = new RectF(0, 0, 360, CAPSULE_HEIGHT);
        RectF search = new RectF();

        assertTrue(LiquidGlassCapsule.makeRoomForSearch(360, 1, capsule, search));

        assertTrue(capsule.width() < 360);
        assertTrue(capsule.left > 0);
        assertTrue(search.left > capsule.right);
        assertTrue(search.right < 360);
    }

    @Test
    public void searchButtonIsLeftOutWithTooLittleRoom() {
        RectF capsule = new RectF(10, 0, 190, CAPSULE_HEIGHT);
        RectF before = new RectF(capsule);
        RectF search = new RectF();

        assertFalse(LiquidGlassCapsule.makeRoomForSearch(200, 1, capsule, search));

        assertEquals(before, capsule);
        assertTrue(search.isEmpty());
    }

    @Test
    public void bubbleStaysInTheCapsuleAndStopsAtTheSelectedButton() {
        LiquidGlassBubble bubble = new LiquidGlassBubble();
        RectF bounds = new RectF(4, 4, 84, 52);
        assertFalse(bubble.move(bounds, 2, 398, 1));

        RectF target = new RectF(316, 4, 396, 52);
        boolean moves = true;
        for (int frame = 0; moves && frame < 500; frame++) {
            SystemClock.sleep(16);
            bounds.set(target);
            moves = bubble.move(bounds, 2, 398, 1);
            assertTrue(bounds.left >= 2 && bounds.right <= 398 && bounds.width() > 0);
        }

        assertFalse(moves);
        assertEquals(target, bounds);
        assertEquals(0, bubble.getStretch(), 0);
    }
}
