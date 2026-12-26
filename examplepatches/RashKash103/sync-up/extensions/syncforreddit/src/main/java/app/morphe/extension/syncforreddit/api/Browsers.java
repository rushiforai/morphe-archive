package app.morphe.extension.syncforreddit.api;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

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

    /**
     * @return The package of the reader's default browser, or of their only one, or
     *         {@code null} where there are several and none is the default, or none at all.
     */
    @Nullable
    public static String preferred(Context where) {
        try {
            ResolveInfo preferred = where.getPackageManager().resolveActivity(anywhere(), 0);
            // The system's chooser answers where there are several browsers and no default.
            if (preferred != null && preferred.activityInfo != null
                    && !"android".equals(preferred.activityInfo.packageName)) {
                return preferred.activityInfo.packageName;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "browsers: could not ask for the default: " + ex);
        }
        return null;
    }

    /** @return The package of the reader's browser, or {@code null} where there is none. */
    @Nullable
    public static String find(Context where) {
        String preferred = preferred(where);
        if (preferred != null) return preferred;
        try {
            Intent anywhere = anywhere();
            PackageManager packages = where.getPackageManager();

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

    /** @return The package of every browser on the device, the reader's default first. */
    public static List<String> all(Context where) {
        List<String> all = new ArrayList<>();
        try {
            String preferred = preferred(where);
            if (preferred != null) all.add(preferred);
            for (ResolveInfo each : where.getPackageManager().queryIntentActivities(anywhere(), 0)) {
                if (each.activityInfo == null) continue;
                String name = each.activityInfo.packageName;
                if (!"android".equals(name) && !all.contains(name)) all.add(name);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "browsers: could not list them: " + ex);
        }
        return all;
    }

    /** An address on a host that can never exist, which only a browser answers for. */
    private static Intent anywhere() {
        return new Intent(Intent.ACTION_VIEW, Uri.parse("https://sync-up.invalid/"))
                .addCategory(Intent.CATEGORY_BROWSABLE);
    }
}
