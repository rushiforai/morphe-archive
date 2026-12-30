package app.morphe.extension.syncforreddit.settings;

import android.content.Intent;
import android.net.Uri;

import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.BuildConfig;

/**
 * Who wrote the patches, where they live, and which version of them the app was patched with,
 * beside the people Sync credits on the Everything else screen. Each opens its page when tapped:
 * the version opens the notes for that release.
 *
 * <p>Sync's settings screens are its own fragments, so this is done as a screen finishes loading
 * its rows; a screen without these rows is left alone.
 *
 * @noinspection unused
 */
public final class Credits {
    private static final String AUTHOR = "https://github.com/RashKash103";
    private static final String REPOSITORY = "https://github.com/RashKash103/sync-up";
    /** The documentation site, published from this repository's docs. */
    public static final String DOCUMENTATION = "https://rashkash103.github.io/sync-up/";

    private Credits() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    public static void settle(pa.d screen) {
        if (screen == null || !isPatchIncluded()) {
            return;
        }
        try {
            // The Sync Up screen's own row, which holds none of the credits.
            opens(screen, "sync_up_documentation_page", DOCUMENTATION);
            if (screen.y("sync_up_version") == null) {
                return;
            }
            opens(screen, "sync_up_credit", AUTHOR);
            opens(screen, "sync_up_repository", REPOSITORY);
            opens(screen, "sync_up_documentation", DOCUMENTATION);
            opens(screen, "sync_up_version",
                    REPOSITORY + "/releases/tag/v" + BuildConfig.BUNDLE_VERSION);
        } catch (Exception ex) {
            Logger.printInfo(() -> "credits: could not settle the rows: " + ex);
        }
    }

    /** Makes a row open an address when it is tapped. */
    private static void opens(pa.d screen, String key, String address) {
        Preference row = screen.y(key);
        if (row == null) {
            return;
        }
        row.A0(tapped -> {
            try {
                Intent going = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
                going.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                tapped.k().startActivity(going);
            } catch (Exception ex) {
                Logger.printInfo(() -> "credits: could not open " + address + ": " + ex);
            }
            return true;
        });
    }
}
