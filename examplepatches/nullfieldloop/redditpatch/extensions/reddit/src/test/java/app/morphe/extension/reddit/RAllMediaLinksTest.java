/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class RAllMediaLinksTest {

    @Test
    public void redditImagesAndGifs() {
        RAllMediaLinks.Media img = RAllMediaLinks.fromLink("https://preview.redd.it/abc123.png?width=640&s=x");
        assertFalse(img.animated);
        assertEquals("abc123", img.key);

        RAllMediaLinks.Media gif = RAllMediaLinks.fromLink("https://i.redd.it/zz9.gif");
        assertTrue(gif.animated);

        // Reddit renders GIF previews as stills with format=png8.
        assertFalse(RAllMediaLinks.isGif("https://preview.redd.it/x.gif?width=320&format=png8&s=1"));
        assertTrue(RAllMediaLinks.isGif("https://preview.redd.it/x.gif?width=320&s=1"));
    }

    @Test
    public void giphyPagesAndMedia() {
        RAllMediaLinks.Media page = RAllMediaLinks.fromLink("https://giphy.com/gifs/funny-cat-AbC123xyz");
        assertTrue(page.animated);
        assertEquals("https://media.giphy.com/media/AbC123xyz/giphy.gif", page.url);
        assertEquals("giphy:abc123xyz", page.key);

        RAllMediaLinks.Media media = RAllMediaLinks.fromLink("https://media3.giphy.com/media/AbC123xyz/giphy.gif?cid=1");
        assertEquals("giphy:abc123xyz", media.key);
        assertEquals("giphy:abc123xyz", RAllMediaLinks.keyOfMetadataId("giphy|AbC123xyz|downsized"));
    }

    @Test
    public void imgurGifvBecomesMp4() {
        RAllMediaLinks.Media m = RAllMediaLinks.fromLink("https://i.imgur.com/QwErTy.gifv");
        assertTrue(m.animated);
        assertNull(m.url);
        assertEquals("https://i.imgur.com/QwErTy.mp4", m.mp4);
        assertEquals("https://i.imgur.com/QwErTy.jpg", m.poster);
    }

    @Test
    public void ignoresOrdinaryLinksAndFindsMediaInText() {
        assertNull(RAllMediaLinks.fromLink("https://www.reddit.com/r/pics/comments/1/x/"));
        assertNull(RAllMediaLinks.fromLink("https://example.com/article"));
        List<RAllMediaLinks.Media> found = RAllMediaLinks.fromText(
            "look https://i.redd.it/a1.jpg and (https://giphy.com/gifs/x-Q9) and https://i.redd.it/a1.jpg again");
        assertEquals(2, found.size());
    }
}
