/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.social;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.List;

/** Redirects only the user-initiated Photos picker action; never handles or grants returned URIs. */
public final class PhotosPickerRedirect {
    private static final String STOCK = "com.google.android.apps.photos";

    private PhotosPickerRedirect() { }

    public static String configuredPackage() { return ""; }

    public static String menuPackage(PackageManager manager, String original) {
        if (!STOCK.equals(original)) return original;
        String target = configuredPackage();
        try {
            return matchingActivity(manager, target) != null ? target : original;
        } catch (RuntimeException | LinkageError unavailable) {
            return original;
        }
    }

    public static boolean tryOpen(Activity activity, int requestCode) {
        return tryOpen(activity, requestCode, configuredPackage());
    }

    static boolean tryOpen(Activity activity, int requestCode, String target) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        try {
            ActivityInfo info = matchingActivity(activity.getPackageManager(), target);
            if (info == null || activity.getPackageName().equals(info.packageName)) return false;
            Intent intent = request(target).setClassName(info.packageName, info.name);
            activity.startActivityForResult(intent, requestCode);
            return true;
        } catch (RuntimeException | LinkageError unavailable) {
            return false; // Continue into the untouched stock implementation.
        }
    }

    private static Intent request(String target) {
        return new Intent(Intent.ACTION_GET_CONTENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)
            .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true).setPackage(target);
    }

    private static ActivityInfo matchingActivity(PackageManager manager, String target) {
        if (manager == null || target == null || target.isEmpty() || STOCK.equals(target)) return null;
        return uniqueActivity(manager.queryIntentActivities(request(target), PackageManager.MATCH_DEFAULT_ONLY), target);
    }

    static ActivityInfo uniqueActivity(List<ResolveInfo> activities, String target) {
        if (activities == null) return null;
        ActivityInfo chosen = null;
        for (ResolveInfo info : activities) {
            ActivityInfo item = info == null ? null : info.activityInfo;
            if (item == null || !target.equals(item.packageName) || !item.exported || !item.enabled
                    || item.applicationInfo == null || !item.applicationInfo.enabled
                    || item.name == null || item.name.isEmpty()
                    || (item.permission != null && !item.permission.isEmpty())) continue;
            if (chosen != null && !chosen.name.equals(item.name)) return null;
            chosen = item;
        }
        return chosen;
    }
}
