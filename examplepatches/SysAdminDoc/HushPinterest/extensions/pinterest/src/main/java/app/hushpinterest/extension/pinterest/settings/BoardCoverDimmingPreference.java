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

import app.hushpinterest.extension.pinterest.ui.BoardTabCovers;
import app.hushpinterest.extension.shared.L10n;

/** Board cover dimming (#67): how dark Pinterest's shade over the picture at the top of a board tab is. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class BoardCoverDimmingPreference extends Preference {
    BoardCoverDimmingPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_board_cover_dimming");
        setPersistent(false);
        setTitle(L10n.t(context, "Board cover dimming"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. How dark the shade over the picture at the top of a board tab on Home is. "
                + "The change shows the next time the tab opens.", label(BoardTabCovers.DIMMING.savedValue()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    static String label(String dimming) {
        switch (dimming) {
            case BoardTabCovers.LIGHT: return L10n.t("Light shade");
            case BoardTabCovers.NONE: return L10n.t("No shade");
            default: return L10n.t("Pinterest's shade");
        }
    }

    private void tapped() {
        String[] dimmings = BoardTabCovers.DIMMINGS;
        CharSequence[] names = new CharSequence[dimmings.length];
        for (int index = 0; index < names.length; index++) names[index] = label(dimmings[index]);
        int checked = Math.max(0, Arrays.asList(dimmings).indexOf(BoardTabCovers.DIMMING.savedValue()));
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    choose(dimmings[which]);
                    shown.dismiss();
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .create();
        HushDialogs.prepareChoices(dialog);
        dialog.show();
        HushDialogs.paint(dialog);
    }

    void choose(String dimming) {
        BoardTabCovers.DIMMING.save(dimming);
        notifyChanged();
    }
}
