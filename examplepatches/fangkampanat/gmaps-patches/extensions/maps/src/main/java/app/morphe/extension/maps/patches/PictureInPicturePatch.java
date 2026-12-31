package app.morphe.extension.maps.patches;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Utils;

/**
 * Patch-owned Picture-in-picture setting in the main Maps Settings. The row shows On or Off and opens an On/Off
 * dialog. While it is off, Maps' explicit entry from onUserLeaveHint does nothing and its auto-enter request
 * (Android 12+) becomes false. It starts on, as in Maps.
 */
@SuppressWarnings("unused")
public final class PictureInPicturePatch {
    private static final String TAG = "MorphePip";
    private static final String KEY = "morphe_picture_in_picture";
    private static final String PREFERENCES = "morphe_picture_in_picture";
    private static final String ENABLED = "enabled";
    private static final String TITLE = "Picture-in-picture";
    private static volatile Boolean enabled;
    private static WeakReference<AlertDialog> active = new WeakReference<>(null);

    private PictureInPicturePatch() {
    }

    /** Replaces Maps' only enterPictureInPictureMode call; while PiP is on, result and exceptions are unchanged. */
    public static boolean enterPictureInPictureMode(Activity activity, PictureInPictureParams params) {
        if (!isEnabled(activity)) {
            Log.i(TAG, "enter_blocked");
            return false;
        }
        return activity.enterPictureInPictureMode(params);
    }

    /** Filters the value Maps passes to its only PictureInPictureParams.Builder.setAutoEnterEnabled call. */
    public static boolean autoEnter(boolean requested) {
        if (requested && !isEnabled(Utils.getContext())) {
            Log.i(TAG, "auto_enter_blocked");
            return false;
        }
        return requested;
    }

    static void attach(Object fragment, String schema) {
        // Without the system feature Maps cannot enter PiP, so the switch would change nothing.
        MapsSettingsRows.add(fragment, schema, KEY, TITLE, activity ->
                activity.getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
                        ? state(isEnabled(activity)) : null, PictureInPicturePatch::choose);
    }

    /** On/Off dialog; choosing an option saves it, updates the row and closes the dialog. */
    private static void choose(Activity activity, Context mapsContext, MapsSettingsRows.Row row) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            AlertDialog prior = active.get();
            if (prior != null && prior.isShowing()) return;
            Context context = MapsSettingsRows.dialogContext(activity, mapsContext);
            int padding = Math.round(20 * context.getResources().getDisplayMetrics().density);
            LinearLayout body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(padding, padding / 2, padding, 0);
            TextView text = new TextView(context);
            text.setText("Shows navigation in a small window when you leave Maps.");
            text.setTextSize(14);
            body.addView(text);
            RadioGroup group = new RadioGroup(context);
            group.setOrientation(RadioGroup.VERTICAL);
            int onId = View.generateViewId(), offId = View.generateViewId();
            group.addView(option(context, onId, "On"));
            group.addView(option(context, offId, "Off"));
            group.check(isEnabled(activity) ? onId : offId);
            body.addView(group);
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(TITLE)
                    .setView(body)
                    .setNegativeButton("Cancel", null)
                    .create();
            // Set after the initial check, so only the user's choice saves.
            group.setOnCheckedChangeListener((ignored, checked) -> {
                boolean value = checked == onId;
                setEnabled(activity.getApplicationContext(), value);
                row.summary(state(value));
                Log.i(TAG, "switched;enabled=" + value);
                dialog.dismiss();
            });
            dialog.setOnDismissListener(ignored -> {
                if (active.get() == dialog) active = new WeakReference<>(null);
            });
            active = new WeakReference<>(dialog);
            dialog.show();
        } catch (Throwable error) {
            Log.w(TAG, "dialog_unavailable", error);
        }
    }

    private static RadioButton option(Context context, int id, String label) {
        RadioButton button = new RadioButton(context);
        button.setId(id);
        button.setText(label);
        return button;
    }

    private static boolean isEnabled(Context context) {
        Boolean value = enabled;
        if (value != null) return value;
        // Before the setting can be read, keep Maps' original behavior.
        if (context == null) return true;
        try {
            value = preferences(context).getBoolean(ENABLED, true);
        } catch (RuntimeException error) {
            Log.w(TAG, "setting_unavailable", error);
            return true;
        }
        enabled = value;
        return value;
    }

    private static void setEnabled(Context context, boolean value) {
        // The new value applies to this process even if it cannot be saved.
        enabled = value;
        try {
            preferences(context).edit().putBoolean(ENABLED, value).apply();
        } catch (RuntimeException error) {
            Log.w(TAG, "setting_not_saved", error);
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static String state(boolean on) {
        return on ? "On" : "Off";
    }
}
