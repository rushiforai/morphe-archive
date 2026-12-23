// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit.morecomments;

import app.edbfi.extension.syncforreddit.volley.Volley;
import app.edbfi.runtime.syncforreddit.network.MoreCommentsAnswer;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;

/** Sync's "View more" request, answered before Volley sends it. */
public final class MoreComments {
    private MoreComments() {}

    /** {@link MoreCommentsAnswer#answer}. */
    @Export
    public static NetworkResponse answer(Request<?> request) {
        return MoreCommentsAnswer.answer(request, Volley::client);
    }
}
