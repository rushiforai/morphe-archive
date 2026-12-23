// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.network.RedgifsAnswer;
import com.google.android.exoplayer2.upstream.DataSource;

/** The switch of {@link RedgifsAnswer}, which {@link VolleyHook} reads, and its video source. */
public final class Redgifs {
    private Redgifs() {}

    /** Turned on by the "Fix Redgifs" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /** Wraps each of Sync's two video sources: {@link RedgifsAnswer#autoplay}. */
    public static DataSource.Factory autoplay(DataSource.Factory upstream) {
        return RedgifsAnswer.autoplay(upstream);
    }
}
