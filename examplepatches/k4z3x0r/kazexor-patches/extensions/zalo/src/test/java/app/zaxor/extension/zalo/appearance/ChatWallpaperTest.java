package app.zaxor.extension.zalo.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatWallpaperTest {
    @Test
    public void normalizesModeDimColorAndHexCleanly() {
        assertEquals(ChatWallpaper.MODE_DEFAULT, ChatWallpaper.normalizeMode(0));
        assertEquals(ChatWallpaper.MODE_SOLID, ChatWallpaper.normalizeMode(1));
        assertEquals(ChatWallpaper.MODE_DOODLE, ChatWallpaper.normalizeMode(2));
        assertEquals(ChatWallpaper.MODE_PHOTO, ChatWallpaper.normalizeMode(3));
        assertEquals(ChatWallpaper.MODE_DEFAULT, ChatWallpaper.normalizeMode(99));

        assertEquals(0, ChatWallpaper.normalizeDim(0));
        assertEquals(25, ChatWallpaper.normalizeDim(25));
        assertEquals(45, ChatWallpaper.normalizeDim(45));
        assertEquals(65, ChatWallpaper.normalizeDim(65));
        assertEquals(0, ChatWallpaper.normalizeDim(50));

        assertEquals(0, ChatWallpaper.normalizeColor(0));
        assertEquals(0xFF0E1621, ChatWallpaper.normalizeColor(0x000E1621));
        assertEquals("#0E1621", ChatWallpaper.formatHex(0xFF0E1621));
        assertEquals("", ChatWallpaper.formatHex(0));
        assertEquals(0xFF0E1621, ChatWallpaper.parseHex("#0e1621"));
        assertEquals(0xFF0E1621, ChatWallpaper.parseHex("0E1621"));
        assertEquals(0, ChatWallpaper.parseHex("#ZZZ"));
        assertEquals(0, ChatWallpaper.parseHex(null));
        assertFalse(ChatWallpaper.hasSavedPhoto(null));
        assertEquals(12, ChatWallpaper.PRESET_COLORS.length);
    }

    @Test
    public void rejectsDecompressionBombsAndComputesSafeInSampleSize() {
        assertTrue(ChatWallpaper.isSafeImageDimensions(1080, 1920));
        assertTrue(ChatWallpaper.isSafeImageDimensions(4000, 3000));
        assertFalse(ChatWallpaper.isSafeImageDimensions(0, 100));
        assertFalse(ChatWallpaper.isSafeImageDimensions(-10, 100));
        assertFalse(ChatWallpaper.isSafeImageDimensions(65535, 65535)); // decompression bomb
        assertFalse(ChatWallpaper.isSafeImageDimensions(9000, 9000));   // > 64 MP
        assertFalse(ChatWallpaper.isSafeImageDimensions(2000, 100));    // aspect ratio > 16

        assertEquals(1, ChatWallpaper.computeInSampleSize(1080, 1440, 1440));
        assertEquals(2, ChatWallpaper.computeInSampleSize(1080, 1920, 1440));
        assertEquals(2, ChatWallpaper.computeInSampleSize(2879, 2879, 1440));
        assertEquals(4, ChatWallpaper.computeInSampleSize(3000, 4000, 1440));
        assertEquals(8, ChatWallpaper.computeInSampleSize(6000, 8000, 1440));
        assertEquals(1024, ChatWallpaper.computeInSampleSize(100_000_000, 100_000_000, 1440));
        assertEquals(1, ChatWallpaper.computeInSampleSize(0, 0, 1440));
    }
}
