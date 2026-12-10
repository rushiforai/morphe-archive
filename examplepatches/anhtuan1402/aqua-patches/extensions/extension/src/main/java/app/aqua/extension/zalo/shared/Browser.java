package app.aqua.extension.zalo.shared;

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
import android.util.Log;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;

/**
 * Opens a web page outside Zalo, with fallbacks for link handlers that a plain ACTION_VIEW
 * cannot reach. Call on the main thread; never throws.
 */
public final class Browser {
    private static final String TAG = "AquaBrowser";

    private Browser() { }

    public static boolean open(Context context, String url) {
        if (context == null || url == null) return false;
        try {
            Uri uri = Uri.parse(url);
            Intent view = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE);
            if (!(context instanceof Activity)) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            try {
                context.startActivity(view);
                return true;
            } catch (RuntimeException ignored) {
                // Fall through to explicit handler.
            }

            ActivityInfo handler = explicitHandler(context, view);
            if (handler != null) {
                try {
                    context.startActivity(new Intent(view).setClassName(handler.packageName, handler.name));
                    return true;
                } catch (RuntimeException ignored) {
                    // Fall through to system chooser.
                }
            }

            try {
                Intent chooser = Intent.createChooser(
                    view,
                    ZaloEnv.isVietnamese(context) ? "Mở liên kết bằng" : "Open link with"
                );
                if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(chooser);
                return true;
            } catch (RuntimeException ignored) {
                // Fall through to clipboard copy.
            }
        } catch (RuntimeException failure) {
            Log.w(TAG, "Opening link failed", failure);
        }
        copyAndToast(context, url);
        return false;
    }

    @SuppressWarnings("deprecation")
    private static ActivityInfo explicitHandler(Context context, Intent view) {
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
            Log.w(TAG, "Link handler lookup failed", failure);
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static List<ResolveInfo> query(PackageManager packages, Intent view, int flags) {
        List<ResolveInfo> handlers = Build.VERSION.SDK_INT >= 33
            ? packages.queryIntentActivities(view, PackageManager.ResolveInfoFlags.of(flags))
            : packages.queryIntentActivities(view, flags);
        return handlers == null ? Collections.emptyList() : handlers;
    }

    private static void copyAndToast(Context context, String url) {
        boolean vietnamese = false;
        try {
            vietnamese = ZaloEnv.isVietnamese(context);
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("URL", url));
        } catch (RuntimeException ignored) {
            // Best effort copy.
        }
        try {
            Toast.makeText(
                context,
                vietnamese ? "Không mở được liên kết — đã sao chép" : "Couldn't open link — copied to clipboard",
                Toast.LENGTH_LONG
            ).show();
        } catch (RuntimeException ignored) {
            // Best effort toast.
        }
    }
}
