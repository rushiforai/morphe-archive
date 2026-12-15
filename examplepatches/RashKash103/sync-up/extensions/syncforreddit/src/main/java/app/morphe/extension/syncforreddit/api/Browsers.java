package app.morphe.extension.syncforreddit.api;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Finds a browser, so an address can be opened in one rather than in whatever app claims it.
 *
 * <p>Android hands a {@code reddit.com} or {@code github.com} address to an app that verified it,
 * Sync included, so asking for a plain {@code ACTION_VIEW} does not reach a browser. A host that
 * can never exist has been verified by no app, so only a browser answers for it.
 */
public final class Browsers {
    private Browsers() {}

    /** @return The package of the reader's browser, or {@code null} where there is none. */
    @Nullable
    public static String find(Context where) {
        try {
            Intent anywhere = new Intent(Intent.ACTION_VIEW, Uri.parse("https://sync-up.invalid/"));
            anywhere.addCategory(Intent.CATEGORY_BROWSABLE);

            PackageManager packages = where.getPackageManager();
            // The system's chooser answers where there are several browsers and no default.
            ResolveInfo preferred = packages.resolveActivity(anywhere, 0);
            if (preferred != null && preferred.activityInfo != null
                    && !"android".equals(preferred.activityInfo.packageName)) {
                return preferred.activityInfo.packageName;
            }

            for (ResolveInfo each : packages.queryIntentActivities(anywhere, 0)) {
                if (each.activityInfo != null
                        && !"android".equals(each.activityInfo.packageName)) {
                    return each.activityInfo.packageName;
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "browsers: could not find one: " + ex);
        }
        return null;
    }
}
