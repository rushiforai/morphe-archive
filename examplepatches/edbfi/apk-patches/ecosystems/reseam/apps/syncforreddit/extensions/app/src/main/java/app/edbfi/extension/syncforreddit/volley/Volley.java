// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit.volley;

import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** What the answers to Sync's Volley requests need of Sync. */
public final class Volley {
    private Volley() {}

    /** The client Volley sends Sync's requests with: Volley.kt writes its body, for the patches that depend on it. */
    @Export
    public static native OkHttpClient client();
}
