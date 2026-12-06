// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.markdownlinks;

import android.util.Log;
import app.reseam.runtime.Export;

/**
 * Shows markdown links that Reddit leaves as text as the links they were written as.
 * {@code app.edbfi.behaviour.reddit.links.MarkdownLinks} holds the rules.
 */
public final class MarkdownLinks {
    private static final String TAG = "edbfi";

    private MarkdownLinks() {}

    /** Called with the HTML of every body rif renders as text, before it parses it. Never throws. */
    @Export
    public static String fix(String html) {
        try {
            return app.edbfi.behaviour.reddit.links.MarkdownLinks.fix(html);
        } catch (RuntimeException error) {
            Log.w(TAG, "Fix markdown links failed", error);
            return html;
        }
    }
}
