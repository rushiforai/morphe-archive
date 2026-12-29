/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 *
 * Based on MissingMicroGNotice.java (commit 4d9f274); modified for StepsApp on 2026-12-28.
 */
package io.github.wunderwungiel.patches.stepsapp.runtime;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;

/** Offers the MicroG download until it is answered once, and in place of a map. */
public final class MicroGNotice implements Application.ActivityLifecycleCallbacks {
    private static final String ANSWERED = "missing_notice_answered";
    private static final String SIGN_IN_ACTION = MicroG.PACKAGE + ".auth.GOOGLE_SIGN_IN";

    private final SharedPreferences preferences;
    private AlertDialog dialog;
    private boolean due;

    MicroGNotice(Context context) {
        preferences = MicroG.preferences(context);
        due = !preferences.getBoolean(ANSWERED, false);
    }

    /** Called from the map's placeholder. Returns whether the placeholder has been filled. */
    public static boolean showMapDownload(FrameLayout map) {
        try {
            Context context = map.getContext();
            if (MicroG.isInstalled(context)) return false;
            Button download = new Button(context);
            download.setText("Install MicroG 8 to see this map");
            download.setOnClickListener(clicked -> openDownloadPage(context));
            int wrap = FrameLayout.LayoutParams.WRAP_CONTENT;
            map.addView(download, new FrameLayout.LayoutParams(wrap, wrap, Gravity.CENTER));
            return true;
        } catch (RuntimeException error) {
            Log.w(MicroG.TAG, "Could not show the MicroG map button", error);
            return false;
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        // Signing in without MicroG asks again, also after "Not now".
        Intent intent = activity.getIntent();
        if (intent != null && SIGN_IN_ACTION.equals(intent.getAction())) due = true;
    }

    @Override
    public void onActivityResumed(Activity activity) {
        try {
            if (!due || activity.isFinishing() || MicroG.isInstalled(activity)) return;
            int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            int theme = night == Configuration.UI_MODE_NIGHT_YES
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
            dialog = new AlertDialog.Builder(activity, theme)
                    .setTitle("This app needs MicroG\u00A08")
                    .setMessage("Google features and notifications won't work until you install MicroG 8.")
                    .setPositiveButton("Download", (clicked, button) -> {
                        recordAnswer();
                        openDownloadPage(activity);
                    })
                    .setNegativeButton("Not now", (clicked, button) -> recordAnswer())
                    .setOnCancelListener(cancelled -> recordAnswer())
                    .create();
            dialog.setOwnerActivity(activity);
            dialog.show();
        } catch (RuntimeException error) {
            Log.w(MicroG.TAG, "Could not show the MicroG notice", error);
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (dialog == null || dialog.getOwnerActivity() != activity) return;
        try {
            dialog.dismiss();
        } catch (RuntimeException error) {
            Log.w(MicroG.TAG, "Could not close the MicroG notice", error);
        }
        dialog = null;
    }

    private void recordAnswer() {
        due = false;
        preferences.edit().putBoolean(ANSWERED, true).apply();
    }

    private static void openDownloadPage(Context context) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(MicroG.DOWNLOAD_URL));
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (RuntimeException error) {
            Log.w(MicroG.TAG, "Could not open the MicroG download page", error);
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}
