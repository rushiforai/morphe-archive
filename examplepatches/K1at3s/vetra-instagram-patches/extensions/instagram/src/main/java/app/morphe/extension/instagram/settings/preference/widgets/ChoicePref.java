/*
 * Copyright (C) 2026 Vetra contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings.preference.widgets;

import android.content.Context;

/** A list row whose choices are given in code, showing the chosen one under the title. */
public final class ChoicePref extends ListPref {
    /** The text shown for a saved value. */
    public interface Label {
        String of(String value);
    }

    private final String[] choices;
    private final Label label;

    public ChoicePref(Context context, String[] choices, Label label) {
        super(context);
        this.choices = choices;
        this.label = label;
    }

    @Override
    protected void onSetInitialValue(boolean restoreValue, Object defaultValue) {
        super.onSetInitialValue(restoreValue, defaultValue);
        CharSequence[] entries = new CharSequence[choices.length];
        for (int i = 0; i < choices.length; i++) entries[i] = label.of(choices[i]);
        setEntries(entries);
        setEntryValues(choices);
    }

    @Override
    public void setValue(String value) {
        super.setValue(value);
        notifyChanged();
    }

    @Override
    public CharSequence getSummary() {
        CharSequence entry = getEntry();
        return entry == null ? "" : entry;
    }
}
