package app.template.extension.zalo.shared;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;
import java.util.Collections;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Opens a web page outside Zalo, with fallbacks for link handlers that a plain ACTION_VIEW
 * cannot reach: the default handler, then an explicit browser/handler, then the system chooser,
 * and finally a toast with the URL copied to the clipboard. Call on the main thread; never throws.
 * The manifest {@code <queries>} for http(s) come from the patches' browserQueriesPatch.
 */
public final class Browser {
    private static final String TAG = "Browser";

    private Browser() { }

    /**
     * Opens {@code url}; {@code caller} is the patch the bug-log lines are attributed to.
     * Returns true when an app was started, false when the user only got the copied-link toast.
     */
    public static boolean open(Context context, String url, Patch caller) {
        if (context == null || url == null) return false;
        String host = "?";
        try {
            Uri uri = Uri.parse(url);
            if (uri.getHost() != null) host = uri.getHost();
            Intent view = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE);
            if (!(context instanceof Activity)) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            RuntimeException failure;
            try {
                context.startActivity(view);
                return true;
            } catch (RuntimeException error) {
                failure = error;
            }

            ActivityInfo handler = explicitHandler(context, view, caller);
            NezumiLog.w(caller, TAG, "default handler failed for " + host + " (" + failure.getClass().getSimpleName()
                + "), trying " + (handler == null ? "the chooser" : "explicit " + handler.packageName));
            if (handler != null) {
                try {
                    context.startActivity(new Intent(view).setClassName(handler.packageName, handler.name));
                    return true;
                } catch (RuntimeException error) {
                    NezumiLog.w(caller, TAG, "explicit " + handler.packageName + " failed for " + host + " ("
                        + error.getClass().getSimpleName() + "), trying the chooser");
                }
            }

            try {
                Intent chooser = Intent.createChooser(view,
                    ZaloEnv.isVietnamese(caller, context) ? "Mở liên kết bằng" : "Open link with");
                if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(chooser);
                return true;
            } catch (RuntimeException error) {
                NezumiLog.w(caller, TAG, "chooser failed for " + host + " (" + error.getClass().getSimpleName()
                    + "), copying the link");
            }
        } catch (RuntimeException error) {
            NezumiLog.w(caller, TAG, "opening " + host + " failed (" + error.getClass().getSimpleName()
                + "), copying the link");
        }
        copyAndToast(context, url, caller);
        return false;
    }

    /**
     * The app to target explicitly: the system's resolved default when it is a real handler, else the
     * first handler found. Never Zalo itself (or its clone) and never the "android" resolver.
     */
    private static ActivityInfo explicitHandler(Context context, Intent view, Patch caller) {
        try {
            PackageManager packages = context.getPackageManager();
            List<ResolveInfo> handlers = query(packages, view, PackageManager.MATCH_DEFAULT_ONLY);
            if (handlers.isEmpty()) handlers = query(packages, view, PackageManager.MATCH_ALL);
            String self = context.getPackageName();
            ResolveInfo preferred = Build.VERSION.SDK_INT >= 33
                ? packages.resolveActivity(view, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY))
                : packages.resolveActivity(view, PackageManager.MATCH_DEFAULT_ONLY);
            String preferredPackage = preferred == null || preferred.activityInfo == null
                ? null : preferred.activityInfo.packageName;
            ActivityInfo first = null;
            for (ResolveInfo handler : handlers) {
                ActivityInfo activity = handler.activityInfo;
                if (activity == null || activity.packageName == null || activity.name == null
                    || activity.packageName.equals(self) || "android".equals(activity.packageName)) continue;
                if (activity.packageName.equals(preferredPackage)) return activity;
                if (first == null) first = activity;
            }
            return first;
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(caller, TAG, "link handler lookup failed", failure);
            return null;
        }
    }

    private static List<ResolveInfo> query(PackageManager packages, Intent view, int flags) {
        List<ResolveInfo> handlers = Build.VERSION.SDK_INT >= 33
            ? packages.queryIntentActivities(view, PackageManager.ResolveInfoFlags.of(flags))
            : packages.queryIntentActivities(view, flags);
        return handlers == null ? Collections.<ResolveInfo>emptyList() : handlers;
    }

    private static void copyAndToast(Context context, String url, Patch caller) {
        boolean vietnamese = false;
        try {
            vietnamese = ZaloEnv.isVietnamese(caller, context);
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("URL", url));
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(caller, TAG, "copying the link failed", failure);
        }
        try {
            Toast.makeText(context, vietnamese ? "Không mở được liên kết — đã sao chép"
                : "Couldn't open link — copied to clipboard", Toast.LENGTH_LONG).show();
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(caller, TAG, "toast failed", failure);
        }
    }
}
