package me.toidicakhia.extension.htnct;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
