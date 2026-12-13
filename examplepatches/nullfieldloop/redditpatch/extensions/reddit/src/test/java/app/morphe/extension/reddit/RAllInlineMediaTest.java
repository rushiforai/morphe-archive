/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.json.JSONObject;
import org.junit.Test;

public class RAllInlineMediaTest {

    @Test
    public void giphyEmbedWithoutUsableMetadataUsesTheHtmlLink() throws Exception {
        // Text has only the embed marker; the rendered HTML links the giphy page (as seen on device).
        String body = "![gif](giphy|l2SqjpaT8OX959Oel)";
        String html = "&lt;div class=\"md\"&gt;&lt;p&gt;&lt;a href=\"https://giphy.com/gifs/l2SqjpaT8OX959Oel\"&gt;"
            + "https://giphy.com/gifs/l2SqjpaT8OX959Oel&lt;/a&gt;&lt;/p&gt;&lt;/div&gt;";
        List<RAllMediaLinks.Media> media = RAllComments.inlineMedia(null, body, html);
        assertEquals(1, media.size());
        assertEquals("https://media.giphy.com/media/l2SqjpaT8OX959Oel/giphy.gif", media.get(0).url);
        assertTrue(media.get(0).animated);
    }

    @Test
    public void giphyMetadataWithPageLinkOrNoSourceUsesDirectMedia() throws Exception {
        JSONObject meta = new JSONObject("{\"giphy|26uf3jBfDsyOYz8sM|downsized\":{\"status\":\"valid\",\"e\":\"AnimatedImage\","
            + "\"s\":{\"x\":200,\"y\":150,\"gif\":\"https://giphy.com/gifs/26uf3jBfDsyOYz8sM\"}},"
            + "\"giphy|26ufcnltsOXJlsMdq\":{\"status\":\"valid\",\"e\":\"AnimatedImage\"}}");
        List<RAllMediaLinks.Media> media = RAllComments.inlineMedia(meta,
            "![gif](giphy|26uf3jBfDsyOYz8sM|downsized) ![gif](giphy|26ufcnltsOXJlsMdq)", null);
        assertEquals(2, media.size());
        assertEquals("https://media.giphy.com/media/26uf3jBfDsyOYz8sM/giphy.gif", media.get(0).url);
        assertEquals(RAllMediaLinks.SOURCE_OTHER, media.get(0).source);
        assertEquals(200, media.get(0).width);
        assertEquals("https://media.giphy.com/media/26ufcnltsOXJlsMdq/giphy.gif", media.get(1).url);
    }

    @Test
    public void uploadedImageWithoutSourceFallsBackToIReddIt() throws Exception {
        JSONObject meta = new JSONObject("{\"abc123\":{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/png\"},"
            + "\"def456\":{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/jpg\","
            + "\"s\":{\"x\":10,\"y\":20,\"u\":\"https://preview.redd.it/def456.jpg?width=10&amp;s=x\"}},"
            + "\"bad\":{\"status\":\"failed\"}}");
        List<RAllMediaLinks.Media> media = RAllComments.inlineMedia(meta, "![img](abc123) ![img](def456)", null);
        assertEquals(2, media.size());
        assertEquals("https://i.redd.it/abc123.png", media.get(0).url);
        assertEquals(RAllMediaLinks.SOURCE_REDDIT, media.get(0).source);
        assertEquals("https://preview.redd.it/def456.jpg?width=10&s=x", media.get(1).url);
    }

    @Test
    public void htmlLinksDoNotDuplicateMetadataMedia() throws Exception {
        JSONObject meta = new JSONObject("{\"giphy|AbC\":{\"status\":\"valid\",\"e\":\"AnimatedImage\"}}");
        String html = "&lt;a href=\"https://giphy.com/gifs/AbC\"&gt;x&lt;/a&gt; &lt;a href=\"https://example.com/page\"&gt;y&lt;/a&gt;";
        assertEquals(1, RAllComments.inlineMedia(meta, "![gif](giphy|AbC)", html).size());
    }
}
