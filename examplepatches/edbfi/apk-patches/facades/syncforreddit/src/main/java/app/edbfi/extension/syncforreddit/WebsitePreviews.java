// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.content.SharedPreferences;
import app.reseam.runtime.Export;
import okhttp3.OkHttpClient;

/** Enable Sync Ultra's website previews in Sync's image client: the shared runtime's {@code WebsitePreviews}. */
public final class WebsitePreviews {
    private WebsitePreviews() {}

    /** Adds website previews to Sync's image client as it is built. */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviews.addTo(builder);
    }

    /**
     * Whether the user turned website previews on, read in place of Sync's getBoolean(key, {@code stock}). Sync had them
     * on by default, when its server loaded the pages: now the phone does, and each site sees its address.
     */
    @Export
    public static boolean on(SharedPreferences settings, String key, boolean stock) {
        return app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviews.on(settings, key);
    }
}
