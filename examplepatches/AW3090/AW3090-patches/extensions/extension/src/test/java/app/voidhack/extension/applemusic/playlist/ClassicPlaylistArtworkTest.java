package app.voidhack.extension.applemusic.playlist;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ClassicPlaylistArtworkTest {

    @Test
    public void deferredRecipeVersionOnlyMatchesPointOne() {
        assertTrue(ClassicPlaylistArtwork.isDeferredRecipeVersion("0.1"));
        assertFalse(ClassicPlaylistArtwork.isDeferredRecipeVersion(null));
        assertFalse(ClassicPlaylistArtwork.isDeferredRecipeVersion(""));
        assertFalse(ClassicPlaylistArtwork.isDeferredRecipeVersion("0.0"));
        assertFalse(ClassicPlaylistArtwork.isDeferredRecipeVersion("1.0"));
    }

    @Test
    public void sanitizeRecipeVersionClearsDeferredAndKeepsExplicitVersions() {
        assertNull(ClassicPlaylistArtwork.sanitizeRecipeVersion("0.1"));
        assertNull(ClassicPlaylistArtwork.sanitizeRecipeVersion(null));
        assertEquals("0.0", ClassicPlaylistArtwork.sanitizeRecipeVersion("0.0"));
        assertEquals("1.0", ClassicPlaylistArtwork.sanitizeRecipeVersion("1.0"));
    }

    @Test
    public void normalizeCustomArtworkUrlsRejectsMissingOrBlankEntries() {
        assertNull(ClassicPlaylistArtwork.normalizeCustomArtworkUrls(null));
        assertNull(ClassicPlaylistArtwork.normalizeCustomArtworkUrls(Collections.emptyList()));
        assertNull(ClassicPlaylistArtwork.normalizeCustomArtworkUrls(Collections.singletonList("")));
        assertNull(ClassicPlaylistArtwork.normalizeCustomArtworkUrls(Collections.singletonList("   ")));
        assertNull(ClassicPlaylistArtwork.normalizeCustomArtworkUrls(Collections.singletonList(null)));
        assertNull(ClassicPlaylistArtwork.normalizeCustomArtworkUrls(Arrays.asList("", "  ", null)));
    }

    @Test
    public void normalizeCustomArtworkUrlsPreservesRealCustomPhotoOrLegacyUrls() {
        List<String> localPhoto = Collections.singletonList("file:///data/user/0/com.apple.android.music/cache/temp_playlist_image_upload.png");
        assertSame(localPhoto, ClassicPlaylistArtwork.normalizeCustomArtworkUrls(localPhoto));

        List<String> mixed = Arrays.asList("", "https://is1-ssl.mzstatic.com/image/thumb/cover.jpg");
        assertSame(mixed, ClassicPlaylistArtwork.normalizeCustomArtworkUrls(mixed));
    }
}
