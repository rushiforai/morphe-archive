// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.network.RedgifsAnswer;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.google.android.exoplayer2.upstream.DataSource;

/** Sync's Redgifs requests, answered before Volley sends them, and Enhanced autoplay's Redgifs videos. */
public final class Redgifs {
    private static final RedgifsAnswer REDGIFS = new RedgifsAnswer(Volley::client);

    private Redgifs() {}

    /** {@link RedgifsAnswer#answer}. */
    @Export
    public static NetworkResponse answer(Request<?> request) {
        return REDGIFS.answer(request);
    }

    /** Wraps each of Sync's two video sources: {@link RedgifsAnswer#autoplay}. */
    @Export
    public static DataSource.Factory autoplay(DataSource.Factory upstream) {
        return REDGIFS.autoplay(upstream);
    }
}
