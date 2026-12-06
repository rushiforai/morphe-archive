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

import app.hushpinterest.extension.pinterest.ui.SaveSound;
import app.hushpinterest.extension.shared.L10n;

/** Save sound volume (#48): how loud the sounds picked for Custom save sound play. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class SaveSoundVolumePreference extends Preference {
    SaveSoundVolumePreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_save_sound_volume");
        setPersistent(false);
        setTitle(L10n.t(context, "Save sound volume"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. How loud the sounds you pick play, as a share of your phone's media volume.",
                label(String.valueOf(SaveSound.volume())));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        HushPinterestPreferenceFragment.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new HushPinterestPreferenceFragment.RowSemantics(this, Button.class));
    }

    private static String label(String volume) {
        switch (volume) {
            case "75": return L10n.t("Three quarters");
            case "50": return L10n.t("Half");
            case "25": return L10n.t("A quarter");
            default: return L10n.t("Full");
        }
    }

    private void tapped() {
        String[] volumes = SaveSound.VOLUMES;
        CharSequence[] names = new CharSequence[volumes.length];
        for (int index = 0; index < names.length; index++) names[index] = label(volumes[index]);
        int checked = Math.max(0, Arrays.asList(volumes).indexOf(String.valueOf(SaveSound.volume())));
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    choose(volumes[which]);
                    shown.dismiss();
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .create();
        HushDialogs.prepareChoices(dialog);
        dialog.show();
        HushDialogs.paint(dialog);
    }

    void choose(String volume) {
        SaveSound.VOLUME.save(volume);
        notifyChanged();
    }
}
