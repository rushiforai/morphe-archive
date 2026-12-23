// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.network.MoreCommentsAnswer;

/** The switch of {@link MoreCommentsAnswer}, which {@link VolleyHook} reads. */
public final class MoreComments {
    private MoreComments() {}

    /** Turned on by the "Fix View more comments" patch. */
    public static boolean isEnabled() {
        return false;
    }
}
