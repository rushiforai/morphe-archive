// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

/**
 * Unwraps Reddit's media viewer links, {@code reddit.com/media?url=<image URL>}, which the app opens as a post.
 * {@code app.edbfi.behaviour.reddit.links.MediaLinks} holds the rules.
 */
public final class MediaLinks {
    private MediaLinks() {}

    /** Called first by the app's in-app link opener. Returns the wrapped image URL, or the link unchanged. */
    public static String unwrap(String url) {
        return app.edbfi.behaviour.reddit.links.MediaLinks.unwrap(url);
    }
}
