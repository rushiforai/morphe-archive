package me.toidicakhia.extension.htnct;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class NctDownloadFileNamesTest {
    @Test
    void usesTitleArtistQualityAndKeepsExtension() {
        assertEquals(
                "Lạc Trôi - Sơn Tùng M-TP - 320kbps.mp3",
                NctDownloadFileNames.forSong("a1b2c3d4.mp3", "Lạc Trôi", "Sơn Tùng M-TP", "320"));
    }

    @Test
    void sanitizesIllegalFilenameCharactersInEachPart() {
        assertEquals(
                "A B C - Artist - 128kbps.m4a",
                NctDownloadFileNames.forSong("x.m4a", "A/B:C?*", "Artist", "128"));
    }

    @Test
    void omitsBlankArtistAndQuality() {
        assertEquals("Song.mp3", NctDownloadFileNames.forSong("abc123.mp3", "Song", " ", null));
    }

    @Test
    void fallsBackToOriginalNameWhenTitleBlank() {
        assertEquals("abc123.mp3", NctDownloadFileNames.forSong("abc123.mp3", "   ", "Artist", "320"));
        assertEquals("abc123.mp3", NctDownloadFileNames.forSong("abc123.mp3", null, "Artist", "320"));
    }

    @Test
    void doesNotDuplicateExistingExtension() {
        assertEquals(
                "Song - Artist - 320kbps.mp3",
                NctDownloadFileNames.forSong("abc.mp3", "Song.mp3", "Artist", "320"));
    }

    @Test
    void trimsLongVietnameseTitleAndArtistTo255Utf8BytesWithoutSplittingCodePoints() {
        String longTitle = repeat("ậệộựửằếốớứ", 8);
        String longArtist = repeat("ẩểổởữẫễỗỡũ", 8);
        assertTrue((longTitle + " - " + longArtist + " - lossless.flac").getBytes(StandardCharsets.UTF_8).length > 255);
        String result = NctDownloadFileNames.forSong("track.flac", longTitle, longArtist, "lossless");
        assertTrue(result.endsWith(".flac"));
        byte[] utf8 = result.getBytes(StandardCharsets.UTF_8);
        assertTrue(utf8.length <= 255, "Expected <= 255 UTF-8 bytes, got " + utf8.length);
        assertEquals(result, new String(utf8, StandardCharsets.UTF_8));
        assertNoDanglingSurrogates(result);
    }

    @Test
    void trimsWithoutSplittingSurrogatePairsAtByteOrPartBoundary() {
        String emojiPart = repeat("🎵", 40);
        String result = NctDownloadFileNames.forSong("track.flac", emojiPart, emojiPart, "lossless");
        assertTrue(result.endsWith(".flac"));
        byte[] utf8 = result.getBytes(StandardCharsets.UTF_8);
        assertTrue(utf8.length <= 255, "Expected <= 255 UTF-8 bytes, got " + utf8.length);
        assertEquals(result, new String(utf8, StandardCharsets.UTF_8));
        assertNoDanglingSurrogates(result);
    }

    private static String repeat(String value, int count) {
        StringBuilder out = new StringBuilder(value.length() * count);
        for (int i = 0; i < count; i++) {
            out.append(value);
        }
        return out.toString();
    }

    private static void assertNoDanglingSurrogates(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isHighSurrogate(c)) {
                assertTrue(i + 1 < value.length() && Character.isLowSurrogate(value.charAt(i + 1)));
                i++;
            } else {
                assertFalse(Character.isLowSurrogate(c));
            }
        }
    }
}
