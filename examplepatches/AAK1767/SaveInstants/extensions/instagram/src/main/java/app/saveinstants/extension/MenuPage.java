/*
 * Copyright 2026 Save Instants contributors
 *
 * The Save Instants menu: the page the row in Instagram's Settings opens. It replaces the three
 * rows HushGram's fork kept under its Messages category, with the same wording.
 */
package app.saveinstants.extension;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

final class MenuPage {
    private MenuPage() {
    }

    static void open(Context context) {
        ScreenColors.followNight(context);
        ScreenColors palette = ScreenColors.current();
        Dialog dialog = new Dialog(context, palette.theme());

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(palette.background);

        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(Dim.dp(4), Dim.dp(4), Dim.dp(4), Dim.dp(4));
        ImageButton back = new ImageButton(context);
        back.setImageDrawable(SettingsIcons.icon(context, SettingsIcons.BACK, palette.title));
        back.setContentDescription(L10n.t(context, "Back"));
        back.setPadding(Dim.dp(12), Dim.dp(12), Dim.dp(12), Dim.dp(12));
        back.setBackground(ripple(palette));
        back.setOnClickListener(v -> dialog.dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(Dim.dp(48), Dim.dp(48)));
        TextView heading = new TextView(context);
        heading.setText(L10n.t(context, "Save Instants"));
        heading.setTextColor(palette.title);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        heading.setPaddingRelative(Dim.dp(8), 0, 0, 0);
        heading.setAccessibilityHeading(true);
        bar.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(bar);

        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);

        rows.addView(switchRow(context, palette, SettingsIcons.DOWNLOADS,
                L10n.t(context, "Save Instants"),
                L10n.t(context, "Records received Instants in the vault while you view them."),
                Settings.SAVE_INSTANTS.get(),
                on -> Settings.SAVE_INSTANTS.save(on)));
        rows.addView(switchRow(context, palette, SettingsIcons.DOWNLOADS,
                L10n.t(context, "Keep Instants offline"),
                L10n.t(context, "Automatically saves private media copies when capture is on."),
                Settings.KEEP_INSTANTS_OFFLINE.get(),
                on -> Settings.KEEP_INSTANTS_OFFLINE.save(on)));
        // Present only where the patch found Instagram's Instants viewer. Elsewhere the row says so
        // and does nothing, so a missing button is explained rather than a mystery.
        boolean viewerHooked = Viewer.available();
        View viewerRow = switchRow(context, palette, SettingsIcons.DOWNLOADS,
                L10n.t(context, "Download button on Instants"),
                viewerHooked
                        ? L10n.t(context, "Shows a download button over an Instant while you view it.")
                        : L10n.t(context, "Not available in this Instagram version."),
                viewerHooked && Settings.SHOW_VIEWER_BUTTON.get(),
                on -> {
                    if (viewerHooked) Settings.SHOW_VIEWER_BUTTON.save(on);
                });
        if (!viewerHooked) {
            viewerRow.setAlpha(0.5f);
            viewerRow.setOnClickListener(null);
            viewerRow.setClickable(false);
        }
        rows.addView(viewerRow);
        boolean galleryAvailable = CameraGallery.available();
        View galleryRow = switchRow(context, palette, SettingsIcons.FEED,
                L10n.t(context, "Gallery button on Instants camera"),
                L10n.t(context, galleryAvailable
                        ? "Choose a photo or short video to post with the shutter."
                        : "Not available in this Instagram version."),
                galleryAvailable && Settings.CAMERA_GALLERY.get(),
                on -> {
                    Settings.CAMERA_GALLERY.save(on);
                    CameraGallery.settingChanged();
                });
        if (!galleryAvailable) {
            galleryRow.setAlpha(0.5f);
            galleryRow.setOnClickListener(null);
            galleryRow.setClickable(false);
        }
        rows.addView(galleryRow);
        rows.addView(row(context, palette, SettingsIcons.FEED,
                L10n.t(context, "Saved Instants"),
                L10n.t(context, "Browse received Instants captured on this phone and download them."),
                () -> InstantsVaultPage.open(context)));
        rows.addView(row(context, palette, SettingsIcons.SEARCH,
                L10n.t(context, "Capture Instants from"),
                L10n.t(context, "Usernames to capture Instants from (empty = everyone). Tap to edit."),
                () -> InstantsVaultPage.openAllowlistDialog(context)));
        rows.addView(row(context, palette, SettingsIcons.DOWNLOADS,
                L10n.t(context, "Export vault backup"),
                L10n.t(context, "Save a ZIP in Files before uninstalling Instagram or switching phones."),
                () -> VaultBackupPicker.open(context, true)));
        rows.addView(row(context, palette, SettingsIcons.UPDATES,
                L10n.t(context, "Restore vault backup"),
                L10n.t(context, "Merge a backup ZIP into the vault."),
                () -> VaultBackupPicker.open(context, false)));
        rows.addView(row(context, palette, SettingsIcons.LICENSE,
                L10n.t(context, "Licenses"),
                L10n.t(context, "Open-source notices for this patch and the projects it is built on."),
                () -> showLicenses(context, palette)));

