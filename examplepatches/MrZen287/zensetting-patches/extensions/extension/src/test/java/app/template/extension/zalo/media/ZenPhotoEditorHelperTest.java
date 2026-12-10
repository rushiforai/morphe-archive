package app.template.extension.zalo.media;

import android.media.ExifInterface;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-07] JVM unit tests for ZenPhotoEditor active viewport selection, EXIF helpers, and layout docking
public class ZenPhotoEditorHelperTest {
    @Test
    public void visibleIntersectionRejectsOffscreenPagerNeighbors() {
        // Active page fully overlaps viewport [0, 0, 1080, 2400]
        int activeArea = ZenPhotoEditor.computeIntersectionArea(0, 0, 1080, 2400, 0, 0, 1080, 2400);
        // Prefetched left/right ViewPager pages lie outside viewport
        int leftNeighborArea = ZenPhotoEditor.computeIntersectionArea(-1080, 0, 0, 2400, 0, 0, 1080, 2400);
        int rightNeighborArea = ZenPhotoEditor.computeIntersectionArea(1080, 0, 2160, 2400, 0, 0, 1080, 2400);
        assertEquals(1080 * 2400, activeArea);
        assertEquals(0, leftNeighborArea);
        assertEquals(0, rightNeighborArea);
    }

    @Test
    public void partialSwipePicksLargerVisiblePage() {
        int currentPartial = ZenPhotoEditor.computeIntersectionArea(-200, 0, 880, 2400, 0, 0, 1080, 2400);
        int incomingPartial = ZenPhotoEditor.computeIntersectionArea(900, 0, 1980, 2400, 0, 0, 1080, 2400);
        assertTrue(currentPartial > incomingPartial);
        assertEquals(880 * 2400, currentPartial);
        assertEquals(180 * 2400, incomingPartial);
    }

    @Test
    public void exifTransformsMapRotationAndFlipsAccurately() {
        assertEquals(0, ZenPhotoEditor.exifRotationDegrees(ExifInterface.ORIENTATION_NORMAL));
        assertEquals(90, ZenPhotoEditor.exifRotationDegrees(ExifInterface.ORIENTATION_ROTATE_90));
        assertEquals(180, ZenPhotoEditor.exifRotationDegrees(ExifInterface.ORIENTATION_ROTATE_180));
        assertEquals(270, ZenPhotoEditor.exifRotationDegrees(ExifInterface.ORIENTATION_ROTATE_270));

        assertEquals(1, ZenPhotoEditor.exifScaleX(ExifInterface.ORIENTATION_NORMAL));
        assertEquals(1, ZenPhotoEditor.exifScaleY(ExifInterface.ORIENTATION_NORMAL));
        assertEquals(-1, ZenPhotoEditor.exifScaleX(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        assertEquals(1, ZenPhotoEditor.exifScaleY(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        assertEquals(1, ZenPhotoEditor.exifScaleX(ExifInterface.ORIENTATION_FLIP_VERTICAL));
        assertEquals(-1, ZenPhotoEditor.exifScaleY(ExifInterface.ORIENTATION_FLIP_VERTICAL));
    }

    @Test
    public void optionsDockPlacesOnRightOnlyForWideFoldScreens() {
        assertFalse(ZenPhotoEditor.useRightOptionsDock(380));
        assertFalse(ZenPhotoEditor.useRightOptionsDock(599));
        assertTrue(ZenPhotoEditor.useRightOptionsDock(600));
        assertTrue(ZenPhotoEditor.useRightOptionsDock(840));
    }

    @Test
    public void pointToSegmentDistanceMatchesGeometry() {
        // Point directly above midpoint of horizontal segment [0,0] -> [100,0]
        assertEquals(15f, ZenPhotoEditor.pointToSegmentDistance(50f, 15f, 0f, 0f, 100f, 0f), 0.01f);
        // Point past endpoint clamps to endpoint distance (3-4-5 triangle)
        assertEquals(5f, ZenPhotoEditor.pointToSegmentDistance(103f, 4f, 0f, 0f, 100f, 0f), 0.01f);
        // Zero-length degenerate segment
        assertEquals(10f, ZenPhotoEditor.pointToSegmentDistance(16f, 8f, 10f, 0f, 10f, 0f), 0.01f);
    }
}
