package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.media.ExifInterface;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketNoCropPhotoTest {

    @Test
    void portraitFitsCentered() {
        assertArrayEquals(new int[]{180, 0, 900, 1080}, LocketNoCropPhoto.foregroundRect(720, 1080, 1080));
    }

    @Test
    void landscapeFitsHorizontallyCentered() {
        assertArrayEquals(new int[]{0, 270, 1440, 1170}, LocketNoCropPhoto.foregroundRect(1600, 1000, 1440));
    }

    @Test
    void squareFillsCanvas() {
        assertArrayEquals(new int[]{0, 0, 900, 900}, LocketNoCropPhoto.foregroundRect(900, 900, 900));
    }

    @Test
    void exifOrientationsComputeExpectedTransformAndDimensionSwap() {
        assertFalse(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_NORMAL));
        assertArrayEquals(new float[]{0f, 1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_NORMAL));

        assertFalse(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        assertArrayEquals(new float[]{0f, -1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));

        assertFalse(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_ROTATE_180));
        assertArrayEquals(new float[]{180f, 1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_ROTATE_180));

        assertFalse(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_FLIP_VERTICAL));
        assertArrayEquals(new float[]{0f, 1f, -1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_FLIP_VERTICAL));

        assertTrue(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_TRANSPOSE));
        assertArrayEquals(new float[]{90f, -1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_TRANSPOSE));

        assertTrue(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_ROTATE_90));
        assertArrayEquals(new float[]{90f, 1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_ROTATE_90));

        assertTrue(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_TRANSVERSE));
        assertArrayEquals(new float[]{270f, -1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_TRANSVERSE));

        assertTrue(LocketNoCropPhoto.swapsDimensions(ExifInterface.ORIENTATION_ROTATE_270));
        assertArrayEquals(new float[]{270f, 1f, 1f}, LocketNoCropPhoto.exifTransform(ExifInterface.ORIENTATION_ROTATE_270));
    }

    @Test
    void pruneOldTempFilesKeepsNewestAndLeavesUnrelatedFiles(@TempDir Path tempDir) throws Exception {
        File dir = tempDir.toFile();
        File keepOther = new File(dir, "keep.txt");
        Files.writeString(keepOther.toPath(), "other");

        File[] nocrop = new File[4];
        for (int i = 0; i < nocrop.length; i++) {
            nocrop[i] = new File(dir, "nocrop_100" + i + ".jpg");
            Files.writeString(nocrop[i].toPath(), "img" + i);
            nocrop[i].setLastModified(1_000_000L + i * 1000L);
        }

        LocketNoCropPhoto.pruneOldTempFiles(dir, 2);

        assertTrue(keepOther.exists());
        assertFalse(nocrop[0].exists());
        assertFalse(nocrop[1].exists());
        assertTrue(nocrop[2].exists());
        assertTrue(nocrop[3].exists());
    }

    @Test
    void computeInSampleSizeDownsamplesHighResPhotosToTargetEdge() {
        org.junit.jupiter.api.Assertions.assertEquals(1, LocketNoCropPhoto.computeInSampleSize(1080, 810, 1080));
        org.junit.jupiter.api.Assertions.assertEquals(4, LocketNoCropPhoto.computeInSampleSize(4032, 3024, 1080));
        org.junit.jupiter.api.Assertions.assertEquals(8, LocketNoCropPhoto.computeInSampleSize(8160, 6120, 1080));
        org.junit.jupiter.api.Assertions.assertEquals(1, LocketNoCropPhoto.computeInSampleSize(1440, 1080, 1440));
        org.junit.jupiter.api.Assertions.assertEquals(4, LocketNoCropPhoto.computeInSampleSize(4032, 3024, 1440));
        org.junit.jupiter.api.Assertions.assertEquals(8, LocketNoCropPhoto.computeInSampleSize(8160, 6120, 1440));
    }
}
