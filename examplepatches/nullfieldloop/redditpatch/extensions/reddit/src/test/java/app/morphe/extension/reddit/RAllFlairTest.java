/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.json.JSONArray;
import org.junit.Test;

public class RAllFlairTest {
    @Test
    public void splitsRichTextIntoTextAndEmoji() throws Exception {
        JSONArray rich = new JSONArray("[{\"e\":\"emoji\",\"a\":\":snoo_hug:\",\"u\":\"https://emoji.redditmedia.com/x.png\"},"
            + "{\"e\":\"text\",\"t\":\" Wholesome\"}]");
        List<RAllFlair.Part> parts = RAllFlair.parts(rich, ":snoo_hug: Wholesome");
        assertEquals(2, parts.size());
        assertTrue(parts.get(0).isEmoji());
        assertEquals(":snoo_hug:", parts.get(0).text);
        assertEquals("https://emoji.redditmedia.com/x.png", parts.get(0).emojiUrl);
        assertFalse(parts.get(1).isEmoji());
        assertEquals("Wholesome", RAllFlair.plainText(parts));
    }

    @Test
    public void plainTextLosesEmojiCodesWithoutRichText() {
        List<RAllFlair.Part> parts = RAllFlair.parts(null, ":a1: News :b_2:");
        assertEquals(1, parts.size());
        assertEquals("News", parts.get(0).text);
        assertTrue(RAllFlair.parts(new JSONArray(), ":only_emoji:").isEmpty());
        assertTrue(RAllFlair.parts(null, null).isEmpty());
    }

    @Test
    public void skipsEmojiWithoutAnHttpsUrl() throws Exception {
        JSONArray rich = new JSONArray("[{\"e\":\"emoji\",\"a\":\":x:\",\"u\":\"http://bad\"},{\"e\":\"text\",\"t\":\"OC\"}]");
        List<RAllFlair.Part> parts = RAllFlair.parts(rich, ":x: OC");
        assertEquals(1, parts.size());
        assertEquals("OC", RAllFlair.plainText(parts));
    }
}
