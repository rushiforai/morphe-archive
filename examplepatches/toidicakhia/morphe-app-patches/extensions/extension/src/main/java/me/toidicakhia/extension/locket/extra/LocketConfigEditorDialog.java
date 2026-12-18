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
// Remote Config snapshot viewer and hidden config editor dialogs.

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.patchesmenu.SettingsStyle;

final class LocketConfigEditorDialog {

    private LocketConfigEditorDialog() {
    }

    static void showRemoteConfig(Activity activity, SettingsStyle style) {
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        TextView body = new TextView(activity);
        body.setTextSize(11);
        body.setTypeface(Typeface.MONOSPACE);
        body.setTextColor(style.primaryText);
        body.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        if (snapshot == null || snapshot.isEmpty()) {
            body.setText("No feature-config snapshot captured yet. "
                    + "Restart Locket once with this patch applied, then check again.");
        } else {
            StringBuilder text = new StringBuilder();
            List<String> keys = new ArrayList<>(snapshot.keySet());
            Collections.sort(keys);
            for (String key : keys) {
                String value = snapshot.get(key);
                if (value != null && value.length() > 160) {
                    value = value.substring(0, 160) + "…";
                }
                text.append(key).append(" = ").append(value).append("\n\n");
            }
            body.setText(text.toString().trim());
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        new AlertDialog.Builder(activity)
                .setTitle("Remote Config snapshot")
                .setView(scroll)
                .setNegativeButton("Close", null)
                .show();
    }

    static void showEditor(Activity activity, SettingsStyle style, Runnable onOverridesChanged) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(style.dp(20), style.dp(20), style.dp(20), style.dp(12));
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Config editor", 22f, style.primaryText, style.mediumTypeface);
        content.addView(title);
        TextView hint = style.text(
                "Every hidden feature-config key from the last snapshot. Tap a key to edit "
                        + "its value — your overrides win over all other toggles and apply "
                        + "after restart. Unedited keys keep stock values.",
                13f, style.secondaryText, null);
        hint.setPadding(0, style.dp(6), 0, style.dp(12));
        content.addView(hint);

        EditText search = new EditText(activity);
        search.setHint("Search keys");
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT);
        search.setTextColor(style.primaryText);
        search.setHintTextColor(style.secondaryText);
        search.setBackground(style.rounded(0x22FFFFFF, 12));
        search.setPadding(style.dp(14), style.dp(10), style.dp(14), style.dp(10));
        content.addView(search, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout rowsBox = new LinearLayout(activity);
        rowsBox.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(rowsBox);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.topMargin = style.dp(12);
        content.addView(scroll, scrollParams);

        final boolean[] modified = {false};
        final Runnable[] rebuildRef = new Runnable[1];
        Runnable onEntryChanged = () -> {
            modified[0] = true;
            rebuildRef[0].run();
        };
        rebuildRef[0] = () -> rebuildConfigRows(activity, style, rowsBox, search, onEntryChanged);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                rebuildRef[0].run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        rebuildRef[0].run();

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(0, style.dp(12), 0, 0);
        TextView addKey = style.text("Add key", 14f, style.accent, style.mediumTypeface);
        addKey.setPadding(style.dp(8), style.dp(10), style.dp(20), style.dp(10));
        addKey.setOnClickListener(view -> {
            EditText keyInput = new EditText(activity);
            keyInput.setHint("android_some_feature_enabled");
            keyInput.setSingleLine(true);
            new AlertDialog.Builder(activity)
                    .setTitle("New config key")
                    .setView(keyInput)
                    .setPositiveButton("Next", (d, which) -> {
                        String newKey = keyInput.getText().toString().trim();
                        if (newKey.matches("[A-Za-z0-9_.\\-]{1,128}")) {
                            showConfigValueEditor(activity, style, newKey, onEntryChanged);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        footer.addView(addKey);

        TextView clearAll = style.text("Clear overrides", 14f, style.secondaryText,
                style.mediumTypeface);
        clearAll.setPadding(style.dp(8), style.dp(10), style.dp(20), style.dp(10));
        clearAll.setOnClickListener(view -> new AlertDialog.Builder(activity)
                .setTitle("Clear all overrides?")
                .setMessage("Removes every edited config value. Stock values apply again after restart.")
                .setPositiveButton("Clear", (d, which) -> {
                    LocketSettings.clearConfigOverrides(activity);
                    LocketPreferences.flush(activity);
                    onEntryChanged.run();
                    Toast.makeText(activity, "Overrides cleared. Restart Locket to apply.",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show());
        footer.addView(clearAll);

        TextView close = style.text("Close", 14f, style.accent, style.mediumTypeface);
        close.setPadding(style.dp(8), style.dp(10), style.dp(8), style.dp(10));
        close.setOnClickListener(view -> dialog.dismiss());
        footer.addView(close);
        content.addView(footer);

        dialog.setOnDismissListener(d -> {
            if (modified[0] && onOverridesChanged != null
                    && !activity.isFinishing() && !activity.isDestroyed()) {
                onOverridesChanged.run();
            }
        });
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(
                    (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.94),
                    (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.82));
        }
        dialog.show();
    }

    private static String configValuePreview(String value) {
        if (value == null || value.isEmpty()) {
            return "(empty)";
        }
        String flat = value.replace('\n', ' ');
        return flat.length() > 90 ? flat.substring(0, 90) + "…" : flat;
    }

    private static void rebuildConfigRows(
            Activity activity,
            SettingsStyle style,
            LinearLayout rowsBox,
            EditText search,
            Runnable onChanged) {
        String filter = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        rowsBox.removeAllViews();
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        Map<String, String> overrides = LocketSettings.getConfigOverrides();
        TreeSet<String> keys = new TreeSet<>();
        if (snapshot != null) {
            keys.addAll(snapshot.keySet());
        }
        keys.addAll(overrides.keySet());
        int shown = 0;
        for (String key : keys) {
            if (!filter.isEmpty() && !key.toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }
            if (++shown > 300) {
                TextView more = style.text("…refine search to see more", 13f,
                        style.secondaryText, null);
                more.setPadding(0, style.dp(8), 0, style.dp(8));
                rowsBox.addView(more);
                break;
            }
            boolean overridden = overrides.containsKey(key);
            String effective = overridden ? overrides.get(key)
                    : snapshot == null ? "" : snapshot.get(key);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(style.dp(10), style.dp(8), style.dp(10), style.dp(8));
            row.setBackground(style.rounded(overridden ? 0x33FFB000 : 0x18FFFFFF, 10));
            TextView keyView = style.text(key, 13f,
                    overridden ? style.accent : style.primaryText, style.mediumTypeface);
            row.addView(keyView);
            TextView valueView = style.text(
                    configValuePreview(effective)
                            + (overridden ? "  • overridden" : ""),
                    12f, style.secondaryText, null);
            row.addView(valueView);
            row.setOnClickListener(view -> showConfigValueEditor(
                    activity, style, key, onChanged));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = style.dp(6);
            rowsBox.addView(row, rowParams);
        }
        if (shown == 0) {
            TextView empty = style.text(
                    "No keys yet. Restart Locket once so a config snapshot is captured, "
                            + "or tap Add key to create an override by hand.",
                    13f, style.secondaryText, null);
            empty.setPadding(0, style.dp(12), 0, style.dp(12));
            rowsBox.addView(empty);
        }
    }

    static String flipBooleanConfigValue(String value) {
        String trimmed = value == null ? "" : value.trim();
        if ("true".equalsIgnoreCase(trimmed)) {
            return "false";
        }
        if ("false".equalsIgnoreCase(trimmed)) {
            return "true";
        }
        if ("1".equals(trimmed)) {
            return "0";
        }
        if ("0".equals(trimmed)) {
            return "1";
        }
        return null;
    }

    private static void showConfigValueEditor(
            Activity activity,
            SettingsStyle style,
            String key,
            Runnable onChanged) {
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        Map<String, String> overrides = LocketSettings.getConfigOverrides();
        String snapshotValue = snapshot == null ? null : snapshot.get(key);
        String current = overrides.containsKey(key) ? overrides.get(key) : snapshotValue;

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(style.dp(16), style.dp(4), style.dp(16), 0);
        EditText input = new EditText(activity);
        input.setText(current == null ? "" : current);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setTextColor(style.primaryText);
        box.addView(input);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, style.dp(10), 0, 0);

        String message = snapshotValue == null
                ? "Not present in the last snapshot; saving creates an override."
                : "Stock value: " + configValuePreview(snapshotValue)
                + (overrides.containsKey(key) ? "\nCurrently overridden." : "");

        AlertDialog editorDialog = new AlertDialog.Builder(activity)
                .setTitle(key)
                .setMessage(message)
                .setView(box)
                .setPositiveButton("Save override", (d, which) -> {
                    LocketSettings.setConfigOverride(activity, key,
                            input.getText().toString());
                    LocketPreferences.flush(activity);
                    onChanged.run();
                    Toast.makeText(activity, "Saved. Restart Locket to apply.",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .create();

        if (flipBooleanConfigValue(current) != null) {
            TextView toggle = style.text("Toggle", 14f, style.accent, style.mediumTypeface);
            toggle.setPadding(style.dp(8), style.dp(8), style.dp(20), style.dp(8));
            toggle.setOnClickListener(view -> {
                String flipped = flipBooleanConfigValue(input.getText().toString());
                if (flipped == null) {
                    return;
                }
                input.setText(flipped);
                LocketSettings.setConfigOverride(activity, key, flipped);
                LocketPreferences.flush(activity);
                onChanged.run();
                Toast.makeText(activity, key + " = " + flipped + " (applies after restart)",
                        Toast.LENGTH_SHORT).show();
            });
            actions.addView(toggle);
        }
        if (overrides.containsKey(key)) {
            TextView remove = style.text("Remove override", 14f, style.secondaryText,
                    style.mediumTypeface);
            remove.setPadding(style.dp(8), style.dp(8), style.dp(20), style.dp(8));
            remove.setOnClickListener(view -> {
                LocketSettings.setConfigOverride(activity, key, null);
                LocketPreferences.flush(activity);
                onChanged.run();
                editorDialog.dismiss();
            });
            actions.addView(remove);
        }
        box.addView(actions);
        editorDialog.show();
    }
}
