/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4162
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Dialog;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.AttributeSet;
import android.util.Pair;
import android.widget.LinearLayout;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;

/**
 * Asks to confirm, then removes the dot of all settings that {@link NewSettingsIndicator} shows as new.
 */
@SuppressWarnings({"unused", "deprecation"})
public class ClearNewSettingsIndicatorPreference extends Preference {

    {
        setPersistent(false);
    }

    public ClearNewSettingsIndicatorPreference(Context context, AttributeSet attrs, int defStyleAttr,
                                               int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public ClearNewSettingsIndicatorPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ClearNewSettingsIndicatorPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ClearNewSettingsIndicatorPreference(Context context) {
        super(context);
    }

    @Override
    protected void onClick() {
        try {
            Pair<Dialog, LinearLayout> dialogPair = CustomDialog.create(
                    getContext(),
                    // Title.
                    str("morphe_settings_new_indicator_clear_dialog_title"),
                    // Message.
                    str("morphe_settings_new_indicator_clear_dialog_message"),
                    // No EditText.
                    null,
                    // OK button text.
                    null,
                    // OK button action.
                    this::clear,
                    // Cancel button action.
                    () -> {
                    },
                    // No neutral button.
                    null,
                    null,
                    true
            );
            dialogPair.first.show();
        } catch (Exception ex) {
            Logger.printException(() -> "onClick failure", ex);
        }
    }

    private void clear() {
        PreferenceGroup root = getParent();
        if (root == null) {
            Logger.printException(() -> "Preference is not in a screen");
            return;
        }
        while (root.getParent() != null) {
            root = root.getParent();
        }

        NewSettingsIndicator.markAllSeen((PreferenceScreen) root);
    }
}
