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

import app.hushpinterest.extension.pinterest.ui.LandingTab;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.StringSetting;

/** Opening tab: the bottom bar tab Pinterest opens on when it's started from its icon. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class LandingTabPreference extends Preference implements HushPinterestPreferenceFragment.Pick {
    LandingTabPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_landing_tab");
        setPersistent(false);
        setTitle(L10n.t(context, "Opening tab"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return L10n.f("%s. The tab Pinterest opens on when you start it from its icon. Links, notifications "
                + "and screens you come back to still open where they lead.", label(LandingTab.TAB.savedValue()));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    static String label(String tab) {
        switch (tab) {
            case LandingTab.SAVED: return L10n.t("Saved");
            case LandingTab.SEARCH: return L10n.t("Search");
            case LandingTab.NOTIFICATIONS: return L10n.t("Notifications");
            default: return L10n.t("Pinterest's choice");
        }
    }

    private void tapped() {
        String[] tabs = LandingTab.TABS;
        CharSequence[] names = new CharSequence[tabs.length];
        for (int index = 0; index < names.length; index++) names[index] = label(tabs[index]);
        int checked = Math.max(0, Arrays.asList(tabs).indexOf(LandingTab.TAB.savedValue()));
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    choose(tabs[which]);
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
        return LandingTab.TAB;
    }

    @Override
    public void choose(String tab) {
        LandingTab.TAB.save(tab);
        notifyChanged();
    }
}
