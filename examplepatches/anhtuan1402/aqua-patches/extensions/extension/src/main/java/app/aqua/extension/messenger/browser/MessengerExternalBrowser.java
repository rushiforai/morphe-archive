package app.aqua.extension.messenger.browser;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/**
 * Unwraps Meta link-shim redirects (l.facebook.com / lm.facebook.com / l.messenger.com), strips
 * tracking query parameters (fbclid, utm_*, mibextid, __cft__, __tn__), and optionally opens
 * http/https links directly in the user's external browser instead of Messenger's in-app browser.
 */
@SuppressWarnings("unused")
public final class MessengerExternalBrowser {
    private static final String TAG = "AquaMsgBrowser";

    private static final Set<String> SHIM_HOSTS = new HashSet<>(Arrays.asList(
        "l.facebook.com",
        "lm.facebook.com",
        "l.messenger.com",
        "m.facebook.com"
    ));

    private static final Set<String> EXACT_TRACKING_PARAMS = new HashSet<>(Arrays.asList(
        "fbclid",
        "mibextid",
        "__tn__",
        "gclid",
        "dclid",
        "igsh",
        "igshid",
        "si",
        "sfnsn",
        "rdid",
        "share_url"
    ));

    private MessengerExternalBrowser() { }

    public static boolean cleanLinksEnabled(Context context) {
        return MessengerPrefs.bool(
            context,
            MessengerPrefs.CLEAN_TRACKING_LINKS,
            MessengerPrefs.DEFAULT_CLEAN_TRACKING_LINKS
        );
    }

    public static boolean openExternalEnabled(Context context) {
        return MessengerPrefs.bool(
            context,
            MessengerPrefs.OPEN_LINKS_EXTERNAL,
            MessengerPrefs.DEFAULT_OPEN_LINKS_EXTERNAL
        );
    }

    /** Unwraps link shim and strips tracking query parameters if enabled. */
    public static Uri cleanUri(Uri uri) {
        if (uri == null) return null;
        if (!cleanLinksEnabled(null)) return uri;
        try {
            String scheme = uri.getScheme();
            if (scheme == null) return uri;
            String lowerScheme = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(lowerScheme) && !"https".equals(lowerScheme)) {
                return uri;
            }

            Uri current = unwrapLinkShim(uri);
            return stripTrackingParams(current);
        } catch (Throwable ignored) {
            return uri;
        }
    }

    /**
     * Opens an http/https URI in the system's external browser when enabled.
     *
     * @return true if handled externally (caller should skip Messenger's in-app browser).
     */
    public static boolean tryOpenExternal(Context context, Uri uri) {
        if (context == null || uri == null) return false;
        if (!openExternalEnabled(context)) return false;

        try {
            String scheme = uri.getScheme();
            if (scheme == null) return false;
            String lowerScheme = scheme.toLowerCase(Locale.ROOT);
            if (!"http".equals(lowerScheme) && !"https".equals(lowerScheme)) {
                return false;
            }

            Uri targetUri = cleanUri(uri);
            Intent intent = new Intent(Intent.ACTION_VIEW, targetUri);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Exclude Messenger itself so Android never loops back to com.facebook.orca.
            String myPkg = context.getPackageName();
            PackageManager pm = context.getPackageManager();
            ResolveInfo defaultHandler = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (defaultHandler != null
                && defaultHandler.activityInfo != null
                && !myPkg.equals(defaultHandler.activityInfo.packageName)
                && !"android".equals(defaultHandler.activityInfo.packageName)) {
                intent.setPackage(defaultHandler.activityInfo.packageName);
                context.startActivity(intent);
                return true;
            }

            // Otherwise pick the first external browser that supports https://example.com.
            Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"));
            probe.addCategory(Intent.CATEGORY_BROWSABLE);
            List<ResolveInfo> browsers = pm.queryIntentActivities(probe, PackageManager.MATCH_ALL);
            if (browsers != null) {
                for (ResolveInfo info : browsers) {
                    if (info.activityInfo == null) continue;
                    String pkg = info.activityInfo.packageName;
                    if (pkg != null && !pkg.equals(myPkg) && !"android".equals(pkg)) {
                        intent.setPackage(pkg);
                        context.startActivity(intent);
                        return true;
                    }
                }
            }

            context.startActivity(intent);
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "External browser launch failed, falling back to in-app browser", failure);
            return false;
        }
    }

    private static Uri unwrapLinkShim(Uri uri) {
        String host = uri.getHost();
        if (host == null) return uri;
        String lowerHost = host.toLowerCase(Locale.ROOT);
        String path = uri.getPath();
        if (SHIM_HOSTS.contains(lowerHost) && path != null && path.startsWith("/l.php")) {
            String target = uri.getQueryParameter("u");
            if (target != null && (target.startsWith("http://") || target.startsWith("https://"))) {
                Uri parsed = Uri.parse(target);
                if (parsed.getHost() != null) {
                    return parsed;
                }
            }
        }
        return uri;
    }

    private static Uri stripTrackingParams(Uri uri) {
        if (!uri.isHierarchical()) return uri;
        Set<String> names = uri.getQueryParameterNames();
        if (names == null || names.isEmpty()) return uri;

        boolean changed = false;
        for (String name : names) {
            if (isTrackingParam(name)) {
                changed = true;
                break;
            }
        }
        if (!changed) return uri;

        Uri.Builder builder = uri.buildUpon().clearQuery();
        for (String name : names) {
            if (isTrackingParam(name)) continue;
            for (String value : uri.getQueryParameters(name)) {
                builder.appendQueryParameter(name, value);
            }
        }
        return builder.build();
    }

    private static boolean isTrackingParam(String rawName) {
        if (rawName == null) return false;
        String name = rawName.toLowerCase(Locale.ROOT);
        return EXACT_TRACKING_PARAMS.contains(name)
            || name.startsWith("utm_")
            || name.startsWith("__cft__");
    }
}
