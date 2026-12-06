// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WebsitePreviewsTest {
    @Test
    public void leavesGfycatToItsOwnPreviews() {
        assertFalse(WebsitePreviews.isWebsite("https://gfycat.com/SomeName"));
        assertFalse(WebsitePreviews.isWebsite("https://thumbs.gfycat.com/SomeName.jpg"));
        assertTrue(WebsitePreviews.isWebsite("https://example.org/gfycat.com"));
    }
}
