/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.junit.Test;

public class RAllMediaSourcesTest {

    @Test
    public void youtubeLinksBecomeThumbnailPreviews() {
        for (String url : Arrays.asList(
                "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                "https://youtube.com/watch?feature=share&amp;v=dQw4w9WgXcQ&t=10",
                "https://youtu.be/dQw4w9WgXcQ?si=abc",
                "https://m.youtube.com/shorts/dQw4w9WgXcQ")) {
            RAllMediaLinks.Media m = RAllMediaLinks.embedPreview(url);
            assertEquals(url, "youtube:dQw4w9WgXcQ", m.key);
            assertEquals("https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg", m.url);
            assertEquals(RAllMediaLinks.SOURCE_YOUTUBE, m.source);
            assertTrue(m.openUrl.contains("dQw4w9WgXcQ"));
        }
        assertNull(RAllMediaLinks.embedPreview("https://www.youtube.com/@somechannel"));
        // Link posts and tapped links still treat YouTube as a normal link.
        assertNull(RAllMediaLinks.fromLink("https://youtu.be/dQw4w9WgXcQ"));
    }

    @Test
    public void instagramLinksBecomeCards() {
        RAllMediaLinks.Media m = RAllMediaLinks.embedPreview("https://www.instagram.com/reel/C1a2B3c4D5e/?igsh=x");
        assertEquals("instagram:C1a2B3c4D5e", m.key);
        assertTrue(m.card);
        assertNull(m.url);
        assertEquals(RAllMediaLinks.SOURCE_INSTAGRAM, m.source);
        assertEquals("instagram:Xy_9", RAllMediaLinks.embedPreview("https://instagram.com/someone/p/Xy_9").key);
        assertNull(RAllMediaLinks.embedPreview("https://www.instagram.com/someone/"));
    }

    @Test
    public void keyOfMatchesPreviewsSoTheirLinksAreHidden() {
        assertEquals("youtube:dQw4w9WgXcQ", RAllMediaLinks.keyOf("https://youtu.be/dQw4w9WgXcQ"));
    }

    @Test
    public void sourcesAndFiltering() {
        List<RAllMediaLinks.Media> media = RAllMediaLinks.fromText(
            "https://i.redd.it/a1.jpg https://giphy.com/gifs/AbC https://youtu.be/dQw4w9WgXcQ "
                + "https://www.instagram.com/p/Xy9/");
        assertEquals(4, media.size());
        assertEquals(RAllMediaLinks.SOURCE_REDDIT, media.get(0).source);
        assertEquals(RAllMediaLinks.SOURCE_OTHER, media.get(1).source);
        assertEquals(RAllMediaLinks.SOURCE_YOUTUBE, media.get(2).source);
        assertEquals(RAllMediaLinks.SOURCE_INSTAGRAM, media.get(3).source);

        List<RAllMediaLinks.Media> shown = RAllMediaLinks.filterBySource(media,
            new HashSet<>(Arrays.asList(RAllMediaLinks.SOURCE_REDDIT, RAllMediaLinks.SOURCE_YOUTUBE)));
        assertEquals(2, shown.size());
        assertEquals("a1", shown.get(0).key);
        assertEquals("youtube:dQw4w9WgXcQ", shown.get(1).key);
    }
}
