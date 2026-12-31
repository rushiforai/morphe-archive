package io.github.michalzembron.extension.googlenews;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.util.Log;

import java.util.List;

/**
 * Picks the browser Google News opens articles with, replacing the app's server-controlled
 * allowlist. Like androidx CustomTabsClient.getPackageName(context, null, false), it returns
 * the user's default browser when it offers a Custom Tabs service, otherwise the first
 * browser that does. Returning null keeps the app's own in-app WebView fallback.
 * From sabopura/sabopura-morphe-patches v1.20.0 (GPLv3).
 */
public final class CustomTabsBrowser {
    private static final String TAG = "MorpheGoogleNews";
    private static final String ACTION_CUSTOM_TABS_CONNECTION =
            "android.support.customtabs.action.CustomTabsService";

    // An https URI without a host, which only browsers match. With any host, an app whose link filter
    // accepts every host ("*") matches too, so the system resolves to its app chooser instead of the
    // default browser. Google News declares BROWSABLE https links in its manifest <queries>, so
    // browsers are visible to it on Android 11+.
    private static final Uri PROBE_URI = Uri.fromParts("https", "", null);

    private CustomTabsBrowser() {
    }

    public static String getPackageName(Context context) {
        if (context == null) return null;
        try {
            PackageManager packageManager = context.getPackageManager();
            String ownPackage = context.getPackageName();
            Intent view = new Intent(Intent.ACTION_VIEW, PROBE_URI)
                    .addCategory(Intent.CATEGORY_BROWSABLE);

            String defaultBrowser = packageOf(packageManager.resolveActivity(view, 0));
            if (isCustomTabsBrowser(packageManager, defaultBrowser, ownPackage)) {
                return defaultBrowser;
            }

            List<ResolveInfo> browsers =
                    packageManager.queryIntentActivities(view, PackageManager.MATCH_ALL);
            for (ResolveInfo browser : browsers) {
                String candidate = packageOf(browser);
                if (isCustomTabsBrowser(packageManager, candidate, ownPackage)) {
                    return candidate;
                }
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Custom Tabs browser lookup failed", e);
        }
        return null;
    }

    private static String packageOf(ResolveInfo info) {
        if (info == null) return null;
        ActivityInfo activity = info.activityInfo;
        return activity == null ? null : activity.packageName;
    }

    private static boolean isCustomTabsBrowser(
            PackageManager packageManager, String candidate, String ownPackage) {
        // The disambiguation dialog resolves to the "android" package when no default is set.
        if (candidate == null || candidate.equals("android") || candidate.equals(ownPackage)) {
            return false;
        }
        Intent service = new Intent(ACTION_CUSTOM_TABS_CONNECTION).setPackage(candidate);
        return packageManager.resolveService(service, 0) != null;
    }
}
