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

import java.util.Arrays;

import app.hushpinterest.extension.pinterest.ui.BoardSheet;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.StringSetting;

/** Board list height (#33, #48): how far Expand board list opens the Save to sheet. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class BoardSheetSizePreference extends Preference implements HushPinterestPreferenceFragment.Pick {
    BoardSheetSizePreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_board_sheet_size");
        setPersistent(false);
        setTitle(L10n.t(context, "Board list height"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. How far Expand board list opens the sheet when you save a pin. Fit your boards "
                + "stops under your last board, or at the top of the screen when they don't all fit.",
                label(BoardSheet.size()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        SettingsRows.bindChoice(view, this);
    }

    static String label(String size) {
        if (BoardSheet.OWN.equals(size)) return L10n.t("Pinterest's own height");
        return BoardSheet.FIT.equals(size) ? L10n.t("Fit your boards") : L10n.t("Full screen");
    }

    private void tapped() {
        String[] sizes = BoardSheet.SIZES;
        CharSequence[] names = new CharSequence[sizes.length];
        for (int index = 0; index < names.length; index++) names[index] = label(sizes[index]);
        int checked = Math.max(0, Arrays.asList(sizes).indexOf(BoardSheet.size()));
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    choose(sizes[which]);
                    shown.dismiss();
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .create();
        HushDialogs.prepareChoices(dialog);
        dialog.show();
        HushDialogs.paint(dialog);
    }

    @Override
    public StringSetting picks() {
        return BoardSheet.SIZE;
    }

    @Override
    public void choose(String size) {
        BoardSheet.SIZE.save(size);
        notifyChanged();
    }
}
