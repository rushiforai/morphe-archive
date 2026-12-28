/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.Calendar;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.settings.Settings;

/**
 * A toolbar button that searches YouTube between two dates, using the "after:" and "before:"
 * words of the search.
 */
@SuppressWarnings("unused")
public final class DateSearchButton {

    private static final String BUTTON_TAG = "morphe_date_search";

    private static final int TOOLBAR_ID = ResourceUtils.getIdIdentifier("toolbar");

    private DateSearchButton() {
    }

    /**
     * Injection point. Adds the button beside the search button of YouTube.
     */
    public static void setSearchButtonView(String enumName, View parentView, ImageView imageView) {
        if (!Settings.DATE_SEARCH.get() || !("SEARCH".equals(enumName)
                || "SEARCH_BOLD".equals(enumName) || "SEARCH_CAIRO".equals(enumName))) {
            return;
        }
        parentView.post(() -> addButton(parentView));
    }

    private static void addButton(View searchButton) {
        try {
            View toolbarItem = searchButton;
            ViewGroup toolbar = null;
            View current = searchButton;
            while (current.getParent() instanceof ViewGroup parent) {
                if (current.getId() != View.NO_ID
                        && current.getResources().getResourceEntryName(current.getId()).startsWith("menu_item_")) {
                    toolbar = parent;
                    toolbarItem = current;
                    break;
                }
                if (TOOLBAR_ID != 0 && parent.getId() == TOOLBAR_ID) {
                    toolbar = parent;
                    toolbarItem = current;
                    break;
                }
                current = parent;
            }
            if (toolbar == null || toolbar.findViewWithTag(BUTTON_TAG) != null) {
                return;
            }
            Drawable drawable = ResourceUtils.getDrawable("morphe_date_search_button");
            if (drawable == null) {
                Logger.printException(() -> "Date search drawable not found");
                return;
            }

            ViewGroup.LayoutParams params = toolbarItem.getLayoutParams();
            if (params instanceof LinearLayout.LayoutParams linear) {
                LinearLayout.LayoutParams copy = new LinearLayout.LayoutParams(linear);
                copy.width = Dim.dp48;
                copy.weight = 0;
                params = copy;
            } else {
                params = new ViewGroup.LayoutParams(Dim.dp48, Dim.dp48);
            }

            FrameLayout button = new FrameLayout(toolbarItem.getContext());
            button.setTag(BUTTON_TAG);
            button.setContentDescription(str("morphe_date_search_title"));
            ImageView icon = new ImageView(toolbarItem.getContext());
            drawable.mutate().setTint(ThemeUtils.getAppForegroundColor());
            icon.setImageDrawable(drawable);
            button.addView(icon, new FrameLayout.LayoutParams(Dim.dp24, Dim.dp24, Gravity.CENTER));
            button.setOnClickListener(view -> showDialog());
            toolbar.addView(button, Math.max(toolbar.indexOfChild(toolbarItem), 0), params);
        } catch (Exception ex) {
            Logger.printException(() -> "addButton failure", ex);
        }
    }

    private static void showDialog() {
        try {
            Activity activity = Utils.getActivity();
            if (activity == null) {
                return;
            }
            EditText query = CustomDialog.createEditText(activity);
            query.setHint(str("morphe_date_search_hint"));
            query.setSingleLine(true);

            // Chosen dates as yyyy-mm-dd, or empty for any date.
            final String[] after = {""};
            final String[] before = {""};
            Button afterButton = CustomDialog.createButton(activity, "", null);
            Button beforeButton = CustomDialog.createButton(activity, "", null);
            setDateText(afterButton, "morphe_date_search_after", after[0]);
            setDateText(beforeButton, "morphe_date_search_before", before[0]);
            afterButton.setOnClickListener(view ->
                    pickDate(activity, afterButton, "morphe_date_search_after", after));
            beforeButton.setOnClickListener(view ->
                    pickDate(activity, beforeButton, "morphe_date_search_before", before));

            new CustomDialog.Builder(activity)
                    .setTitle(str("morphe_date_search_title"))
                    .setEditText(query)
                    .addContent(CustomDialog.createButtonRow(activity, afterButton, beforeButton))
                    .setOkButton(str("morphe_search"),
                            () -> search(activity, query.getText().toString(), after[0], before[0]))
                    .setCancelButton()
                    .build()
                    .showWithKeyboard(query);
        } catch (Exception ex) {
            Logger.printException(() -> "showDialog failure", ex);
        }
    }

    private static void setDateText(Button button, String key, String date) {
        button.setText(str(key, date.isEmpty() ? str("morphe_date_search_any") : date));
    }

    private static void pickDate(Activity activity, Button button, String key, String[] date) {
        Calendar now = Calendar.getInstance();
        final int theme = Utils.isDarkModeEnabled()
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        DatePickerDialog picker = new DatePickerDialog(activity, theme, (view, year, month, day) -> {
            date[0] = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            setDateText(button, key, date[0]);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        picker.setButton(DialogInterface.BUTTON_NEUTRAL, str("morphe_date_search_any"), (dialog, which) -> {
            date[0] = "";
            setDateText(button, key, date[0]);
        });
        picker.show();
    }

    private static void search(Activity activity, String text, String after, String before) {
        String query = text.trim();
        if (query.isEmpty()) {
            Utils.showToastShort(str("morphe_date_search_empty"));
            return;
        }
        if (!after.isEmpty()) {
            query += " after:" + after;
        }
        if (!before.isEmpty()) {
            query += " before:" + before;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query)));
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "search failure", ex);
        }
    }
}
