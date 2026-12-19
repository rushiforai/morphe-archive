/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4178
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-12
 */

package app.morphe.extension.shared.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** Morphe's startup notice adapted to this fork's public patches feeds, never APK distribution. */
@SuppressWarnings("unused")
public final class PatchesUpdateNoticePatch {
    private static final String FEED_ROOT =
            "https://raw.githubusercontent.com/lavinhoque33/revanced-patches/";
    private static final String RELEASE_ROOT = "https://github.com/lavinhoque33/revanced-patches/releases/tag/v";
    // Release and debug application IDs from Morphe Manager's app/build.gradle.kts.
    private static final String[] MANAGER_PACKAGES = {"app.morphe.manager", "app.morphe.manager.debug"};
    private static final int MAX_FEED_BYTES = 256 * 1024;

    // Owned by the main thread. A fetched update can outlive a paused or recreated activity.
    private static boolean installed;
    private static boolean checking;
    private static Activity resumedActivity;
    private static Update pendingUpdate;

    private record Update(String channel, String installedVersion, String latestVersion, String notes) {}

    private PatchesUpdateNoticePatch() {
    }

    /** Main activity onCreate injection point. Settings and UI are accessed only after resume. */
    public static void installStartupCheck(Activity activity) {
        if (installed) return;

        activity.getApplication().registerActivityLifecycleCallbacks(new MainActivityLifecycle(activity.getClass()));
        installed = true;
    }

    private static final class MainActivityLifecycle implements Application.ActivityLifecycleCallbacks {
        private final Class<? extends Activity> mainActivityClass;

        private MainActivityLifecycle(Class<? extends Activity> mainActivityClass) {
            this.mainActivityClass = mainActivityClass;
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (!mainActivityClass.isInstance(activity)) return;

            resumedActivity = activity;
            Utils.runOnMainThread(() -> {
                if (resumedActivity == activity) checkAutomatically();
            });
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (resumedActivity == activity) resumedActivity = null;
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) { onActivityPaused(activity); }
    }

    public static void checkNow(Activity activity) {
        if (checking) {
            Utils.showToastShort(str("revanced_patches_update_checking"));
            return;
        }

        String channel = SharedYouTubeSettings.PATCHES_UPDATE_NOTICE.get();
        if ("OFF".equals(channel)) {
            channel = PatchesUpdateData.defaultChannel(PatchStatus.PatchVersion());
        }
        startCheck(channel, new WeakReference<>(activity));
    }

    private static void checkAutomatically() {
        String channel = SharedYouTubeSettings.PATCHES_UPDATE_NOTICE.get();
        if (pendingUpdate != null && !channel.equals(pendingUpdate.channel)) {
            pendingUpdate = null;
        }
        if (pendingUpdate != null) {
            showPendingUpdate();
        } else if (!checking && PatchesUpdateData.shouldCheckAutomatically(channel,
                SharedYouTubeSettings.PATCHES_UPDATE_LAST_AUTOMATIC_CHECK.get(), System.currentTimeMillis())) {
            startCheck(channel, null);
        }
    }

    private static void startCheck(String channel, WeakReference<Activity> manualOwner) {
        checking = true;
        try {
            Utils.runOnBackgroundThread(() -> fetchUpdate(channel, manualOwner));
        } catch (Exception exception) {
            finishFailedCheck(manualOwner != null, exception);
        }
    }

    private static void fetchUpdate(String channel, WeakReference<Activity> manualOwner) {
        try {
            String installedVersion = PatchStatus.PatchVersion();
            if (PatchesUpdateData.compareVersions(installedVersion, installedVersion) == null) {
                throw new IOException("Unknown installed patches version");
            }

            JSONObject stable = fetchFeed("rvx-latest");
            JSONObject development = "DEV".equals(channel) ? fetchFeed("rvx-dev") : null;
            String stableVersion = stable.optString("version", "");
            String developmentVersion = development == null ? "" : development.optString("version", "");
            String latestVersion = PatchesUpdateData.selectVersion(
                    installedVersion, channel, stableVersion, developmentVersion);
            Update update = null;
            if (latestVersion != null) {
                JSONObject selected = latestVersion.equals(stableVersion) ? stable : development;
                String notes = PatchesUpdateData.releaseNotes(selected.optString("description", ""));
                update = new Update(channel, installedVersion, latestVersion, notes);
            }

            Update result = update;
            Utils.runOnMainThread(() -> finishCheck(channel, manualOwner, result));
        } catch (Exception exception) {
            Utils.runOnMainThread(() -> finishFailedCheck(manualOwner != null, exception));
        }
    }

    private static void finishCheck(String channel, WeakReference<Activity> manualOwner, Update update) {
        checking = false;

        if (manualOwner != null) {
            if (update == null) {
                Utils.showToastShort(str("revanced_patches_update_current"));
            } else {
                Activity activity = manualOwner.get();
                if (canShowDialog(activity)) showUpdate(activity, update, true);
            }
            return;
        }

        if (!channel.equals(SharedYouTubeSettings.PATCHES_UPDATE_NOTICE.get())) {
            if (resumedActivity != null) checkAutomatically();
            return;
        }

        if (update == null || isSkipped(update.latestVersion)) {
            recordAutomaticCheck(channel);
        } else {
            pendingUpdate = update;
            showPendingUpdate();
        }
    }

