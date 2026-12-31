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
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * Adds a "Turn-off action" row to WARP Settings > Advanced and performs the
 * chosen disable action directly when the user turns the VPN off instead of
 * showing the stock pause dialog.
 */
public final class WarpTurnOffSettings {
    private static final String TAG = "WarpTurnOff";
    private static final String PREFS_NAME = "warp_patches";
    private static final String KEY_ACTION = "turn_off_action";
    private static final String ROW_TAG = "warp_turn_off_row";

    static final String ACTION_ASK = "ask";
    static final String ACTION_15_MINUTES = "15_minutes";
    static final String ACTION_1_HOUR = "1_hour";
    static final String ACTION_DNS_ONLY = "dns_only";
    static final String ACTION_UNTIL_TURN_ON = "until_turn_on";

    // Keep these codes in sync with the smali dispatch in TurnOffActionPatch.kt.
    static final int CODE_ASK = 0;
    static final int CODE_15_MINUTES = 1;
    static final int CODE_1_HOUR = 2;
    static final int CODE_DNS_ONLY = 3;
    static final int CODE_UNTIL_TURN_ON = 4;

    static final String ROW_TITLE = "Turn-off action";
    static final String LABEL_ASK = "Ask every time";
    static final String LABEL_15_MINUTES = "Pause for 15 minutes";
    static final String LABEL_1_HOUR = "Pause for 1 hour";
    static final String LABEL_DNS_ONLY = "Switch to DNS only mode";
    static final String LABEL_UNTIL_TURN_ON = "Until I turn it back on";

    static final String[] ACTIONS = {
            ACTION_ASK,
            ACTION_15_MINUTES,
            ACTION_1_HOUR,
            ACTION_DNS_ONLY,
            ACTION_UNTIL_TURN_ON,
    };

    private WarpTurnOffSettings() {
    }

    public static void attach(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            attachInternal(activity);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to attach turn-off action row", t);
        }
    }

    static String normalizeAction(String value) {
        if (ACTION_15_MINUTES.equals(value)
                || ACTION_1_HOUR.equals(value)
                || ACTION_DNS_ONLY.equals(value)
                || ACTION_UNTIL_TURN_ON.equals(value)) {
            return value;
        }
        return ACTION_ASK;
    }

    static int actionToCode(String action) {
        String normalized = normalizeAction(action);
        if (ACTION_15_MINUTES.equals(normalized)) {
            return CODE_15_MINUTES;
        }
        if (ACTION_1_HOUR.equals(normalized)) {
            return CODE_1_HOUR;
        }
        if (ACTION_DNS_ONLY.equals(normalized)) {
            return CODE_DNS_ONLY;
        }
        if (ACTION_UNTIL_TURN_ON.equals(normalized)) {
            return CODE_UNTIL_TURN_ON;
        }
        return CODE_ASK;
    }

    static String actionLabel(String action) {
        String normalized = normalizeAction(action);
        if (ACTION_15_MINUTES.equals(normalized)) {
            return LABEL_15_MINUTES;
        }
        if (ACTION_1_HOUR.equals(normalized)) {
            return LABEL_1_HOUR;
        }
        if (ACTION_DNS_ONLY.equals(normalized)) {
            return LABEL_DNS_ONLY;
        }
        if (ACTION_UNTIL_TURN_ON.equals(normalized)) {
            return LABEL_UNTIL_TURN_ON;
        }
        return LABEL_ASK;
    }

    static String getAction(SharedPreferences prefs) {
        if (prefs == null) {
            return ACTION_ASK;
        }
        return normalizeAction(prefs.getString(KEY_ACTION, ACTION_ASK));
    }

    public static String getAction(Context context) {
        if (context == null) {
            return ACTION_ASK;
        }
        try {
            return getAction(prefs(context));
        } catch (Throwable t) {
            Log.w(TAG, "Unable to read turn-off action", t);
            return ACTION_ASK;
        }
    }

    /** Returns one of the CODE_* constants for the injected smali dispatcher. */
    public static int getConfiguredAction(Context context) {
        return actionToCode(getAction(context));
    }

    static void saveAction(SharedPreferences prefs, String action) {
        if (prefs == null) {
            return;
        }
        prefs.edit().putString(KEY_ACTION, normalizeAction(action)).commit();
    }

    public static void saveAction(Context context, String action) {
        if (context == null) {
            return;
        }
        try {
            saveAction(prefs(context), action);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to save turn-off action", t);
        }
    }

    private static SharedPreferences prefs(Context context) {
        Context application = context.getApplicationContext();
        return (application != null ? application : context)
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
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
        int anchorId = id(activity, "diagnosticsBtn");
        if (anchorId == 0) {
            return;
        }
        View anchor = activity.findViewById(anchorId);
        if (anchor == null || anchor.getParent() == null) {
            return;
        }
        ViewGroup parent = (ViewGroup) anchor.getParent();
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
        View topSeparator = row.findViewById(id(activity, "rowTopSeparator"));
        if (topSeparator != null) {
            // The About row above already ends with a separator.
            topSeparator.setVisibility(View.GONE);
        }
        TextView title = row.findViewById(id(activity, "rowTitle"));
        TextView value = row.findViewById(id(activity, "rowValueLong"));
        if (title == null || value == null) {
            return;
        }
        View outerDescription = row.findViewById(id(activity, "rowOuterDescription"));
        if (outerDescription != null) {
            outerDescription.setVisibility(View.GONE);
        }
        title.setText(ROW_TITLE);
        value.setVisibility(View.VISIBLE);
        value.setText(actionLabel(getAction(activity)));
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
        int index = parent.indexOfChild(anchor);
        parent.addView(row, index);
    }

    private static void showDialog(Activity activity, TextView valueView) {
        if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
            return;
        }
        String current = getAction(activity);
        String[] labels = new String[ACTIONS.length];
        int checked = 0;
        for (int i = 0; i < ACTIONS.length; i++) {
            labels[i] = actionLabel(ACTIONS[i]);
            if (ACTIONS[i].equals(current)) {
                checked = i;
            }
        }
        new AlertDialog.Builder(activity)
                .setTitle(ROW_TITLE)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    String selected = ACTIONS[which];
                    saveAction(activity, selected);
                    valueView.setText(actionLabel(selected));
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
