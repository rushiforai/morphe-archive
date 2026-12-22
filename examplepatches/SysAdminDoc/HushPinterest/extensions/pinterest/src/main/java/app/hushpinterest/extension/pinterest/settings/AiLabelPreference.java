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

import app.hushpinterest.extension.pinterest.ads.AiPins;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.StringSetting;

/** AI label (#48): what a pin Pinterest labels as made or changed with AI says about it. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class AiLabelPreference extends Preference implements HushPinterestPreferenceFragment.Pick {
    AiLabelPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_ai_label");
        setPersistent(false);
        setTitle(L10n.t(context, "AI label"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. What a pin page shows for a pin Pinterest labels as made or changed with AI. "
                + "The change shows on the next pin you open.", label(AiPins.LABEL.savedValue()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        SettingsRows.bindChoice(view, this);
    }

    static String label(String choice) {
        switch (choice) {
            case AiPins.SHORT: return L10n.t("AI");
            case AiPins.NONE: return L10n.t("No label");
            default: return L10n.t("Pinterest's label");
        }
    }

    private void tapped() {
        String[] choices = AiPins.LABELS;
        CharSequence[] names = new CharSequence[choices.length];
        for (int index = 0; index < names.length; index++) names[index] = label(choices[index]);
        int checked = Math.max(0, Arrays.asList(choices).indexOf(AiPins.LABEL.savedValue()));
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

    @Override
    public StringSetting picks() {
        return AiPins.LABEL;
    }

    @Override
    public void choose(String choice) {
        AiPins.LABEL.save(choice);
        notifyChanged();
    }
}
