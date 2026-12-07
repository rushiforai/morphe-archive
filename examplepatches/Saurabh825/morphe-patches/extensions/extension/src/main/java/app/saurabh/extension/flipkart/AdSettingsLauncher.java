package app.saurabh.extension.flipkart;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

/**
 * Called from the hook injected into {@code ChromeCustomTabsMiddleware.dispatch()}: when the
 * tapped action carries our marker URL, open the settings screen instead of a browser.
 */
public final class AdSettingsLauncher {

    /** Marker URL put into the injected Account-tab row by {@link AdFilter}. */
    public static final String SETTINGS_URL = "saurabh://settings";

    /** @return true if the URL was ours and the settings screen was started (caller must stop). */
    public static boolean tryOpen(Context context, String url) {
        if (context == null || !SETTINGS_URL.equals(url)) return false;
        try {
            Intent intent = new Intent(context, AdSettingsActivity.class);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            return false; // fall through to the app's normal handling
        }
    }

    private AdSettingsLauncher() {
    }
}
