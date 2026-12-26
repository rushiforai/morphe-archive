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
import android.preference.PreferenceScreen;
import android.preference.TwoStatePreference;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart;

/**
 * Switches Pinterest can see: a row on the Privacy page that lists every switch {@link PinterestSees}
 * marks with the red !, ticked while it's on. A tick there is the switch's own row changing, the way
 * Reset to defaults changes it, so its page follows and a restart is noted where one is needed.
 * Turn them all off turns off the ones that are on and leaves the Undo Reset to defaults leaves.
 */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
final class PinterestSeesPreference extends Preference {
    /** The row's key, for the settings search. No setting is behind it. */
    static final String KEY = "action_pinterest_sees";

    private final HushPinterestPreferenceFragment page;

    PinterestSeesPreference(HushPinterestPreferenceFragment page, Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        this.page = page;
        setKey(KEY);
        setPersistent(false);
        setTitle(L10n.t(context, "Switches Pinterest can see"));
        setSummary(L10n.t(context, "Every switch with the red ! in one list, ticked while it's on. Turn them off "
                + "here one at a time or all at once."));
        setOnPreferenceClickListener(preference -> {
            show();
            return true;
        });
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    /** The list, with Turn them all off, Close, and Restart Pinterest while a change waits for it. */
    @Nullable
    AlertDialog show() {
        Context context = getContext();
        PreferenceScreen screen = page.getPreferenceScreen();
        List<TwoStatePreference> rows = screen == null ? Collections.emptyList() : PinterestSees.rows(screen);
        CharSequence[] names = new CharSequence[rows.size()];
        boolean[] on = new boolean[rows.size()];
        for (int index = 0; index < names.length; index++) {
            names[index] = rows.get(index).getTitle();
            on[index] = rows.get(index).isChecked();
        }
        AlertDialog dialog = HushDialogs.builder(context)
                .setTitle(getTitle())
                .setMultiChoiceItems(names, on, (shown, which, tick) -> {
                    page.putBack(rows.get(which), tick);
                    buttons((AlertDialog) shown, rows);
                })
                .setNeutralButton(L10n.t("Turn them all off"), (shown, which) -> turnAllOff(rows))
                .setNegativeButton(L10n.t("Restart Pinterest"), (shown, which) -> restart())
                .setPositiveButton(L10n.t("Close"), null)
                .create();
        HushDialogs.prepareChoices(dialog);
        dialog.show();
        HushDialogs.paint(dialog);
        buttons(dialog, rows);
        return dialog;
    }

    /**
     * Turn them all off only while one is on, and Restart Pinterest only while a change waits for a
     * restart. Looked at again once the change has gone through, since the restart is noted after.
     */
    private void buttons(AlertDialog dialog, List<TwoStatePreference> rows) {
        showButtons(dialog, rows);
        if (dialog.getListView() != null) dialog.getListView().post(() -> showButtons(dialog, rows));
    }

    private void showButtons(AlertDialog dialog, List<TwoStatePreference> rows) {
        Button all = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        if (all != null) all.setEnabled(!switchedOn(rows).isEmpty());
        Button restart = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (restart != null) {
            restart.setVisibility(ReopenSettingsAfterRestart.changesWaiting(getContext()) > 0 ? View.VISIBLE : View.GONE);
        }
    }

    private static List<TwoStatePreference> switchedOn(List<TwoStatePreference> rows) {
        List<TwoStatePreference> on = new ArrayList<>();
        for (TwoStatePreference row : rows) if (row.isChecked()) on.add(row);
        return on;
    }

    /** Turns off the ones that are on, through their rows, with Undo under the page to turn them back on. */
    void turnAllOff(List<TwoStatePreference> rows) {
        List<TwoStatePreference> on = switchedOn(rows);
        if (on.isEmpty()) return;
        for (TwoStatePreference row : on) page.putBack(row, false);
        String message = L10n.t("The switches Pinterest can see are off.");
        Runnable undo = () -> {
            for (TwoStatePreference row : on) page.putBack(row, true);
            Utils.showToastLong(L10n.t("Settings restored."));
        };
        if (page.navigation != null) page.navigation.offerUndo(message, undo);
        else Utils.showToastLong(message);
    }

    private void restart() {
        if (page.navigation != null) page.navigation.restartNow();
        else ReopenSettingsAfterRestart.restartInto(getContext(), "Privacy");
    }
}
