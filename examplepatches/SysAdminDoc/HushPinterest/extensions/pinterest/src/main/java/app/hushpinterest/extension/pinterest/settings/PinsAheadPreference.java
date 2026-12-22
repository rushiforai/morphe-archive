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

import app.hushpinterest.extension.pinterest.ui.LoadAhead;
import app.hushpinterest.extension.shared.L10n;

/** Pins loaded ahead (#67): how many pins on each side Load pins ahead keeps ready. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class PinsAheadPreference extends Preference {
    PinsAheadPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_pins_ahead");
        setPersistent(false);
        setTitle(L10n.t(context, "Pins loaded ahead"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%1$s. More means quicker swipes and more memory and data while a pin is open.",
                label(LoadAhead.PINS_AHEAD.savedValue()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    static String label(String saved) {
        return label(LoadAhead.number(saved));
    }

    private static String label(int pins) {
        return L10n.quantity(pins, "%1$d pin on each side", "%1$d pins on each side", pins);
    }

    private void tapped() {
        String[] choices = LoadAhead.CHOICES;
        CharSequence[] names = new CharSequence[choices.length];
        int current = LoadAhead.number(LoadAhead.PINS_AHEAD.savedValue());
        int checked = 0;
        for (int index = 0; index < names.length; index++) {
            int pins = Integer.parseInt(choices[index]);
            names[index] = label(pins);
            if (pins == current) checked = index;
        }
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
        LoadAhead.PINS_AHEAD.save(choice);
        notifyChanged();
    }
}
