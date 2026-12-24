// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.tenor.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TenorLinksTest {
    private static final String VIEW = "https://tenor.com/view/cat-dance-gif-7523542997650649169";

    @Test
    public void handlesOnlyTenorLinks() {
        assertTrue(TenorLinks.handles(VIEW));
        assertTrue(TenorLinks.handles("https://media1.tenor.com/m/aGj-frNYMFEAAAAC/cat.gif"));
        assertFalse(TenorLinks.handles("https://example.com/?u=tenor.com"));
        assertFalse(TenorLinks.handles("https://nottenor.com/view/x"));
        assertFalse(TenorLinks.handles("not a link"));
        assertFalse(TenorLinks.handles("ftp://media.tenor.com/x.gif"));
        assertFalse(TenorLinks.handles("https://user@media.tenor.com/x.gif"));
        // A fully qualified host still holds "tenor.com", so Sync sends it to the image server too.
        assertTrue(TenorLinks.handles("https://tenor.com./view/cat-gif-123"));
        assertEquals("https://tenor.com/view/cat-gif-123", TenorLinks.page("https://tenor.com./view/cat-gif-123"));
    }

    @Test
    public void readsTheGifPageWithoutTheQuery() {
        assertEquals(VIEW, TenorLinks.page(VIEW + "?utm_source=share#x"));
        assertEquals("https://tenor.com/en-GB/view/cat-gif-1", TenorLinks.page("https://www.tenor.com/en-GB/view/cat-gif-1"));
        assertEquals(VIEW, TenorLinks.page(VIEW + ".gif"));
        assertEquals("https://tenor.com/es-419/view/cat-gif-1", TenorLinks.page("https://tenor.com/es-419/view/cat-gif-1"));
        assertNull(TenorLinks.page("https://tenor.com/bA1cD.gif"));
        assertNull(TenorLinks.page("https://tenor.com/search/cat-gifs"));
        assertNull(TenorLinks.page("https://media.tenor.com/view/x"));
    }

    @Test
    public void readsAnExtensionInAnyCase() {
        assertEquals(VIEW, TenorLinks.page(VIEW + ".GIF"));
        assertEquals(VIEW, TenorLinks.page(VIEW + ".Mp4/"));
        assertEquals("https://tenor.com/bA1cD.GIF", TenorLinks.shareLink("https://tenor.com/bA1cD.GIF"));
        assertEquals("https://media.tenor.com/x/cat.GIF", TenorLinks.mediaImage("https://media.tenor.com/x/cat.GIF"));
    }

    @Test
    public void takesOnlyTheDefaultPortAndNoUserInfo() {
        // The default port is dropped as http becomes https.
        assertEquals(VIEW, TenorLinks.page("http://tenor.com:80/view/cat-dance-gif-7523542997650649169"));
        assertEquals(VIEW, TenorLinks.page("https://tenor.com:443/view/cat-dance-gif-7523542997650649169"));
        assertEquals("https://media.tenor.com/x/cat.gif", TenorLinks.mediaImage("http://media.tenor.com:80/x/cat.gif"));
        assertNull(TenorLinks.page("https://tenor.com:8443/view/x"));
        assertNull(TenorLinks.page("http://tenor.com:443/view/x"));
        assertNull(TenorLinks.page("https://user@tenor.com/view/x"));
        assertNull(TenorLinks.shareLink("https://tenor.com:8443/bA1cD.gif"));
        assertNull(TenorLinks.mediaImage("https://media.tenor.com:8443/x/cat.gif"));
    }

    @Test
    public void readsOnlyShareLinksAsShareLinks() {
        assertEquals("https://tenor.com/bA1cD.gif", TenorLinks.shareLink("http://www.tenor.com/bA1cD.gif?x=1#y"));
        // Tenor's own pages, and a view page, which has its own rule.
        assertNull(TenorLinks.shareLink("https://tenor.com/search/cat-gifs"));
        assertNull(TenorLinks.shareLink("https://tenor.com/gifmaker"));
        assertNull(TenorLinks.shareLink(VIEW + ".gif"));
        assertNull(TenorLinks.shareLink("https://help.tenor.com/bA1cD.gif"));
    }

    @Test
    public void takesImagesOnlyFromTenorsMediaHosts() {
        assertEquals("https://media1.tenor.com/m/aGj-frNYMFEAAAAC/cat.gif",
                TenorLinks.mediaImage("https://Media1.Tenor.com/m/aGj-frNYMFEAAAAC/cat.gif#x"));
        assertEquals("https://c.tenor.com/x/cat.webp", TenorLinks.mediaImage("https://c.tenor.com/x/cat.webp"));
        assertNull(TenorLinks.mediaImage("https://media.tenor.com/x/page.html"));
        assertNull(TenorLinks.mediaImage("https://help.tenor.com/x/cat.gif"));
        assertNull(TenorLinks.mediaImage("https://media.tenor.com.example.org/x/cat.gif"));
        assertTrue(TenorLinks.isMediaUrl("https://media.tenor.com/aGj-frNYMFEAAAAN/cat.png"));
        assertFalse(TenorLinks.isMediaUrl("http://media.tenor.com/aGj-frNYMFEAAAAN/cat.png"));
        assertFalse(TenorLinks.isMediaUrl("https://tenor.com/aGj-frNYMFEAAAAN/cat.png"));
        assertFalse(TenorLinks.isMediaUrl("https://media.tenor.com:8443/x.png"));
        assertFalse(TenorLinks.isMediaUrl("https://x@media.tenor.com/x.png"));
    }
}
