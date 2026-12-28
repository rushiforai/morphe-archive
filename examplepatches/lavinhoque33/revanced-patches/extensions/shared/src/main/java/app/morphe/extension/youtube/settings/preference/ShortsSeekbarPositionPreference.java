/*
 * Copyright 2026 Morphe.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.settings.preference;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;

import app.morphe.extension.youtube.patches.shortsseekbar.SeekbarStudio;
import app.morphe.extension.youtube.patches.shortsseekbar.ShortsSeekbarSettings;

/**
 * Opens the Shorts seekbar position dialog.
 */
@SuppressWarnings({"unused", "deprecation"})
public class ShortsSeekbarPositionPreference extends Preference {

    public ShortsSeekbarPositionPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        updateSummary();
    }

    private void updateSummary() {
        setSummary(ShortsSeekbarSettings.buildSummary());
    }

    @Override
    protected void onClick() {
        SeekbarStudio.show(getContext(), this::updateSummary);
    }
}
