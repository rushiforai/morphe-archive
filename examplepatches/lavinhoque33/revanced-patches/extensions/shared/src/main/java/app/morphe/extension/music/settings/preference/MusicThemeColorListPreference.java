/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.music.settings.preference;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;

import app.morphe.extension.music.patches.utils.DrawableColorPatch;
import app.morphe.extension.shared.settings.preference.ThemeColorListPreference;

/**
 * Shows the colors of the app theme choices of YouTube Music.
 */
@SuppressWarnings({"unused", "deprecation"})
public class MusicThemeColorListPreference extends ThemeColorListPreference {

    public MusicThemeColorListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public MusicThemeColorListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public MusicThemeColorListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MusicThemeColorListPreference(Context context) {
        super(context);
    }

    @Override
    protected int getThemeColor(@NonNull Context context, @NonNull String entryValue) {
        return DrawableColorPatch.getThemeColor(context, entryValue);
    }
}
