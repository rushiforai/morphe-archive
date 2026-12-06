/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.shared.settings.preference;

import android.content.Context;
import android.os.Bundle;
import android.util.AttributeSet;

import app.morphe.extension.shared.patches.VideoEffectsPatch;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;

/**
 * Off and the names of the video effects.
 */
@SuppressWarnings({"unused", "deprecation"})
public class VideoEffectListPreference extends CustomDialogListPreference {

    public VideoEffectListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        updateEntries();
    }

    public VideoEffectListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        updateEntries();
    }

    public VideoEffectListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        updateEntries();
    }

    public VideoEffectListPreference(Context context) {
        super(context);
        updateEntries();
    }

    private void updateEntries() {
        setEntries(VideoEffectsPatch.getEffectEntries());
        setEntryValues(VideoEffectsPatch.getEffectEntryValues());
    }

    /**
     * Shows the effects after they were changed.
     */
    public void refreshEntries() {
        updateEntries();
        AbstractPreferenceFragment.updateListPreferenceSummary(this, SharedYouTubeSettings.VIDEO_EFFECT);
    }

    @Override
    protected void showDialog(Bundle state) {
        updateEntries();
        super.showDialog(state);
    }

    @Override
    public boolean tracksNewEntries() {
        return false; // The effects are user data.
    }
}
