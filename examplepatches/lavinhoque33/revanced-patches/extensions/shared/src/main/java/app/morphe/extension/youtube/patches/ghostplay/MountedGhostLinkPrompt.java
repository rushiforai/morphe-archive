/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.ghostplay;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** Puts the normal Ghost sheet on the stock launcher activity when the patched manifest is not installed. */
final class MountedGhostLinkPrompt implements Application.ActivityLifecycleCallbacks {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long START_TIMEOUT_MS = 10_000;
    // Only the URL hook can create this in-process handoff. The launcher intent carries no special data or extras.
    private static MountedGhostLinkPrompt current;

    private final Application application;
    private final String launcherClass;
    private final GhostExternalLinks.Link link;
    private final Runnable timeout = this::showFailure;
    private Activity owner;
    private SheetBottomDialog.SlideDialog sheet;

    private MountedGhostLinkPrompt(Application application, String launcherClass, GhostExternalLinks.Link link) {
        this.application = application;
        this.launcherClass = launcherClass;
        this.link = link;
    }

    static boolean start(Activity from, GhostExternalLinks.Link link) {
        if (current != null) {
            if (current.link.url.equals(link.url)) return true;
            current.close();
        }

        PackageManager pm = from.getPackageManager();
        Intent launcher = pm.getLaunchIntentForPackage(from.getPackageName());
        if (launcher == null || launcher.getComponent() == null) return false;

        try {
            ActivityInfo info = pm.getActivityInfo(launcher.getComponent(), 0);
            Application application = from.getApplication();
            var prompt = new MountedGhostLinkPrompt(application,
                    info.targetActivity == null ? info.name : info.targetActivity, link);
            current = prompt;
            application.registerActivityLifecycleCallbacks(prompt);
            MAIN.postDelayed(prompt.timeout, START_TIMEOUT_MS);
            from.startActivity(launcher);
            return true;
        } catch (PackageManager.NameNotFoundException | RuntimeException unavailable) {
            if (current != null) current.close();
            Logger.printException(() -> "Could not bring YouTube forward for the Ghost prompt", unavailable);
            return false;
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (owner != null || current != this || !activity.getClass().getName().equals(launcherClass)) return;
        owner = activity;
        // Show after the stock activity's resume callback and initial window setup finish.
        MAIN.post(() -> {
            if (current != this || activity.isFinishing() || activity.isDestroyed()) return;
            MAIN.removeCallbacks(timeout);
            if (!GhostPlayPatch.isEnabled()) {
                close();
                return;
            }
            try {
                sheet = GhostLinkActivity.showSheet(activity, link, opened -> {
                    if (current != this) return;
                    close();
                    if (!opened && !activity.isFinishing()) activity.moveTaskToBack(true);
                });
            } catch (RuntimeException unavailable) {
                Logger.printException(() -> "Could not show the Ghost prompt", unavailable);
                showFailure();
            }
        });
    }

    private void showFailure() {
        close();
        Utils.showToastShort(str("morphe_ghost_play_external_links_unavailable"));
    }

    private void close() {
        if (current != this) return;
        current = null;
        MAIN.removeCallbacks(timeout);
        application.unregisterActivityLifecycleCallbacks(this);
        if (sheet != null) {
            sheet.setOnDismissListener(null);
            sheet.dismissWithoutAnimation();
            sheet = null;
        }
        owner = null;
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (owner == activity) close();
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (owner == activity) close();
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
