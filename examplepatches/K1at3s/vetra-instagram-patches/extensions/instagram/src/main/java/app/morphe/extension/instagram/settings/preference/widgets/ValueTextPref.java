/*
 * Copyright (C) 2026 Vetra contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings.preference.widgets;

import static app.morphe.extension.instagram.utils.IgStr.str;

import android.content.Context;

import java.util.function.Predicate;

import app.morphe.extension.instagram.settings.preference.Helper;
import app.morphe.extension.shared.Utils;

/** A text row that shows the saved text under the title, or its description while there is none. */
public final class ValueTextPref extends EditTextPref {
    private Predicate<String> check = value -> true;
    private String invalidMessage;

    public ValueTextPref(Context context) {
        super(context);
        Helper helper = new Helper(context);
        setOnPreferenceChangeListener((preference, value) -> {
            if (!check.test((String) value)) {
                Utils.showToastShort(str(invalidMessage));
                return false;
            }
            return helper.setValue(preference, value);
        });
    }

    /** Refuses text the feature can't use, saying why. */
    public void setCheck(Predicate<String> check, String invalidMessage) {
        this.check = check;
        this.invalidMessage = invalidMessage;
    }

    @Override
    public void setText(String text) {
        super.setText(text);
        notifyChanged();
    }

    @Override
    public CharSequence getSummary() {
        String text = getText();
        return text == null || text.trim().isEmpty() ? super.getSummary() : text;
    }
}
