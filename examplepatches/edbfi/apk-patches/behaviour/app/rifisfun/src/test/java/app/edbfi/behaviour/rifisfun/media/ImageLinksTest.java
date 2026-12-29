// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class ImageLinksTest {
    private static final String UPLOAD = "https://preview.redd.it/abc123def45g1.jpeg?width=1080&format=pjpg&auto=webp&s=0a1b2c";

    private static boolean bare(String link) {
        return ImageLinks.isImage(link, link);
    }

    @Test
    public void showsStillImagesUploadedToReddit() {
        assertTrue(bare(UPLOAD));
        assertTrue(bare("https://preview.redd.it/some-title-v0-abc123.png?width=320&crop=smart&auto=webp&s=0a"));
        assertTrue(bare("https://i.redd.it/abc123.jpg"));
        assertTrue(bare("https://i.redd.it/abc123.PNG"));
        assertTrue(bare("https://I.redd.it/abc123.webp"));
    }

    @Test
    public void leavesOtherLinks() {
        assertFalse(bare("https://i.redd.it/abc123.gif"));
        assertFalse(bare("https://preview.redd.it/abc123.gif?width=320&format=png8&s=0a"));
        assertFalse(bare("https://i.redd.it/abc123"));
        assertFalse(bare("https://i.redd.it/"));
        assertFalse(bare("http://i.redd.it/abc123.jpg"));
        assertFalse(bare("https://i.imgur.com/abc123.jpg"));
        assertFalse(bare("https://i.redd.it.example.com/abc123.jpg"));
        assertFalse(bare(null));
    }

    @Test
    public void keepsTheWordsOfALink() {
        assertFalse(ImageLinks.isImage(UPLOAD, "my cat"));
        assertFalse(ImageLinks.isImage(UPLOAD, "see " + UPLOAD));
        assertFalse(ImageLinks.isImage(UPLOAD, ""));
        assertFalse(ImageLinks.isImage(UPLOAD, null));
        // An address other than the link's own is worth reading.
        assertFalse(ImageLinks.isImage(UPLOAD, "https://preview.redd.it/other.jpeg"));
        assertFalse(ImageLinks.isImage(UPLOAD, "https://example.com/abc123def45g1.jpeg"));
        // The query says nothing more.
        assertTrue(ImageLinks.isImage(UPLOAD, "https://preview.redd.it/abc123def45g1.jpeg"));
    }

    @Test
    public void fitsTheBoxIntoTheDeepestComment() {
        assertEquals(240, ImageLinks.widthDp(1280));
        assertEquals(240, ImageLinks.widthDp(360));
        assertEquals(200, ImageLinks.widthDp(320));
        assertEquals(1, ImageLinks.widthDp(0));
    }

    @Test
    public void fitsAnImageIntoTheBox() {
        assertEquals(0.18f, ImageLinks.scale(4000, 3000, 720, 600, 3), 0.001f);
        assertEquals(0.03f, ImageLinks.scale(1080, 20000, 720, 600, 3), 0.001f);
    }

    @Test
    public void growsASmallImageOnlyToItsSizeInDp() {
        assertEquals(3, ImageLinks.scale(20, 20, 720, 600, 3), 0);
        assertEquals(1.8f, ImageLinks.scale(400, 100, 720, 600, 3), 0.001f);
    }
}
