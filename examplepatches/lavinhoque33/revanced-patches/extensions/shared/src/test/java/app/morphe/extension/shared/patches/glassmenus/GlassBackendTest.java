/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class GlassBackendTest {
    private static GlassBackend select(boolean powerSaver, boolean systemBlur, boolean samsung, boolean fits,
                                       boolean liveReady, boolean inSourceWindow) {
        return GlassBackend.select(powerSaver, systemBlur, samsung, fits, liveReady, inSourceWindow);
    }

    @Test
    public void batterySaverShowsAFlatTintWhateverElseIsAvailable() {
        assertEquals(GlassBackend.FLAT_TINT, select(true, true, true, true, true, false));
        assertEquals(GlassBackend.FLAT_TINT, select(true, false, false, false, false, true));
    }

    @Test
    public void aPanelThatFillsItsWindowUsesTheWindowBlurOnlyWhileTheSystemAllowsBlur() {
        assertEquals(GlassBackend.WINDOW, select(false, true, false, true, true, false));
        assertEquals(GlassBackend.WINDOW, select(false, true, false, true, false, false));
        // Blur turned off: the window blur is not an option, and a snapshot blurs the picture instead.
        assertEquals(GlassBackend.SNAPSHOT, select(false, false, false, true, true, false));
    }

    @Test
    public void aPartialPanelInItsOwnWindowUsesTheLiveBlur() {
        assertEquals(GlassBackend.LIVE, select(false, true, false, false, true, false));
    }

    @Test
    public void samsungBlursBehindTheDrawableWhileAndroidReportsTheBlurOff() {
        assertEquals(GlassBackend.LIVE, select(false, false, true, false, true, false));
        assertEquals(GlassBackend.SNAPSHOT, select(false, false, true, false, false, false));
    }

    @Test
    public void aPanelInTheWindowOfTheAppIsNeverBlurredByTheCompositor() {
        assertEquals(GlassBackend.SNAPSHOT, select(false, true, false, false, true, true));
        assertEquals(GlassBackend.SNAPSHOT, select(false, false, true, false, true, true));
    }

    @Test
    public void withoutAnySystemBlurAOneSidedSnapshotBlursThePicture() {
        assertEquals(GlassBackend.SNAPSHOT, select(false, false, false, false, true, false));
        assertEquals(GlassBackend.SNAPSHOT, select(false, true, false, false, false, false));
    }

    @Test
    public void theFillGlidesBetweenTintsOnlyWhenAVideoIsInvolvedAndTheBlurIsNotLive() {
        assertTrue(GlassPanelDrawable.glidesToTint(true, true, false, false));
        assertTrue(GlassPanelDrawable.glidesToTint(true, false, true, false));
        // The first fill is the plain glass, and a tint that never involves a video does not move.
        assertFalse(GlassPanelDrawable.glidesToTint(false, true, false, false));
        assertFalse(GlassPanelDrawable.glidesToTint(true, false, false, false));
        // The live blur follows the video itself, so the tint snaps to its sample.
        assertFalse(GlassPanelDrawable.glidesToTint(true, true, true, true));
    }

    @Test
    public void onlyTheExactOverlayColorIsTheOverlayFill() {
        int overlay = Color.argb(0x99, 0, 0, 0);
        assertTrue(GlassSurface.isOverlayFill(overlay, overlay));
        assertFalse(GlassSurface.isOverlayFill(Color.argb(0x66, 0, 0, 0), overlay));
        assertFalse(GlassSurface.isOverlayFill(Color.argb(0x99, 0, 0, 1), overlay));
        assertFalse(GlassSurface.isOverlayFill(Color.BLACK, overlay));
    }

    @Test
    public void anAppWithoutAnOverlayColorMatchesNoFill() {
        // The overlay color is unresolved (transparent) in YouTube Music and in a version without that attribute.
        assertFalse(GlassSurface.isOverlayFill(Color.TRANSPARENT, Color.TRANSPARENT));
        assertFalse(GlassSurface.isOverlayFill(Color.argb(0x99, 0, 0, 0), Color.TRANSPARENT));
    }
}
