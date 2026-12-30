package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AlbumFromTitleTest {
    @Test
    public void onlyAlbumsSinglesAndEpsCount() {
        assertTrue(AlbumFromTitle.isAlbum("MPREb_abcdefghijk"));
        // An artist, the song's credits, a playlist, one of the user's own uploads.
        assertFalse(AlbumFromTitle.isAlbum("UCabcdefghijklmnopqrstuv"));
        assertFalse(AlbumFromTitle.isAlbum("MPTCabcdefghijk"));
        assertFalse(AlbumFromTitle.isAlbum("VLRDAMVMabcdefghijk"));
        assertFalse(AlbumFromTitle.isAlbum("FEmusic_library_privately_owned_release_detailabc"));
        assertFalse(AlbumFromTitle.isAlbum(null));
    }

    @Test
    public void theDescriptionNamesWhatATapDoes() {
        assertEquals("Hotel California, Go to album", AlbumFromTitle.label("Hotel California ", "Go to album"));
        // Without either, YouTube Music's own stays.
        assertNull(AlbumFromTitle.label("Hotel California", null));
        assertNull(AlbumFromTitle.label("Hotel California", " "));
        assertNull(AlbumFromTitle.label("", "Go to album"));
        assertNull(AlbumFromTitle.label(null, "Go to album"));
    }
}
