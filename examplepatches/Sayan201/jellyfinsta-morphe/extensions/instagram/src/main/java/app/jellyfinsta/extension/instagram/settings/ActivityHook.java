/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import app.jellyfinsta.extension.instagram.constants.Constants;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

public final class ActivityHook {
    private static final String PROXY_ACTIVITY_CLASS = "com.instagram.modal.ModalActivity";
    private static final String EXTRA_JELLYFINSTA = "jellyfinsta";
    private static final String EXTRA_JELLYFINSTA_LAUNCH_TYPE = "jellyfinsta_launch_type";
    private static final String LAUNCH_TYPE_SETTINGS = "settings";

    private ActivityHook() {}

    public static boolean isJellyfinstaIntent(Intent intent) {
        if (intent == null) return false;
        try {
            if (intent.getBooleanExtra(EXTRA_JELLYFINSTA, false)) return true;
        } catch (Throwable ignored) {}
        try {
            if ("true".equalsIgnoreCase(intent.getStringExtra(EXTRA_JELLYFINSTA))) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean isJellyfinsta(Activity activity) {
        return activity != null && isJellyfinstaIntent(activity.getIntent());
    }

    public static boolean create(Activity activity, Bundle savedInstanceState) {
        Intent intent = activity == null ? null : activity.getIntent();
        if (!isJellyfinstaIntent(intent)) return false;
        SettingsActivity.setupOnActivity(activity, savedInstanceState);
        return true;
    }

    public static boolean onBackPressed(Activity activity) {
        if (!isJellyfinsta(activity)) return false;
        return SettingsActivity.handleBackPressed(activity);
    }

    public static void startSettings() {
        startSettingsScreen(Constants.FRAGMENT_SETTINGS, "jellyfinsta_title_settings");
    }

    public static void startSettingsScreen(String fragmentName, String titleKey) {
        Context context = Utils.getContext();
        if (context == null) return;
        try {
            Intent intent = new Intent();
            intent.setClassName(context.getPackageName(), PROXY_ACTIVITY_CLASS);
            intent.putExtra(EXTRA_JELLYFINSTA, true);
            intent.putExtra(EXTRA_JELLYFINSTA_LAUNCH_TYPE, LAUNCH_TYPE_SETTINGS);
            intent.putExtra("fragment_arguments", new Bundle());
            intent.putExtra(Constants.FRAGMENT_NAME, fragmentName);
            intent.putExtra(Constants.FRAGMENT_TITLE, titleKey);

            Activity currentActivity = Utils.getActivity();
            if (currentActivity != null && !currentActivity.isFinishing() && !currentActivity.isDestroyed()) {
                currentActivity.startActivity(intent);
                return;
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Logger.printException(() -> "startSettingsScreen failure", e);
        }
    }
}
