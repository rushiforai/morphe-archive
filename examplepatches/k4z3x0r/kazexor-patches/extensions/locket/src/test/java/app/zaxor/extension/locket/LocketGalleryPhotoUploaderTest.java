/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketGalleryPhotoUploaderTest.java
// Java / JUnit 4 (JVM) / Pure-JVM unit tests for clean-room Locket gallery photo uploader & Flash swap bridge

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class LocketGalleryPhotoUploaderTest {

    @Test
    public void computeSampleSizeCapsHighMegapixelSensorsSafely() {
        // 1080x1440 phone screenshot -> no subsampling needed.
        assertEquals(1, LocketGalleryPhotoUploader.computeSampleSize(1080, 1440, 1440));
        // 3000x4000 (12 MP) -> sample 2 gives 1500x2000 (>= 1440).
        assertEquals(2, LocketGalleryPhotoUploader.computeSampleSize(3000, 4000, 1440));
        // 6000x8000 (48 MP) -> sample 4 gives 1500x2000.
        assertEquals(4, LocketGalleryPhotoUploader.computeSampleSize(6000, 8000, 1440));
        // 12000x16000 (200 MP Xiaomi sensor) -> sample 8 prevents OOM.
        assertEquals(8, LocketGalleryPhotoUploader.computeSampleSize(12000, 16000, 1440));
        // Invalid dimensions fall back cleanly to 1.
        assertEquals(1, LocketGalleryPhotoUploader.computeSampleSize(0, 0, 1440));
        assertEquals(1, LocketGalleryPhotoUploader.computeSampleSize(-10, 400, 1440));
    }

    @Test
    public void resolveTargetUploadDimClampsWithinSafeBounds() {
        assertEquals(LocketGalleryPhotoUploader.DEFAULT_UPLOAD_DIM_PX,
                LocketGalleryPhotoUploader.resolveTargetUploadDim(false, 2048));
        assertEquals(LocketGalleryPhotoUploader.MIN_UPLOAD_DIM_PX,
                LocketGalleryPhotoUploader.resolveTargetUploadDim(true, 512));
        assertEquals(1600,
                LocketGalleryPhotoUploader.resolveTargetUploadDim(true, 1600));
        assertEquals(LocketGalleryPhotoUploader.MAX_UPLOAD_DIM_PX,
                LocketGalleryPhotoUploader.resolveTargetUploadDim(true, 4096));
    }

    @Test
    public void exifOrientationHelpersMapAllEightStandardTags() {
        assertEquals(0, LocketGalleryPhotoUploader.exifRotationDegrees(1));
        assertFalse(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(1));

        assertEquals(0, LocketGalleryPhotoUploader.exifRotationDegrees(2));
        assertTrue(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(2));

        assertEquals(180, LocketGalleryPhotoUploader.exifRotationDegrees(3));
        assertFalse(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(3));

        assertEquals(180, LocketGalleryPhotoUploader.exifRotationDegrees(4));
        assertTrue(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(4));

        assertEquals(270, LocketGalleryPhotoUploader.exifRotationDegrees(5));
        assertTrue(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(5));

        assertEquals(90, LocketGalleryPhotoUploader.exifRotationDegrees(6));
        assertFalse(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(6));

        assertEquals(90, LocketGalleryPhotoUploader.exifRotationDegrees(7));
        assertTrue(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(7));

        assertEquals(270, LocketGalleryPhotoUploader.exifRotationDegrees(8));
        assertFalse(LocketGalleryPhotoUploader.exifNeedsHorizontalFlip(8));
    }

    @Test
    public void stillImageMimeFilterRejectsVideosAndNulls() {
        assertTrue(LocketGalleryPhotoUploader.isStillImageMimeType("image/jpeg"));
        assertTrue(LocketGalleryPhotoUploader.isStillImageMimeType("IMAGE/WEBP"));
        assertTrue(LocketGalleryPhotoUploader.isStillImageMimeType("image/heic"));
        assertFalse(LocketGalleryPhotoUploader.isStillImageMimeType("video/mp4"));
        assertFalse(LocketGalleryPhotoUploader.isStillImageMimeType("application/octet-stream"));
        assertFalse(LocketGalleryPhotoUploader.isStillImageMimeType(null));
    }

    @Test
    public void bridgeDispatcherRecognizesGalleryPickSignalAndRejectsStockEvents() {
        assertTrue(LocketBridgeDispatcher.dispatch("locket:gallery:pick"));
        assertFalse(LocketBridgeDispatcher.dispatch("VolumeKeyEvent"));
    }

    @Test
    public void galleryUploadMetadataAndWireKeyAreConsistent() {
        assertEquals("gallery_photo_upload", LocketPatchFeature.GALLERY_PHOTO_UPLOAD.id);
        assertTrue(LocketPatchFeature.GALLERY_PHOTO_UPLOAD.defaultEnabled);
        assertEquals("ic_photo_library", LocketPatchOption.SWAP_FLASH_TO_GALLERY.valueKey);
        assertEquals("false", LocketPatchOption.SWAP_FLASH_TO_GALLERY.defaultValue);
        assertEquals("true", LocketPatchOption.GALLERY_UPLOAD_AUTO_SHUTTER.defaultValue);
    }
}