    private static void finishFailedCheck(boolean manual, Exception exception) {
        checking = false;
        reportFailure(manual, exception);
    }

    private static boolean canShowDialog(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static void showPendingUpdate() {
        Activity activity = resumedActivity;
        if (!canShowDialog(activity)) return;

        Update update = pendingUpdate;
        if (isSkipped(update.latestVersion) || showUpdate(activity, update, false)) {
            pendingUpdate = null;
            recordAutomaticCheck(update.channel);
        }
    }

    private static boolean showUpdate(Activity activity, Update update, boolean manual) {
        try {
            showDialog(activity, update.installedVersion, update.latestVersion, update.notes);
            return true;
        } catch (Exception exception) {
            reportFailure(manual, exception);
            return false;
        }
    }

    private static void recordAutomaticCheck(String channel) {
        SharedYouTubeSettings.PATCHES_UPDATE_LAST_AUTOMATIC_CHECK.save(
                PatchesUpdateData.completedAutomaticCheck(channel, System.currentTimeMillis()));
    }

    private static JSONObject fetchFeed(String branch) throws Exception {
        URL url = new URL(FEED_ROOT + branch + "/patches-bundle.json");
        HttpURLConnection connection = Requester.openDirectConnection(url);
        try {
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            connection.setUseCaches(false);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Patches feed HTTP " + connection.getResponseCode());
            }

            try (InputStream input = connection.getInputStream();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (output.size() + count > MAX_FEED_BYTES) throw new IOException("Patches feed too large");
                    output.write(buffer, 0, count);
                }
                JSONObject feed = new JSONObject(output.toString(StandardCharsets.UTF_8.name()));
                String version = feed.optString("version", "");
                if (PatchesUpdateData.compareVersions(version, version) == null) {
                    throw new IOException("Invalid patches feed version");
                }
                return feed;
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void reportFailure(boolean manual, Exception exception) {
        Logger.printDebug(() -> "Patches update check failed: " + exception);
        if (manual) Utils.showToastShort(str("revanced_patches_update_error"));
    }

    private static boolean isSkipped(String version) {
        return SharedYouTubeSettings.PATCHES_UPDATE_SKIPPED_VERSIONS.get().contains("\n" + version + "\n");
    }

    private static void skipVersion(String version) {
        if (!isSkipped(version)) {
            SharedYouTubeSettings.PATCHES_UPDATE_SKIPPED_VERSIONS.save(
                    SharedYouTubeSettings.PATCHES_UPDATE_SKIPPED_VERSIONS.get() + "\n" + version + "\n");
        }
    }

    private static void showDialog(Activity activity, String installed, String latest, String notes) {
        String message = str("revanced_patches_update_message", installed, latest);
        if (!notes.isEmpty()) message += "\n\n" + notes;

        var pair = CustomDialog.create(activity, str("revanced_patches_update_title"), message,
                null, null, null, null, null, null, true);
        Dialog dialog = pair.first;
        LinearLayout layout = pair.second;
        LinearLayout buttons = (LinearLayout) layout.getChildAt(layout.getChildCount() - 1);
        buttons.setOrientation(LinearLayout.VERTICAL);
        buttons.setGravity(Gravity.END);
        addButton(buttons, dialog, str("revanced_patches_update_manager"),
                () -> openManager(activity, latest), true);
        addButton(buttons, dialog, str("revanced_patches_update_later"), null, false);
        addButton(buttons, dialog, str("revanced_patches_update_skip"), () -> skipVersion(latest), false);
        dialog.show();
    }

    private static void addButton(LinearLayout buttons, Dialog dialog, String label, Runnable action,
                                  boolean primary) {
        var button = CustomDialog.createButton(buttons.getContext(), dialog, label, action, primary, true);
        var parameters = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, Utils.dipToPixels(36));
        parameters.topMargin = Utils.dipToPixels(8);
        buttons.addView(button, parameters);
    }

    static void openManager(Activity activity, String version) {
        for (String managerPackage : MANAGER_PACKAGES) {
            try {
                Intent intent = activity.getPackageManager().getLaunchIntentForPackage(managerPackage);
                if (intent == null && RuntimeClient.isMounted(activity)) {
                    // Android can launch a package-scoped activity even when the stock manifest cannot query it.
                    intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                            .setPackage(managerPackage).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                if (intent != null) {
                    activity.startActivity(intent);
                    return;
                }
            } catch (Exception exception) {
                Logger.printDebug(() -> "Could not open Morphe Manager: " + exception);
            }
        }
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASE_ROOT + version)));
        } catch (Exception exception) {
            reportFailure(true, exception);
        }
    }
}
