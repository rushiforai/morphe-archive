// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** What the answers to Sync's Volley requests need of Sync. */
public final class Volley {
    private Volley() {}

    /** The client Volley sends Sync's requests with: the patches make it ask Sync's getter. */
    @Export
    static native OkHttpClient client();
}
