/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.privacy;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.pinterest.settings.SettingsStatus;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Hide recent apps preview: Android's recent apps screen keeps a picture of the last thing an app
 * showed, boards and searches included. With the switch on, each of Pinterest's screens asks Android
 * to leave its picture out, through the call Android 13 added. That isn't FLAG_SECURE, so screenshots
 * keep working. Pinterest never makes the call itself, so nothing of its own undoes it.
 *
 * Each screen is asked again as it resumes and as it pauses, the moment before Android takes the
 * picture, so a switch turned off, or HushPinterest paused, puts the picture back from then on.
 */
public final class RecentsPreview {
    private static boolean watching;

    private RecentsPreview() {
    }

    /** Whether this Android has the call: 13 and newer. Older Android isn't offered the switch. */
    public static boolean supported() {
        return Build.VERSION.SDK_INT >= 33;
    }

    /**
     * Called once as Pinterest starts, from the settings patch's application hook, so every screen
     * Pinterest opens from then on is watched. Only a build with this patch watches them.
     */
    public static void install(Context context) {
        try {
            if (watching || !supported() || !(context instanceof Application) || !SettingsStatus.hideRecentsPreview()) return;
            ((Application) context).registerActivityLifecycleCallbacks(new Watcher());
            watching = true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_RECENTS_PREVIEW, "screen watch", failure);
        }
    }

    /** Whether recent apps should get no picture of Pinterest now: the switch, unless paused. */
    public static boolean hidden() {
        try {
            return Utils.settingsReady() && PatchFamily.HIDE_RECENTS_PREVIEW.inBuild()
                    && Settings.HIDE_RECENTS_PREVIEW.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_RECENTS_PREVIEW, "switch read", failure);
            return false;
        }
    }

    /** Tells Android whether [activity] may be pictured in recent apps, on Android 13 and newer. */
    static void apply(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        HookStatus.invoked(FamilyNames.HIDE_RECENTS_PREVIEW);
        try {
            boolean hide = hidden();
            activity.setRecentsScreenshotEnabled(!hide);
            if (hide) HookStatus.counted(FamilyNames.HIDE_RECENTS_PREVIEW, "recent apps picture left out");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_RECENTS_PREVIEW, "recent apps picture", failure);
        }
    }

    /** Hands each of Pinterest's screens to [apply] as it resumes and as it pauses. */
    static final class Watcher implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity activity) { apply(activity); }
        @Override public void onActivityPaused(Activity activity) { apply(activity); }
        @Override public void onActivityCreated(Activity activity, Bundle saved) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }
}
