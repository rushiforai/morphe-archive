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

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.StringSetting;

/** Long-press menu (#69): Pinterest's round menu, its list of named buttons, or whichever it picked. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class LongPressMenuPreference extends Preference implements HushPinterestPreferenceFragment.Pick {
    LongPressMenuPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_long_press_menu");
        setPersistent(false);
        setTitle(L10n.t(context, "Long-press menu"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. Picks which menu opens when you long-press a grid pin, Pinterest's round one or its "
                + "list of named buttons. Keep the long-press menu open works only on the round one.",
                label(LongPressMenuSetting.PICKED.savedValue()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        SettingsRows.bindChoice(view, this);
    }

    static String label(String menu) {
        if (LongPressMenuSetting.ROUND.equals(menu)) return L10n.t("Round menu");
        return LongPressMenuSetting.LIST.equals(menu) ? L10n.t("List of buttons") : L10n.t("Pinterest's choice");
    }

    private void tapped() {
        String[] menus = LongPressMenuSetting.MENUS;
        CharSequence[] names = new CharSequence[menus.length];
        for (int index = 0; index < names.length; index++) names[index] = label(menus[index]);
        int checked = Arrays.asList(menus).indexOf(LongPressMenuSetting.known(LongPressMenuSetting.PICKED.savedValue()));
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    choose(menus[which]);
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
        return LongPressMenuSetting.PICKED;
    }

    @Override
    public void choose(String menu) {
        LongPressMenuSetting.PICKED.save(menu);
        notifyChanged();
    }
}
