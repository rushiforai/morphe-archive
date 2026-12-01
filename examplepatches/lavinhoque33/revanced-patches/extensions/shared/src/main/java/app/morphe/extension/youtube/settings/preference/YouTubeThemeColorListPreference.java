/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.youtube.settings.preference;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;

import app.morphe.extension.shared.settings.preference.ThemeColorListPreference;
import app.morphe.extension.youtube.patches.theme.ThemePatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Shows the colors of the dark and the light theme choices of YouTube.
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeThemeColorListPreference extends ThemeColorListPreference {

    public YouTubeThemeColorListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public YouTubeThemeColorListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public YouTubeThemeColorListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public YouTubeThemeColorListPreference(Context context) {
        super(context);
    }

    @Override
    protected int getThemeColor(@NonNull Context context, @NonNull String entryValue) {
        final boolean dark = !Settings.LIGHT_THEME.key.equals(getKey());

        return ThemePatch.getThemeColor(context, dark, entryValue);
    }
}
