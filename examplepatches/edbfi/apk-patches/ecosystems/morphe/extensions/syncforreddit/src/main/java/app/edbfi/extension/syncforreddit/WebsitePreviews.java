// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.behaviour.tenor.api.TenorLinks;
import app.edbfi.behaviour.web.previews.OpenGraph;
import app.edbfi.behaviour.web.previews.PublicAddress;

/**
 * Website previews, a Sync Ultra feature: the image a page names for link previews ({@link OpenGraph}), which the app
 * loaded from its developer's image server ({@link ImageServer}). The phone now reads it from the page itself.
 */
public final class WebsitePreviews {
    /** How long a website preview may take to load its page and its image's headers. */
    static final long DEADLINE_MS = 15_000;
    /** How long reading a page may take once it answers: a site that slow is remembered. */
    static final long PAGE_READ_MS = 10_000;

    private WebsitePreviews() {}

    /** Turned on by the "Enable Sync Ultra" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /**
     * Whether the link is a website preview's: an https link that isn't Tenor's (Fix Tenor previews handles those) or
     * Gfycat's (Gfycat shut down).
     */
    static boolean isWebsite(String link) {
        return OpenGraph.handles(link) && !TenorLinks.handles(link) && !PublicAddress.onDomain(OpenGraph.host(link), "gfycat.com");
    }
}
