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
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.pinterest.ui.OpeningBoard;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/** Opening board (#67): the board tab Home opens on when Pinterest starts from its icon, typed by name. */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class OpeningBoardPreference extends Preference {
    /** The name box on screen, for tests. */
    @Nullable static AlertDialog typing;

    OpeningBoardPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_opening_board");
        setPersistent(false);
        setTitle(L10n.t(context, "Opening board"));
        setOnPreferenceClickListener(preference -> {
            type();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        String board = OpeningBoard.BOARD.savedValue().trim();
        if (board.isEmpty()) {
            return L10n.t("All, as Pinterest opens Home. Type a board's name to open Home on its tab when you "
                    + "start Pinterest from its icon.");
        }
        return L10n.f("%s. Home opens on this board's tab when you start Pinterest from its icon and the opening "
                + "tab is Home. Clear the name for All.", L10n.isolate(board));
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    /** A box for the board's name, filled with the one saved. */
    void type() {
        Context context = HushPinterestPreferenceFragment.themed(getContext());
        EditText field = new EditText(context);
        field.setId(android.R.id.edit);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        field.setSingleLine(true);
        field.setText(OpeningBoard.BOARD.savedValue());
        field.setSelection(field.getText().length());
        FrameLayout holder = new FrameLayout(context);
        int side = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, ScreenColors.SIDE_DP,
                context.getResources().getDisplayMetrics()));
        holder.setPaddingRelative(side, side / 2, side, 0);
        holder.addView(field, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));
        try {
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(getTitle())
                    .setMessage(L10n.t("Type the board's name the way its tab at the top of Home shows it. "
                            + "Leave it empty for All."))
                    .setView(holder)
                    .setPositiveButton(L10n.t("Save"), (shown, which) -> choose(String.valueOf(field.getText())))
                    .setNegativeButton(L10n.t("Cancel"), null)
                    .create();
            dialog.setOnDismissListener(gone -> {
                if (typing == gone) typing = null;
            });
            dialog.create();
            ScreenColors.dialog(dialog);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            typing = dialog;
        } catch (RuntimeException failure) {
            Logger.printInfo(() -> "Could not show the opening board name box: " + failure.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("Couldn't open the name box. Try again."));
        }
    }

    /** Saves [name] trimmed. Empty leaves Home on All. */
    void choose(String name) {
        OpeningBoard.BOARD.save(name == null ? "" : name.trim());
        notifyChanged();
    }
}
