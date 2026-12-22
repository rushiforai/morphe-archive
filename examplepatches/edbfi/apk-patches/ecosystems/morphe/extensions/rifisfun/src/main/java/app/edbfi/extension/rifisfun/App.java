// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import app.edbfi.runtime.net.http.Http;

/** The app's context, which the extension patch hands over first thing in {@code Application.onCreate}. */
public final class App {
    static final String TAG = "edbfi";
    /** How long the extension's own requests wait to connect and for each read. */
    static final int TIMEOUT_MS = 20_000;

    private static volatile Context context;

    private App() {}

    public static void init(Application application) {
        context = application.getApplicationContext();
    }

    /**
     * The User-Agent the app sends Reddit, for requests the extension sends Reddit itself: the extension patch makes
     * this return what the app's own method for it does, which Spoof client sets. As built, the system's.
     */
    public static String redditUserAgent() {
        return Http.systemUserAgent();
    }

    /** The extension's own preferences, apart from the app's; null before the app started. */
    static SharedPreferences preferences() {
        Context app = context;
        return app == null ? null : app.getSharedPreferences("app.edbfi.extension.rifisfun", Context.MODE_PRIVATE);
    }
}
