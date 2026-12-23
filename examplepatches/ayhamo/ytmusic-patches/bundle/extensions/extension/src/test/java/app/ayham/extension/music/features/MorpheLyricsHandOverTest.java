package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Downloaded songs' lyrics are Morphe's to keep (2.7.0): the ones we kept move over, the popup's answer holds. */
public class MorpheLyricsHandOverTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File write(String name, String text) throws Exception {
        File f = new File(tmp.getRoot(), name);
        Files.write(f.toPath(), text.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    private static String read(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    @Test
    public void aSongsLyricsAndRawFileMove() throws Exception {
        File ours = write("a.lrc", "[00:01.00]one"), raw = write("a.lrc.raw", "<tt/>");
        File morphe = new File(tmp.getRoot(), "downloaded/a.lrc");
        assertTrue(OfflineIndex.moveLyrics(ours, morphe));
        assertEquals("[00:01.00]one", read(morphe));
        assertEquals("<tt/>", read(new File(morphe.getPath() + ".raw")));
        assertFalse(ours.exists() || raw.exists() || new File(morphe.getPath() + ".part").exists());
    }

    @Test
    public void lyricsMorpheAlreadyHasWin() throws Exception {
        File ours = write("b.lrc", "old"), morphe = write("m.lrc", "new");
        assertTrue(OfflineIndex.moveLyrics(ours, morphe));
        assertEquals("new", read(morphe));
        assertFalse(ours.exists());
    }

    @Test
    public void nothingIsLostWithoutMorphesStore() throws Exception {
        File ours = write("c.lrc", "kept");
        assertFalse(OfflineIndex.moveLyrics(ours, null));
        assertEquals("kept", read(ours));
    }

    private static DownloadChoice.Choice lyrics(boolean on) {
        DownloadChoice.Choice c = new DownloadChoice.Choice();
        c.lyrics = on;
        return c;
    }

    @Test
    public void thePopupsAnswerDecidesForTheSong() {
        DownloadChoice.answered("song-off", false, lyrics(false));
        DownloadChoice.answered("song-on", false, lyrics(true));
        assertFalse(DownloadChoice.lyricsFor("song-off"));
        assertTrue(DownloadChoice.lyricsFor("song-on"));
        // asking does not use the answer up: the song's save still needs it
        assertFalse(DownloadChoice.lyricsFor("song-off"));
    }

    @Test
    public void aPlaylistIsKnownByItsPageIdToo() {
        DownloadChoice.answered("VLPL1", true, lyrics(false));
        assertFalse(DownloadChoice.lyricsFor("PL1"));
        assertFalse(DownloadChoice.lyricsFor("VLPL1"));
    }

    @Test
    public void aSaveThePopupWasNotAskedAboutIsMorphes() {
        assertTrue(DownloadChoice.lyricsFor("never-asked"));
        assertTrue(DownloadChoice.lyricsFor(null));
    }
}
