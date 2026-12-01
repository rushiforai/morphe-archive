/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.preference.Preference;
import android.view.View;
import android.widget.Button;

import java.util.Arrays;

import app.hushpinterest.extension.pinterest.ui.PostedDate;
import app.hushpinterest.extension.shared.L10n;

/** Image size shows (#55): whether Show image size gives the width and height, the file size or both. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class ImageSizeShowsPreference extends Preference {
    ImageSizeShowsPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_image_size_shows");
        setPersistent(false);
        setTitle(L10n.t(context, "Image size shows"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. The file size is for the copy Pinterest sends the app, which can be smaller than the "
                + "original upload. HushPinterest asks Pinterest's image server for it once per pin.",
                label(PostedDate.SIZE_SHOWS.savedValue()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        HushPinterestPreferenceFragment.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new HushPinterestPreferenceFragment.RowSemantics(this, Button.class));
    }

    private static String label(String choice) {
        switch (choice) {
            case PostedDate.FILE_SIZE: return L10n.t("File size");
            case PostedDate.BOTH: return L10n.t("Width, height and file size");
            default: return L10n.t("Width and height");
        }
    }

    private void tapped() {
        String[] choices = PostedDate.SHOWS;
        CharSequence[] names = new CharSequence[choices.length];
        for (int index = 0; index < names.length; index++) names[index] = label(choices[index]);
        int checked = Math.max(0, Arrays.asList(choices).indexOf(PostedDate.SIZE_SHOWS.savedValue()));
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    choose(choices[which]);
                    shown.dismiss();
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .create();
        HushDialogs.prepareChoices(dialog);
        dialog.show();
        HushDialogs.paint(dialog);
    }

    void choose(String choice) {
        PostedDate.SIZE_SHOWS.save(choice);
        notifyChanged();
    }
}
