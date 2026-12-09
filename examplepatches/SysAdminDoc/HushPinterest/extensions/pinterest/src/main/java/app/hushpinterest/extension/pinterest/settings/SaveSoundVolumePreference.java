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
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Save sound volume (#48): how loud the sounds picked for Custom save sound play. The same row,
 * made with {@code stream}, is Save sound follows (#48): which of the phone's volumes they follow,
 * media or notification. Neither one changes a volume on the phone.
 */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class SaveSoundVolumePreference extends Preference {
    static final String VOLUME_KEY = "action_save_sound_volume";
    static final String STREAM_KEY = "action_save_sound_stream";

    private final boolean stream;

    SaveSoundVolumePreference(Context context) {
        this(context, false);
    }

    SaveSoundVolumePreference(Context context, boolean stream) {
        super(HushPinterestPreferenceFragment.themed(context));
        this.stream = stream;
        setKey(stream ? STREAM_KEY : VOLUME_KEY);
        setPersistent(false);
        setTitle(L10n.t(context, stream ? "Save sound follows" : "Save sound volume"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        if (stream) {
            return L10n.f("%s. Which of your phone's volumes the sounds you pick follow.", label(SaveSound.stream()));
        }
        String volume = label(String.valueOf(SaveSound.volume()));
        return SaveSound.NOTIFICATION.equals(SaveSound.stream())
                ? L10n.f("%s. How loud the sounds you pick play, as a share of your phone's notification volume.", volume)
                : L10n.f("%s. How loud the sounds you pick play, as a share of your phone's media volume.", volume);
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        HushPinterestPreferenceFragment.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new HushPinterestPreferenceFragment.RowSemantics(this, Button.class));
    }

    private static String label(String choice) {
        switch (choice) {
            case "75": return L10n.t("Three quarters");
            case "50": return L10n.t("Half");
            case "25": return L10n.t("A quarter");
            case SaveSound.MEDIA: return L10n.t("Media volume");
            case SaveSound.NOTIFICATION: return L10n.t("Notification volume");
            default: return L10n.t("Full");
        }
    }

    private String[] choices() {
        return stream ? SaveSound.STREAMS : SaveSound.VOLUMES;
    }

    private String current() {
        return stream ? SaveSound.stream() : String.valueOf(SaveSound.volume());
    }

    private void tapped() {
        String[] choices = choices();
        CharSequence[] names = new CharSequence[choices.length];
        for (int index = 0; index < names.length; index++) names[index] = label(choices[index]);
        int checked = Math.max(0, Arrays.asList(choices).indexOf(current()));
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
        StringSetting setting = stream ? SaveSound.STREAM : SaveSound.VOLUME;
        setting.save(choice);
        notifyChanged();
        if (stream) {
            // The volume row names the volume it's a share of.
            Preference volume = findPreferenceInHierarchy(VOLUME_KEY);
            if (volume instanceof SaveSoundVolumePreference) ((SaveSoundVolumePreference) volume).notifyChanged();
        }
    }
}
