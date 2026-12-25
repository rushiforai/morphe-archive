// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.gfycat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

public class GfycatPreviewsTest {
    private static final String GFYCAT = "https://gfycat.com/HappyRedCat";
    private static final String OTHER = "https://example.org/story";

    private final GfycatPreviews.Links sync = GFYCAT::equals;

    @Test
    public void parsesGfycatPostsAsPlainLinks() throws Exception {
        assertEquals(3, GfycatPreviews.parsedType(sync, new JSONObject().put("url", GFYCAT), 4));
        assertEquals(4, GfycatPreviews.parsedType(sync, new JSONObject().put("url", OTHER), 4));
        assertEquals(11, GfycatPreviews.parsedType(sync, new JSONObject(), 11));
        assertEquals(4, GfycatPreviews.parsedType(sync, null, 4));
    }

    @Test
    public void hidesTheInlinePreviewOfGfycatLinks() {
        assertFalse(GfycatPreviews.showsPreview(sync, GFYCAT, true));
        assertTrue(GfycatPreviews.showsPreview(sync, OTHER, true));
        assertFalse(GfycatPreviews.showsPreview(sync, OTHER, false));
    }
}
