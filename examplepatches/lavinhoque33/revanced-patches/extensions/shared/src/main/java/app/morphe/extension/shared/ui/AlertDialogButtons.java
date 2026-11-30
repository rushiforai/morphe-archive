/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 *
 * The press effect is Morphe's: https://github.com/MorpheApp/morphe-patches-library
 * (ViewAnimations.applyPressEffect), kept in {@link ViewAnimations}.
 */

package app.morphe.extension.shared.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.Button;

/**
 * Gives the action buttons of RVX's own {@link AlertDialog}s the same press effect that
 * {@link CustomDialog} buttons have, so every RVX prompt feels the same.
 * <p>
 * Only dialogs RVX builds itself get the effect. Stock app dialogs never go through this class.
 */
public final class AlertDialogButtons {
    private static final int[] ACTION_BUTTONS = {
            AlertDialog.BUTTON_POSITIVE,
            AlertDialog.BUTTON_NEGATIVE,
            AlertDialog.BUTTON_NEUTRAL
    };

    private AlertDialogButtons() {}

    /**
     * Builds dialogs that press their buttons in while held.
     * <p>
     * The buttons only exist once the dialog is shown, so the effect is applied from the show listener.
     * Do not replace that listener on dialogs created from this builder.
     */
    public static class Builder extends AlertDialog.Builder {
        public Builder(Context context) {
            super(context);
        }

        public Builder(Context context, int themeResId) {
            super(context, themeResId);
        }

        @Override
        public AlertDialog create() {
            AlertDialog dialog = super.create();
            dialog.setOnShowListener(shown -> applyPressEffect(dialog));

            return dialog;
        }
    }

    /**
     * Presses in the action buttons of a dialog that is showing (or has been shown at least once).
     */
    public static void applyPressEffect(AlertDialog dialog) {
        for (int actionButton : ACTION_BUTTONS) {
            Button button = dialog.getButton(actionButton);
            if (button != null) ViewAnimations.applyPressEffect(button);
        }
    }
}
