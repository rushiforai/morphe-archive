// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketPhotoProcessorTest.java
// Java / JUnit 4 / Unit tests for LocketPhotoProcessor pure math, filters, date stamp & no-crop logic

package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketPhotoProcessorTest {

    @Test
    public void filterCycleCoversAllSixteenPresetsAndWrapsCleanly() {
        assertEquals(21, LocketPhotoProcessor.FILTER_ORDER.length);
        assertNull(LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_NONE));
        assertNotNull(LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_CCD_2005));
        assertNotNull(LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_CANON_IXUS));
        assertNotNull(LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_SONY_CYBERSHOT));
        assertNotNull(LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_OLYMPUS_U));
        assertNotNull(LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_RICOH_GR_POS));

        String cur = LocketPhotoProcessor.FILTER_NONE;
        for (int i = 0; i < LocketPhotoProcessor.FILTER_ORDER.length; i++) {
            cur = LocketPhotoProcessor.cycleNextFilterPreset(cur);
            if (!LocketPhotoProcessor.FILTER_NONE.equals(cur)) {
                float[] m = LocketPhotoProcessor.getFilterColorMatrix(cur);
                assertNotNull("Expected 5x4 ColorMatrix for " + cur, m);
                assertEquals(20, m.length);
                assertEquals(1f, m[18], 0.0001f); // Alpha preserved
                assertTrue(LocketPhotoProcessor.getPreviewFallbackTintColor(cur) != 0);
                assertFalse(LocketPhotoProcessor.filterDisplayName(cur, true).isEmpty());
                assertFalse(LocketPhotoProcessor.filterDisplayName(cur, false).isEmpty());
            }
        }
        assertEquals(LocketPhotoProcessor.FILTER_NONE, cur);
    }

    @Test
    public void retroDateFormattingMatchesExpectedFilmFormats() {
        // 2026-12-06 20:35:00 UTC
        long epochMs = 1796589300000L;
        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("'26 12 06", LocketPhotoProcessor.formatRetroDate(epochMs, LocketPhotoProcessor.STAMP_YY_MM_DD, utc));
        assertEquals("06.12.26", LocketPhotoProcessor.formatRetroDate(epochMs, LocketPhotoProcessor.STAMP_DD_MM_YY, utc));
        assertEquals("'26 12 06  20:35", LocketPhotoProcessor.formatRetroDate(epochMs, LocketPhotoProcessor.STAMP_DATETIME, utc));
        assertEquals("2026.12.06", LocketPhotoProcessor.formatRetroDate(epochMs, LocketPhotoProcessor.STAMP_MINIMAL_WHITE, utc));
    }

    @Test
    public void noCropGuardTargetsOnlyNonSquareImagesBeingSquareCropped() {
        // 9:16 portrait center-cropped to 1080x1080 -> YES
        assertTrue(LocketPhotoProcessor.shouldApplyNoCropSquareFit(1080, 1920, 1080.0, 1080.0));
        // 16:9 landscape center-cropped to 1080x1080 -> YES
        assertTrue(LocketPhotoProcessor.shouldApplyNoCropSquareFit(1920, 1080, 1080.0, 1080.0));
        // Already 1:1 camera square -> NO
        assertFalse(LocketPhotoProcessor.shouldApplyNoCropSquareFit(1440, 1440, 1440.0, 1440.0));
        // Non-square crop rect -> NO
        assertFalse(LocketPhotoProcessor.shouldApplyNoCropSquareFit(1080, 1920, 900.0, 1600.0));
        // Invalid dimensions -> NO
        assertFalse(LocketPhotoProcessor.shouldApplyNoCropSquareFit(0, 1000, 500.0, 500.0));
    }

    @Test
    public void noCropForegroundRectPreservesAspectRatioAndPolaroidChin() {
        float[] blurPortrait = LocketPhotoProcessor.computeNoCropForegroundRect(
                1080, 1920, 1440, LocketPhotoProcessor.FIT_BLUR);
        assertEquals(0f, blurPortrait[1], 0.5f);
        assertEquals(1440f, blurPortrait[3], 0.5f);
        float drawW = blurPortrait[2] - blurPortrait[0];
        assertEquals(1440f * (1080f / 1920f), drawW, 1.0f);

        float[] polaroid = LocketPhotoProcessor.computeNoCropForegroundRect(
                1920, 1080, 1000, LocketPhotoProcessor.FIT_POLAROID_WHITE);
        // Bottom margin (chin) is thicker than top margin for classic Polaroid aesthetics
        float topMargin = polaroid[1];
        float bottomMargin = 1000f - polaroid[3];
        assertTrue("Polaroid bottom chin should exceed top margin", bottomMargin > topMargin);
        assertTrue("Left padding should be >= 50px", polaroid[0] >= 50f);
    }

    @Test
    public void fileNameKeyExtractionStripsDirectoriesAndQueryStrings() {
        assertEquals("snap_123.jpg", LocketPhotoProcessor.extractFileNameKey("file:///data/user/0/com.locket.Locket/cache/snap_123.jpg?t=1"));
        assertEquals("IMG_001.png", LocketPhotoProcessor.extractFileNameKey("content://media/external/images/IMG_001.png"));
        assertEquals("", LocketPhotoProcessor.extractFileNameKey(null));
    }

    @Test
    public void liveFilterCacheKeyNormalizesInactiveAndClampedIntensity() {
        assertEquals(LocketPhotoProcessor.FILTER_NONE, LocketPhotoProcessor.buildLiveFilterKey(null, 100));
        assertEquals(LocketPhotoProcessor.FILTER_NONE, LocketPhotoProcessor.buildLiveFilterKey("none", 100));
        assertEquals(LocketPhotoProcessor.FILTER_NONE, LocketPhotoProcessor.buildLiveFilterKey("ios_vivid", 0));
        assertEquals(LocketPhotoProcessor.FILTER_NONE, LocketPhotoProcessor.buildLiveFilterKey("unknown_preset", 80));
        assertEquals("ios_vivid@100", LocketPhotoProcessor.buildLiveFilterKey("IOS_VIVID", 140));
        assertEquals("cpm35@75", LocketPhotoProcessor.buildLiveFilterKey("cpm35", 75));
    }

    @Test
    public void issue32CompatiblePreviewModeStaysPerformanceWhenNoLiveFilterIsSelected() {
        // Default CAMERA_FILTER_PRESET is "none" -> must NOT force TextureView (COMPATIBLE)
        // when no live filter/tone/LUT is active, avoiding Android 15-17 black-camera / zoom freezes.
        LocketPatchesSettings.markApplied(LocketPatchFeature.LIVE_CAMERA_FILTERS.id);
        assertFalse(LocketPhotoProcessor.hasActiveLivePreviewEffect());
        assertFalse(LocketPhotoProcessor.shouldUseCompatiblePreviewMode());

        // Switching CAMERA_FILTER_PRESET to an active filter via patch default enables COMPATIBLE mode
        LocketPatchesSettings.applyPatchDefault(LocketPatchOption.CAMERA_FILTER_PRESET.id + "=ios_vivid");
        try {
            assertTrue(LocketPhotoProcessor.hasActiveLivePreviewEffect());
            assertTrue(LocketPhotoProcessor.shouldUseCompatiblePreviewMode());
        } finally {
            LocketPatchesSettings.applyPatchDefault(LocketPatchOption.CAMERA_FILTER_PRESET.id + "=none");
        }
        assertFalse(LocketPhotoProcessor.shouldUseCompatiblePreviewMode());
    }

    @Test
    public void locketNew03AtomicDraftWriteAndSafePayloadCaps() throws Exception {
        assertEquals(1920, LocketPhotoProcessor.resolveSafeDraftMaxDimensionPx(false));
        assertEquals(1440, LocketPhotoProcessor.resolveSafeDraftMaxDimensionPx(true));
        assertEquals(90, LocketPhotoProcessor.resolveSafeDraftJpegQuality(false));
        assertEquals(86, LocketPhotoProcessor.resolveSafeDraftJpegQuality(true));

        java.io.File dir = java.nio.file.Files.createTempDirectory("locket_atomic_draft_test").toFile();
        try {
            java.io.File target = new java.io.File(dir, "image.jpg");
            byte[] initial = new byte[]{1, 2, 3, 4};
            byte[] updated = new byte[]{9, 8, 7, 6, 5, 4, 3, 2, 1};
            assertTrue(LocketPhotoProcessor.writeFileAtomically(target, initial));
            assertEquals(4L, target.length());
            assertTrue(LocketPhotoProcessor.writeFileAtomically(target, updated));
            assertEquals(9L, target.length());
            assertFalse(new java.io.File(dir, ".image.jpg.zaxor.tmp").exists());
            assertFalse(LocketPhotoProcessor.writeFileAtomically(target, new byte[0]));
        } finally {
            for (java.io.File f : dir.listFiles()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
            //noinspection ResultOfMethodCallIgnored
            dir.delete();
        }
    }

    @Test
    public void locketNew04FocusPeakingLabelsExplainGreenViewfinderCorners() {
        assertTrue(LocketPatchFeature.LIVE_FOCUS_PEAKING.subtitle.toLowerCase().contains("green"));
        assertTrue(LocketPatchFeature.LIVE_FOCUS_PEAKING.title.toLowerCase().contains("green"));
        assertFalse(LocketI18n.featureSubtitle(LocketPatchFeature.LIVE_FOCUS_PEAKING).isEmpty());
    }

    @Test
    public void locketNew03SkipsDoubleRegradeOnlyWhenAlreadyCappedAndWithinBudget() {
        assertTrue(LocketPhotoProcessor.shouldSkipDraftRegrade(1920, 1920, 620 * 1024L, 1920, true));
        assertFalse(LocketPhotoProcessor.shouldSkipDraftRegrade(3072, 3072, 620 * 1024L, 1920, true));
        assertFalse(LocketPhotoProcessor.shouldSkipDraftRegrade(1920, 1920, 1627 * 1024L, 1920, true));
        assertFalse(LocketPhotoProcessor.shouldSkipDraftRegrade(1920, 1920, 620 * 1024L, 1920, false));
        assertFalse(LocketPhotoProcessor.ensureSafeUploadPayloadFile(null, null));
        assertFalse(LocketPhotoProcessor.ensureSafeUploadPayloadFile(null, "/nonexistent/path/image.jpg"));
    }
}
