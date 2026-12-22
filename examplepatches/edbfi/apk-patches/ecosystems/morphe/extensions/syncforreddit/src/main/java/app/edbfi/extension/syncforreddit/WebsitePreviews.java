// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

/**
 * Website previews, a Sync Ultra feature: the image a page names for link previews, which the app loaded from its
 * developer's image server. The phone now reads it from the page itself, through the shared runtime's
 * {@code WebsitePreviews}; this is its switch, which {@link ImageServer#build} reads.
 */
public final class WebsitePreviews {
    private WebsitePreviews() {}

    /** Turned on by the "Enable Sync Ultra" patch. */
    public static boolean isEnabled() {
        return false;
    }
}
