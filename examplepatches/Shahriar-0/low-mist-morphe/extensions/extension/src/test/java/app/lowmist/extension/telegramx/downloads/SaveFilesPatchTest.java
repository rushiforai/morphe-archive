package app.lowmist.extension.telegramx.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SaveFilesPatchTest {

    @Test
    public void normalNameIsNotChanged() {
        assertEquals("Artist - Song.mp3", SaveFilesPatch.getFileName("Artist - Song.mp3", "mp3"));
    }

    @Test
    public void missingExtensionIsAdded() {
        assertEquals("Song.mp3", SaveFilesPatch.getFileName("Song", "mp3"));
        assertEquals("Song", SaveFilesPatch.getFileName("Song", null));
    }

    @Test
    public void invalidCharactersAreReplaced() {
        assertEquals("AC_DC_ Live.flac", SaveFilesPatch.getFileName("AC/DC: Live.flac", "flac"));
    }

    @Test
    public void nameIsNeverEmptyOrHidden() {
        for (String name : new String[]{"", ".mp3", "...", "  .mp3"}) {
            String result = SaveFilesPatch.getFileName(name, "mp3");
            assertFalse(result, result.startsWith("."));
            assertTrue(result, result.length() > ".mp3".length());
        }
    }

    @Test
    public void longNameKeepsItsExtension() {
        String result = SaveFilesPatch.getFileName("\uD83C\uDFB5".repeat(200) + ".mp3", "mp3");
        assertTrue(result.length() < 130);
        assertTrue(result.endsWith("\uD83C\uDFB5.mp3"));
    }

    @Test
    public void typeOfTheExtensionIsPreferred() {
        assertEquals("audio/mpeg", SaveFilesPatch.getMimeType("audio/mp3", "audio/mpeg"));
        assertEquals("audio/x-something", SaveFilesPatch.getMimeType("Audio/X-Something", null));
        assertEquals("application/octet-stream", SaveFilesPatch.getMimeType("", null));
    }
}
