/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketIndependentExtensionTest.java
// Java / JUnit 4 / Verification suite for independent KazeXor Locket 2.6.0 extension

package app.zaxor.extension.locket;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LocketIndependentExtensionTest {

    @Before
    public void setUp() {
        LocketSettings.resetAllForTests();
    }

    @Test
    public void floatingPillDefaultsStrictlyFalse() {
        assertFalse(LocketSettings.isFloatingPillEnabled());
        LocketSettings.setFloatingPillEnabled(true);
        assertTrue(LocketSettings.isFloatingPillEnabled());
    }

    @Test
    public void strictIsAppliedGatingWorks() {
        assertFalse(LocketSettings.isApplied(LocketPatchFeature.AD_SHIELD));
        assertFalse(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));
        LocketSettings.markApplied(LocketPatchFeature.AD_SHIELD.id);
        assertTrue(LocketSettings.isApplied(LocketPatchFeature.AD_SHIELD));
        assertTrue(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));

        LocketSettings.setMasterPaused(true);
        assertFalse(LocketSettings.isActive(LocketPatchFeature.AD_SHIELD));
    }

    @Test
    public void allFiftyFeaturesHaveUniqueIdsAndLocalizedStrings() {
        assertEquals(50, LocketPatchFeature.values().length);
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            assertTrue(f.id.startsWith("lk_kx_"));
            assertNotNull(LocketPatchFeature.fromId(f.id));
            assertFalse(f.getTitle().trim().isEmpty());
            assertFalse(f.getDescription().trim().isEmpty());
        }
    }

    @Test
    public void profileJsonRoundTripPreservesSettings() {
        LocketSettings.markApplied(LocketPatchFeature.HQ_MEDIA.id);
        LocketSettings.setJpegQualityPct(95);
        LocketSettings.setAccentHex("#00E5FF");
        LocketSettings.setPreferredRefreshHz(90);

        String json = LocketSettings.exportProfileJson();
        LocketSettings.resetAllForTests();
        LocketSettings.markApplied(LocketPatchFeature.HQ_MEDIA.id);

        assertTrue(LocketSettings.importProfileJson(json));
        assertEquals(95, LocketSettings.getJpegQualityPct());
        assertEquals("#00E5FF", LocketSettings.getAccentHex());
        assertEquals(90, LocketSettings.getPreferredRefreshHz());
    }

    @Test
    public void jpegExifScrubberStripsApp1SegmentLosslessly() {
        byte[] sample = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 'E', 'x', 'i', 'f',
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x11, 0x22,
                (byte) 0xFF, (byte) 0xD9
        };
        byte[] cleaned = LocketCameraStudioEngine.stripJpegMetadata(sample);
        assertEquals(10, cleaned.length);
        assertEquals((byte) 0xFF, cleaned[0]);
        assertEquals((byte) 0xD8, cleaned[1]);
        assertEquals((byte) 0xFF, cleaned[2]);
        assertEquals((byte) 0xDA, cleaned[3]);
    }

    @Test
    public void zoomStopsAndReactionsParsersHandleDefaultsAndCustomValues() {
        List<Float> stops = LocketCameraStudioEngine.parseZoomStops("0.5x, 1, 2.5, 5x");
        assertEquals(4, stops.size());
        assertEquals(0.5f, stops.get(0), 0.001f);
        assertEquals(2.5f, stops.get(2), 0.001f);

        List<String> reactions = LocketCameraStudioEngine.parseQuickReactions("🔥,💯,✨");
        assertEquals(3, reactions.size());
        assertEquals("💯", reactions.get(1));
    }

    @Test
    public void hooksRespectQuietHoursAndRemoteOverrides() {
        LocketSettings.setDndWindow(23, 7);
        assertTrue(LocketHooks.isWithinQuietHours(23));
        assertTrue(LocketHooks.isWithinQuietHours(3));
        assertFalse(LocketHooks.isWithinQuietHours(12));

        LocketSettings.markApplied(LocketPatchFeature.FLAG_LAB.id);
        LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, true);
        LocketSettings.setRemoteFlagOverride("custom_flag", "true");
        assertTrue(LocketHooks.overrideRemoteBoolean("custom_flag", false));
    }
}
