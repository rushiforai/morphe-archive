/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6876
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ui.AlertDialogButtons;
import app.morphe.extension.shared.utils.Logger;

/**
 * Tells the user which GmsCore to install, instead of opening the app.
 * <p>
 * This is not a dialog of the main activity, because without GmsCore the app closes
 * its own activities within a second of launch, and the dialog with them.
 */
public final class GmsCoreMissingActivity extends Activity {

    @Nullable
    private AlertDialog dialog;

    /**
     * Closes the app and shows only this activity, in a new process.
     * The main activity must not continue, because it fails in many ways without GmsCore.
     */
    static void replaceApp(Activity mainActivity) {
        // Not started from the main activity. YouTube overrides startActivity() with code that only works
        // after its onCreate() is done, and that logs the failure instead of throwing it.
        Context context = mainActivity.getApplicationContext();
        context.startActivity(
                Intent.makeRestartActivityTask(new ComponentName(context, GmsCoreMissingActivity.class)));
        // In YouTube Music this activity has its own task. Unless the main activity is finished,
        // Android opens it again below this activity, which closes and opens the app endlessly.
        mainActivity.finish();
        System.exit(0);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            String groupId = GmsCoreSupport.getGmsCoreVendorGroupId();
            StringBuilder message = new StringBuilder(str("gms_core_dialog_not_installed_message",
                    GmsCoreSupport.getGmsCoreName(groupId), GmsCoreSupport.getGmsCorePackageName(groupId)));
            String otherGroupId = GmsCoreSupport.findOtherGmsCoreVendorGroupId(getPackageManager());
            if (otherGroupId != null) {
                message.append("\n\n").append(str("gms_core_dialog_other_installed_message",
                        GmsCoreSupport.getGmsCoreName(otherGroupId),
                        GmsCoreSupport.getGmsCorePackageName(otherGroupId)));
            }

            // The window of this activity has the old platform theme, as it must be translucent.
            // The dialogs of the app need its theme and its main activity.
            boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            dialog = new AlertDialogButtons.Builder(this, night
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                    .setTitle(str("gms_core_dialog_title"))
                    .setMessage(message)
                    .setPositiveButton(str("gms_core_dialog_open_website_text"),
                            (dialogInterface, which) -> GmsCoreSupport.openGmsCoreDownload(this))
                    .setOnCancelListener(dialogInterface -> finish())
                    .create();
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        } catch (Exception ex) {
            Logger.printException(() -> "onCreate failure", ex);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
        super.onDestroy();
        // Nothing else of the app works without GmsCore. Opening the app checks for it again.
        if (isFinishing()) {
            System.exit(0);
        }
    }
}
