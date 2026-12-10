/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.shared;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.chat.UrlCleaner;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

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
        url = UrlCleaner.cleanIfEnabled(context, url);
        try {
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                return false;
            }
            Intent view = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE);
            if (!(context instanceof Activity)) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            if (ZaxorPrefs.bool(context, ZaxorPrefs.ASK_LINK_HANDLER, false)
                    && explicitHandler(context, view, caller) != null) {
                try {
                    Intent chooser = createFilteredChooser(context, view, caller);
                    context.startActivity(chooser);
                    return true;
                } catch (RuntimeException error) {
                    ZaxorLog.w(caller, TAG, "ask-chooser failed (" + error.getClass().getSimpleName()
                        + "), falling back to default handler");
                }
            }

            RuntimeException failure;
            try {
                context.startActivity(view);
                return true;
            } catch (RuntimeException error) {
                failure = error;
            }

            ActivityInfo handler = explicitHandler(context, view, caller);
            ZaxorLog.w(caller, TAG, "default handler failed (" + failure.getClass().getSimpleName()
                + "), trying " + (handler == null ? "the chooser" : "explicit " + handler.packageName));
            if (handler != null) {
                try {
                    context.startActivity(new Intent(view).setClassName(handler.packageName, handler.name));
                    return true;
                } catch (RuntimeException error) {
                    ZaxorLog.w(caller, TAG, "explicit " + handler.packageName + " failed ("
                        + error.getClass().getSimpleName() + "), trying the chooser");
                }
            }

            try {
                Intent chooser = createFilteredChooser(context, view, caller);
                context.startActivity(chooser);
                return true;
            } catch (RuntimeException error) {
                ZaxorLog.w(caller, TAG, "chooser failed (" + error.getClass().getSimpleName()
                    + "), copying the link");
            }
        } catch (RuntimeException error) {
            ZaxorLog.w(caller, TAG, "opening link failed (" + error.getClass().getSimpleName()
                + "), copying the link");
        }
        copyAndToast(context, url, caller);
        return false;
    }

    private static Intent createFilteredChooser(Context context, Intent view, Patch caller) {
        Intent chooser = Intent.createChooser(view,
            ZaloEnv.isVietnamese(caller, context) ? "Mở liên kết bằng" : "Open link with");
        chooser.putExtra("android.intent.extra.AUTO_LAUNCH_SINGLE_CHOICE", false);
        if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            PackageManager packages = context.getPackageManager();
            String self = context.getPackageName();
            List<ResolveInfo> handlers = query(packages, view, PackageManager.MATCH_ALL);
            List<ComponentName> excluded = new ArrayList<>();
            for (ResolveInfo info : handlers) {
                if (info.activityInfo != null && self.equals(info.activityInfo.packageName)
                        && info.activityInfo.name != null) {
                    excluded.add(new ComponentName(info.activityInfo.packageName, info.activityInfo.name));
                }
            }
            if (!excluded.isEmpty()) {
                chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS,
                    excluded.toArray(new ComponentName[0]));
            }
        } catch (RuntimeException ignored) { }
        return chooser;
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
            ZaxorLog.swallowedOnce(caller, TAG, "link handler lookup failed", failure);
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
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("URL", url);
                if (Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                clipboard.setPrimaryClip(clip);
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(caller, TAG, "copying the link failed", failure);
        }
        try {
            Toast.makeText(context, vietnamese ? "Không mở được liên kết — đã sao chép"
                : "Couldn't open link — copied to clipboard", Toast.LENGTH_LONG).show();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(caller, TAG, "toast failed", failure);
        }
    }
}
