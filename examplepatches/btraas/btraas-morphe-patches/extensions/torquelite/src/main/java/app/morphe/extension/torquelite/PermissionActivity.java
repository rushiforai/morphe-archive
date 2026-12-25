package app.morphe.extension.torquelite;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowInsets;
import android.widget.TextView;

import java.util.List;

/**
 * Asks for the permissions the app needs before it starts, as it sets itself up, and creates its
 * folders, only when it starts.
 */
@SuppressWarnings("deprecation")
public final class PermissionActivity extends Activity {
    private static final String TAG = "morphe: torquelite";

    static final String EXTRA_START_INTENT = "morphe.startIntent";

    private static final int REQUEST_PERMISSIONS = 1;

    /** Waiting for the user to come back from the "All files access" settings screen. */
    private boolean waitingForSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView message = new TextView(this);
        message.setText("Torque needs a few permissions to connect to your adapter and to keep its files.");
        message.setTextColor(Color.WHITE);
        message.setBackgroundColor(Color.BLACK);
        message.setGravity(Gravity.CENTER);
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 32, getResources().getDisplayMetrics());
        message.setPadding(padding, padding, padding, padding);
        if (Build.VERSION.SDK_INT >= 30) {
            message.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(padding + bars.left, padding + bars.top, padding + bars.right, padding + bars.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(message);

        if (savedInstanceState == null) askForPermissions();
    }

    private void askForPermissions() {
        try {
            List<String> missing = CompatibilityPatch.missingPermissions(this);
            if (!missing.isEmpty()) {
                requestPermissions(missing.toArray(new String[0]), REQUEST_PERMISSIONS);
                return;
            }
        } catch (Exception ex) {
            Log.e(TAG, "Could not ask for permissions", ex);
        }
        askForStorage();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        askForStorage();
    }

    private void askForStorage() {
        if (CompatibilityPatch.hasStorage(this)) {
            startTorque();
            return;
        }
        if (!CompatibilityPatch.usesAllFilesAccess(this)) {
            // The storage permission was denied in the permission dialog.
            startTorque();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Allow access to Torque's files")
                .setMessage("Torque keeps its dashboard layout, vehicle profiles, themes and logs on your phone's storage, " +
                        "mostly in the .torque folder. Turn on \"Allow access to manage all files\" on the next screen " +
                        "so that it can read and save them.")
                .setCancelable(false)
                .setPositiveButton("Continue", (dialog, which) -> {
                    waitingForSettings = true;
                    CompatibilityPatch.openAllFilesAccessSettings(this);
                })
                .setNegativeButton("Not now", (dialog, which) -> startTorque())
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (waitingForSettings) {
            waitingForSettings = false;
            startTorque();
        }
    }

    private void startTorque() {
        if (isFinishing()) return;
        CompatibilityPatch.startWithPermissionsAsked(this);

        Intent start = getIntent().getParcelableExtra(EXTRA_START_INTENT);
        if (start == null) start = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (start != null) startActivity(start);
        finish();
    }
}
