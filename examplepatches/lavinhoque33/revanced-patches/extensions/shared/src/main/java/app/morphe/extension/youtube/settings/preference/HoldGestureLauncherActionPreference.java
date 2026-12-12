/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Hold gesture" launcher:
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5134
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.settings.preference;

import android.content.Context;
import android.util.AttributeSet;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.youtube.holdgesture.LauncherAction;
import app.morphe.extension.youtube.holdgesture.LauncherSlots;

/**
 * List of the actions for a slot of the launcher of the hold gesture, without the actions of
 * patches that were not used on the app. Those would leave the slot empty.
 */
@SuppressWarnings({"unused", "deprecation"})
public class HoldGestureLauncherActionPreference extends CustomDialogListPreference {

    public HoldGestureLauncherActionPreference(Context context, AttributeSet attrs, int defStyleAttr,
                                               int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public HoldGestureLauncherActionPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public HoldGestureLauncherActionPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HoldGestureLauncherActionPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        final CharSequence[] entries = getEntries();
        final CharSequence[] entryValues = getEntryValues();
        // The preference value is only loaded once it is attached to the hierarchy.
        final String currentValue = String.valueOf(Setting.getSettingFromPath(getKey()).get());
        final List<String> values = new ArrayList<>(entryValues.length);
        for (CharSequence value : entryValues) {
            values.add(value.toString());
        }

        final List<String> shown = LauncherSlots.choices(values, currentValue,
                value -> LauncherAction.valueOf(value).isAvailable());
        final CharSequence[] shownEntries = new CharSequence[shown.size()];
        final CharSequence[] shownValues = new CharSequence[shown.size()];
        for (int i = 0; i < shownValues.length; i++) {
            shownValues[i] = shown.get(i);
            shownEntries[i] = entries[values.indexOf(shown.get(i))];
        }

        setEntries(shownEntries);
        setEntryValues(shownValues);
    }

    @Override
    public boolean tracksNewEntries() {
        return false; // Entries depend on the patches that were used.
    }
}
