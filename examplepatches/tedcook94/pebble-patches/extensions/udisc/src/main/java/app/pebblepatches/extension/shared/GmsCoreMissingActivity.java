package app.pebblepatches.extension.shared;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

/**
 * Shown instead of the app while GmsCore isn't installed, because apps that show a map on their first
 * screen crash without it. Restarts the app once GmsCore is there. Declared in the manifest by the GmsCore
 * support patch.
 */
public final class GmsCoreMissingActivity extends Activity {
    private static final String TAG = "PebblePatches";
    private static final String DOWNLOAD_URL = "https://morphe.software/microg";

    private AlertDialog dialog;

    @Override
    protected void onResume() {
        super.onResume();
        if (GmsCoreConnection.isAvailable(this)) {
            restartApp();
            return;
        }
        if (dialog != null) return;

        CharSequence appName = getApplicationInfo().loadLabel(getPackageManager());
        dialog = new AlertDialog.Builder(this, GmsCorePrompt.DIALOG_THEME)
                .setTitle("Install Morphe MicroG")
                .setMessage(appName + " needs Morphe MicroG 8.0.0 or later. Older versions of MicroG no longer "
                        + "work.\n\nInstall it, then come back here.")
                .setPositiveButton("Download", null)
                .setNegativeButton("Close", (d, which) -> finish())
                .setOnCancelListener(d -> finish())
                .create();
        dialog.show();
        // Set here so that the tap doesn't close the dialog; the user comes back to it.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> openDownload());
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) dialog.dismiss();
        super.onDestroy();
    }

    private void openDownload() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD_URL)));
        } catch (RuntimeException e) {
            Log.w(TAG, "No app can open " + DOWNLOAD_URL, e);
        }
    }

    /** Needs a new process, because the app set itself up without GmsCore in this one. */
    private void restartApp() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null) startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }
}