        ScrollView scroll = new ScrollView(context);
        scroll.addView(rows);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        SettingsDialog.keepOffTheBars(root);
        FocusRest.on(root);
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(palette.background));
            palette.paintBars(window);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.setNavigationBarContrastEnforced(false);
        }
        dialog.show();
    }

    private interface Toggled {
        void to(boolean on);
    }

    private static View switchRow(Context context, ScreenColors palette, String icon, String title, String summary,
            boolean on, Toggled toggled) {
        LinearLayout row = baseRow(context, palette, icon, title, summary);
        Switch toggle = new Switch(context);
        toggle.setChecked(on);
        toggle.setClickable(false);
        row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOnClickListener(v -> {
            boolean now = !toggle.isChecked();
            toggle.setChecked(now);
            toggled.to(now);
        });
        return row;
    }

    private static View row(Context context, ScreenColors palette, String icon, String title, String summary,
            Runnable tap) {
        LinearLayout row = baseRow(context, palette, icon, title, summary);
        ImageView chevron = new ImageView(context);
        chevron.setImageDrawable(new ScreenColors.Chevron(palette.summary, Dim.dp(2)));
        row.addView(chevron, new LinearLayout.LayoutParams(Dim.dp(16), Dim.dp(24)));
        row.setOnClickListener(v -> {
            try {
                tap.run();
            } catch (Throwable failure) {
                Logger.printException(() -> "Save Instants: a menu row failed", failure);
            }
        });
        return row;
    }

    private static LinearLayout baseRow(Context context, ScreenColors palette, String icon, String title,
            String summary) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Dim.dp(64));
        row.setPaddingRelative(Dim.dp(16), Dim.dp(10), Dim.dp(16), Dim.dp(10));
        row.setBackground(ripple(palette));
        row.setClickable(true);
        row.setFocusable(true);

        ImageView mark = new ImageView(context);
        mark.setImageDrawable(SettingsIcons.icon(context, icon, palette.title));
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams markSize = new LinearLayout.LayoutParams(Dim.dp(24), Dim.dp(24));
        markSize.setMarginEnd(Dim.dp(16));
        row.addView(mark, markSize);

        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(context);
        name.setText(title);
        name.setTextColor(palette.title);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        words.addView(name);
        TextView what = new TextView(context);
        what.setText(summary);
        what.setTextColor(palette.summary);
        what.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        words.addView(what);
        LinearLayout.LayoutParams wordSpace = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordSpace.setMarginEnd(Dim.dp(12));
        row.addView(words, wordSpace);
        return row;
    }

    /**
     * Morphe requires the notices of the projects this is built on to reach the person using the
     * software, so they are shown here exactly as NOTICE ships them.
     */
    private static void showLicenses(Context context, ScreenColors palette) {
        TextView text = new TextView(context);
        text.setText(LicenseNotice.TEXT);
        text.setTypeface(Typeface.MONOSPACE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        text.setTextColor(palette.title);
        text.setTextIsSelectable(true);
        text.setPadding(Dim.dp(16), Dim.dp(8), Dim.dp(16), Dim.dp(8));
        ScrollView scroll = new ScrollView(context);
        scroll.addView(text);
        new AlertDialog.Builder(context, palette.theme())
                .setTitle(L10n.t(context, "Licenses"))
                .setView(scroll)
                .setPositiveButton(L10n.t(context, "OK"), null)
                .show();
    }

    private static Drawable ripple(ScreenColors palette) {
        return new RippleDrawable(ColorStateList.valueOf(ScreenColors.half(palette.heading)), null,
                new ColorDrawable(0xFFFFFFFF));
    }
}
