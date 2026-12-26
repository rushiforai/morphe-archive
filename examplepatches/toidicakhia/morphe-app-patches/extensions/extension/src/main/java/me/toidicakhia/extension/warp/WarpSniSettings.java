/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.Resources;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Adds a "Custom SNI" row to the WARP settings screen and opens a dialog
 * for editing the MASQUE TLS SNI hostname at runtime.
 */
public final class WarpSniSettings {
    private static final String TAG = "WarpSni";
    private static final String ROW_TAG = "warp_custom_sni_row";

    private WarpSniSettings() {
    }

    public static void attach(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            attachInternal(activity);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to attach custom SNI settings row", t);
        }
    }

    private static int id(Activity activity, String name) {
        Resources res = activity.getResources();
        int id = res.getIdentifier(name, "id", activity.getPackageName());
        if (id != 0) {
            return id;
        }
        return res.getIdentifier(name, "id", "com.cloudflare.onedotonedotonedotone");
    }

    private static void attachInternal(Activity activity) {
        int separatorId = id(activity, "connectionOptionBtnSeparator");
        if (separatorId == 0) {
            return;
        }
        View separator = activity.findViewById(separatorId);
        if (separator == null || separator.getParent() == null) {
            return;
        }
        ViewGroup parent = (ViewGroup) separator.getParent();
        if (parent.findViewWithTag(ROW_TAG) != null) {
            return;
        }
        int layoutId = activity.getResources().getIdentifier(
                "layout_settings_row", "layout", activity.getPackageName());
        if (layoutId == 0) {
            layoutId = activity.getResources().getIdentifier(
                    "layout_settings_row", "layout", "com.cloudflare.onedotonedotonedotone");
        }
        if (layoutId == 0) {
            return;
        }
        View row = LayoutInflater.from(activity).inflate(layoutId, parent, false);
        row.setTag(ROW_TAG);
        TextView title = row.findViewById(id(activity, "rowTitle"));
        TextView value = row.findViewById(id(activity, "rowValueLong"));
        if (title == null || value == null) {
            return;
        }
        View outerDescription = row.findViewById(id(activity, "rowOuterDescription"));
        if (outerDescription != null) {
            outerDescription.setVisibility(View.GONE);
        }
        title.setText("Custom SNI");
        value.setVisibility(View.VISIBLE);
        value.setText(WarpSniRuntime.getConfiguredHostname(activity));
        View.OnClickListener clickListener = v -> showDialog(activity, value);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(clickListener);
        if (value.getParent() instanceof ViewGroup) {
            ViewGroup clickTarget = (ViewGroup) value.getParent();
            clickTarget.setClickable(true);
            clickTarget.setFocusable(true);
            clickTarget.setOnClickListener(clickListener);
        }
        int index = parent.indexOfChild(separator);
        parent.removeViewAt(index);
        parent.addView(row, index);
    }

    static String initialDialogText(String customHostname) {
        return customHostname == null ? "" : customHostname;
    }

    static boolean shouldRejectInput(String raw) {
        if (raw == null) {
            return true;
        }
        // Blank input is accepted: it clears the custom hostname and falls
        // back to the build default, same as the Reset button.
        return WarpSniRuntime.normalizeHostname(raw) == null && !raw.trim().isEmpty();
    }

    private static boolean saveInput(Activity activity, EditText input) {
        String raw = input.getText().toString();
        if (shouldRejectInput(raw)) {
            input.setError("Enter 1-30 ASCII hostname characters");
            return false;
        }
        // saveCustomHostname commits synchronously, so the value is on disk
        // before restartApp kills the process below.
        WarpSniRuntime.saveCustomHostname(activity, WarpSniRuntime.normalizeHostname(raw));
        return true;
    }

    /**
     * Restarts the WARP process so the saved custom SNI native library is
     * loaded on the next start (the library is loaded once per process).
     * Returns false without killing the process when no launch intent is
     * available, so the caller can fall back to a manual restart.
     */
    static boolean restartApp(Activity activity) {
        if (activity == null) {
            return false;
        }
        Intent launch;
        try {
            launch = activity.getPackageManager()
                    .getLaunchIntentForPackage(activity.getPackageName());
        } catch (Throwable t) {
            Log.w(TAG, "Unable to resolve launch intent for restart", t);
            return false;
        }
        if (launch == null || launch.getComponent() == null) {
            return false;
        }
        Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
        try {
            activity.startActivity(restart);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to restart WARP for custom SNI", t);
            return false;
        }
        Runtime.getRuntime().exit(0);
        return true;
    }

    private static void refreshValue(Activity activity, TextView valueView) {
        valueView.setText(WarpSniRuntime.getConfiguredHostname(activity));
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics()));
    }

    private static void showDialog(Activity activity, TextView valueView) {
        if (activity.isFinishing()) {
            return;
        }
        // Prefill only the saved custom hostname, not the effective one:
        // with no custom hostname the field starts blank (hint shows the
        // build default), so tapping Save cannot silently turn the build
        // default into a redundant custom entry that re-patches the
        // native library on the next start.
        final String customHostname = WarpSniRuntime.getCustomHostname(activity);
        final String buildDefault = WarpSniRuntime.getBuildDefaultHostname(activity);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 20);
        container.setPadding(padding, dp(activity, 8), padding, 0);

        TextView description = new TextView(activity);
        description.setText("MASQUE TLS SNI hostname (1-30 ASCII characters). "
                + "Leave blank or tap Reset to use the build default (" + buildDefault + "). "
                + "Save applies the next time WARP starts; Save & restart applies right away.");
        description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        container.addView(description, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint(buildDefault);
        input.setText(initialDialogText(customHostname));
        input.setSelection(input.getText().length());
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(activity, 12);
        container.addView(input, inputLp);

        Button saveAndRestart = new Button(activity);
        saveAndRestart.setText("Save & restart");
        LinearLayout.LayoutParams restartLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        restartLp.topMargin = dp(activity, 12);
        container.addView(saveAndRestart, restartLp);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Custom SNI hostname")
                .setView(container)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Reset", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (save != null) {
                save.setOnClickListener(v -> {
                    if (!saveInput(activity, input)) {
                        return;
                    }
                    refreshValue(activity, valueView);
                    Toast.makeText(activity,
                            "Custom SNI saved. Restart WARP to apply.",
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });
            }
            saveAndRestart.setOnClickListener(v -> {
                if (!saveInput(activity, input)) {
                    return;
                }
                refreshValue(activity, valueView);
                dialog.dismiss();
                if (!restartApp(activity)) {
                    Toast.makeText(activity,
                            "Custom SNI saved. Restart WARP to apply.",
                            Toast.LENGTH_SHORT).show();
                }
            });
            Button reset = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (reset != null) {
                reset.setOnClickListener(v -> {
                    WarpSniRuntime.saveCustomHostname(activity, null);
                    refreshValue(activity, valueView);
                    Toast.makeText(activity,
                            "Custom SNI reset. Restart WARP to apply.",
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });
            }
        });
        dialog.show();
    }
}
