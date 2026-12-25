// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ImgurLinksTest {
    @Test
    public void readsTheAlbumIdOfAlbumLinks() {
        assertEquals("AbC1234", ImgurLinks.linkAlbumId("https://imgur.com/a/AbC1234"));
        assertEquals("AbC1234", ImgurLinks.linkAlbumId("https://m.imgur.com/a/AbC1234/"));
        assertEquals("AbC1234", ImgurLinks.linkAlbumId("http://imgur.com/gallery/AbC1234?lr=0"));
        assertEquals("aBc12", ImgurLinks.linkAlbumId("https://imgur.com/gallery/aBc12.json"));
        assertEquals("AbC1234", ImgurLinks.linkAlbumId("https://imgur.com/t/funny/AbC1234"));
        assertEquals("rIDUyCA", ImgurLinks.linkAlbumId("https://imgur.com/a/purrfect-gallery-rIDUyCA"));
        assertEquals("kU6UtqW", ImgurLinks.linkAlbumId("https://imgur.com/gallery/06-lander-kU6UtqW"));
    }

    @Test
    public void rejectsOtherLinks() {
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.linkAlbumId("https://imgur.com/AbC1234"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.linkAlbumId("https://imgur.com/a/"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.linkAlbumId("https://imgur.com/t/funny"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.linkAlbumId("https://imgur.com/a/my-cats"));
    }

    @Test
    public void cutsTheTitleOffIds() {
        assertEquals("AbC1234", ImgurLinks.withoutTitle("funny-cat-AbC1234"));
        assertEquals("aBc12", ImgurLinks.withoutTitle("old-post-aBc12"));
        assertEquals("AbC1234.jpg", ImgurLinks.withoutTitle("funny-cat-AbC1234.jpg"));
        assertEquals("AbC1234", ImgurLinks.withoutTitle("AbC1234"));
        // Not an ID after the last dash: left as it was.
        assertEquals("100yq-224", ImgurLinks.withoutTitle("100yq-224"));
        assertEquals("my-cats", ImgurLinks.withoutTitle("my-cats"));
        assertEquals("-AbC1234", ImgurLinks.withoutTitle("-AbC1234"));
    }

    @Test
    public void takesTheIdFromTheEndOfATitledLink() {
        assertEquals("ughL505", ImgurLinks.withoutTitle("demand-experienced-linux-gurus-is-steep-march-2000-ughL505"));
        assertEquals("gjUctpc", ImgurLinks.withoutTitle("theosophy-figures-gjUctpc"));
        assertEquals("gjUctpc?x=1#2", ImgurLinks.withoutTitle("theosophy-figures-gjUctpc?x=1#2"));
        assertEquals("gjUctpc.jpg", ImgurLinks.withoutTitle("theosophy-figures-gjUctpc.jpg"));
        // Old posts' IDs have 5 characters.
        assertEquals("nEGrc", ImgurLinks.withoutTitle("some-title-nEGrc"));
    }

    @Test
    public void leavesOtherSegmentsAsTheyWere() {
        assertEquals("AbC1234", ImgurLinks.withoutTitle("AbC1234"));
        assertEquals("AbC1234.jpg", ImgurLinks.withoutTitle("AbC1234.jpg"));
        assertEquals("xIolo_d.jpg", ImgurLinks.withoutTitle("xIolo_d.jpg"));
        // Not a 5- or 7-character ID after the dash.
        assertEquals("AbC1234-mobile", ImgurLinks.withoutTitle("AbC1234-mobile"));
        assertEquals("a-AbC123", ImgurLinks.withoutTitle("a-AbC123"));
        assertEquals("-AbC1234", ImgurLinks.withoutTitle("-AbC1234"));
        assertEquals("a-b", ImgurLinks.withoutTitle("a-b"));
        // A dash after the ID's end is not part of the name.
        assertEquals("AbC1234?q=a-bcdefgh", ImgurLinks.withoutTitle("AbC1234?q=a-bcdefgh"));
        assertEquals("", ImgurLinks.withoutTitle(""));
        assertNull(ImgurLinks.withoutTitle(null));
    }

    @Test
    public void readsTitledTagLinks() {
        assertEquals("AbC1234", ImgurLinks.linkAlbumId("https://imgur.com/t/cats/funny-cat-AbC1234"));
        assertEquals("aBc12", ImgurLinks.linkAlbumId("https://imgur.com/t/aww/aBc12#0"));
    }

    @Test
    public void takesOnlyFiveOrSevenCharacterIdsAfterATitle() {
        // The ID rule is Imgur's: anything else after the last dash is no ID, and the segment is no ID either.
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.id("AbC1234-mobile"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.id("title-AbC123"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.id("title-AbC12345"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.linkAlbumId("https://imgur.com/a/x-mobile"));
        assertEquals("AbC1234", ImgurLinks.id("title-AbC1234.gifv"));
        assertEquals("AbC12", ImgurLinks.id("AbC12"));
        // Whatever follows the ID is not part of it, a Markdown backtick included.
        assertEquals("AbC1234", ImgurLinks.id("AbC1234`"));
        assertEquals("AbC1234", ImgurLinks.id("title-AbC1234`"));
        assertEquals("AbC1234", ImgurLinks.id("title-AbC1234#0"));
        assertEquals("AbC1234", ImgurLinks.id("AbC1234?x=1"));
        assertEquals("AbC1234`", ImgurLinks.withoutTitle("title-AbC1234`"));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.id(null));
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.id(""));
    }

    private static final String RIF_PROXY = "https://api.redditisfun.com/api/imgur/3/";

    @Test
    public void readsTheAlbumIdOfRifsProxyUrl() {
        assertEquals("AbC1234", ImgurLinks.rifProxyAlbumId(RIF_PROXY + "album/AbC1234"));
        assertEquals("AbC1234", ImgurLinks.rifProxyAlbumId(RIF_PROXY + "gallery/album/AbC1234"));
        assertEquals("aBc12", ImgurLinks.rifProxyAlbumId(RIF_PROXY + "album/aBc12"));
        // The viewer takes a titled link's whole segment for the ID.
        assertEquals("rIDUyCA", ImgurLinks.rifProxyAlbumId(RIF_PROXY + "gallery/album/purrfect-gallery-rIDUyCA"));
        // It percent-encodes the segment (Uri.Builder.appendPath), so a backtick Markdown left arrives as %60.
        assertEquals("AbC1234", ImgurLinks.rifProxyAlbumId(RIF_PROXY + "album/AbC1234%60"));
        assertEquals("AbC1234", ImgurLinks.rifProxyAlbumId(RIF_PROXY + "gallery/album/funny-cat-AbC1234%60"));
    }

    @Test
    public void rejectsOtherRifProxyUrls() {
        for (String url : new String[] {
            RIF_PROXY + "album/AbC1234/cover",
            RIF_PROXY + "image/AbC1234",
            RIF_PROXY + "x/album/AbC1234",
            "https://api.redditisfun.com/album/AbC1234",
            RIF_PROXY + "album/",
            RIF_PROXY + "album/..%2Fx",
            RIF_PROXY + "album/AbC1234`",
            "null",
        }) {
            assertThrows(url, IllegalArgumentException.class, () -> ImgurLinks.rifProxyAlbumId(url));
        }
        assertThrows(IllegalArgumentException.class, () -> ImgurLinks.rifProxyAlbumId(null));
    }

    @Test
    public void albumIdOrNullNeverThrows() {
        assertEquals("AbC1234", ImgurLinks.albumIdOrNull("https://imgur.com/a/title-AbC1234#0"));
        assertNull(ImgurLinks.albumIdOrNull("https://imgur.com/a/AbC1234`"));
        assertNull(ImgurLinks.albumIdOrNull("https://imgur.com/AbC1234"));
        assertNull(ImgurLinks.albumIdOrNull("https://imgur.com/a/"));
        assertNull(ImgurLinks.albumIdOrNull("not a url"));
        assertNull(ImgurLinks.albumIdOrNull(null));
    }

    @Test
    public void knowsImgursOwnPages() {
        assertTrue(ImgurLinks.isPage("https://imgur.com/a/AbC1234"));
        assertTrue(ImgurLinks.isPage("http://www.imgur.com/gallery/AbC1234"));
        assertTrue(ImgurLinks.isPage("https://m.imgur.com/a/AbC1234"));
        assertTrue(ImgurLinks.isPage("https://M.Imgur.com/t/cats/AbC1234"));
        assertTrue(ImgurLinks.isPage("https://i.imgur.com/AbC1234.jpg"));
        assertTrue(ImgurLinks.isPage("https://IMGUR.COM"));
        assertFalse(ImgurLinks.isPage("https://i.redd.it/AbC1234.jpg"));
        assertFalse(ImgurLinks.isPage("https://example.org/?url=https://imgur.com/a/AbC1234"));
        assertFalse(ImgurLinks.isPage(""));
        assertFalse(ImgurLinks.isPage("https://imgur.com.invalid/a/AbC1234"));
        assertFalse(ImgurLinks.isPage("https://imgur.com:8443/a/AbC1234"));
        assertFalse(ImgurLinks.isPage("https://user@imgur.com/a/AbC1234"));
        assertFalse(ImgurLinks.isPage("ftp://imgur.com/a/AbC1234"));
        assertFalse(ImgurLinks.isPage("https://api.imgur.com/3/album/AbC1234"));
        assertFalse(ImgurLinks.isPage("https://imgur.com/a/AbC1234`"));
        assertFalse(ImgurLinks.isPage("imgur.com/a/AbC1234"));
        assertFalse(ImgurLinks.isPage(null));
    }

    @Test
    public void idsAreLettersAndDigits() {
        assertTrue(ImgurLinks.isId("AbC1234"));
        assertFalse(ImgurLinks.isId("../x"));
        assertFalse(ImgurLinks.isId("a/b"));
        assertFalse(ImgurLinks.isId(""));
        assertFalse(ImgurLinks.isId(null));
    }
}
