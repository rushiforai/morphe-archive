/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/2524
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.shared.settings.preference;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

import app.morphe.extension.shared.ui.ColorDot;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * A theme selector that shows the color of every choice as a swatch in its dialog, and the color of
 * the selected choice at the end of its own row, the same way a color picker row shows its color.
 * <p>
 * The apps decide what each choice looks like, because the colors a theme applies depend on the app.
 */
@SuppressWarnings({"unused", "deprecation"})
public abstract class ThemeColorListPreference extends IconListPreference {

    /** Key suffix of the setting that holds the color of the Custom choice. */
    private static final String CUSTOM_COLOR_KEY_SUFFIX = "_custom_color";

    private final SharedPreferences.OnSharedPreferenceChangeListener customColorListener =
            (preferences, changedKey) -> {
                if (changedKey != null && changedKey.equals(getKey() + CUSTOM_COLOR_KEY_SUFFIX)) {
                    // The settings screen applies the new value in its own listener of this same
                    // change, so the row is only drawn again after that listener ran.
                    Utils.runOnMainThread(this::notifyChanged);
                }
            };

    public ThemeColorListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initWidget();
    }

    public ThemeColorListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initWidget();
    }

    public ThemeColorListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        initWidget();
    }

    public ThemeColorListPreference(Context context) {
        super(context);
        initWidget();
    }

    private void initWidget() {
        if (ColorPickerPreference.LAYOUT_REVANCED_COLOR_DOT_WIDGET != 0) {
            setWidgetLayoutResource(ColorPickerPreference.LAYOUT_REVANCED_COLOR_DOT_WIDGET);
        }
    }

    /**
     * @param entryValue A value of {@link #getEntryValues()}.
     * @return The background color the theme applies when that value is selected.
     */
    @ColorInt
    protected abstract int getThemeColor(@NonNull Context context, @NonNull String entryValue);

    @NonNull
    @Override
    protected Drawable[] resolveIconDrawables() {
        CharSequence[] values = getEntryValues();
        if (values == null) {
            return new Drawable[0];
        }

        Context context = getContext();
        Drawable[] swatches = new Drawable[values.length];
        for (int i = 0, length = values.length; i < length; i++) {
            final String value = values[i].toString();
            try {
                swatches[i] = ColorDot.createColorDotDrawable(getThemeColor(context, value));
            } catch (Exception ex) {
                Logger.printException(() -> "Could not resolve theme color of: " + value, ex);
            }
        }

        return swatches;
    }

    @Override
    protected void showDialog(Bundle state) {
        // The Custom color and the Material You colors can change between two dialogs.
        discardIconDrawables();
        super.showDialog(state);
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);

        View colorDot = view.findViewById(ColorPickerPreference.ID_PREFERENCE_COLOR_DOT);
        String value = getValue();
        if (colorDot == null || value == null) {
            return;
        }

        try {
            ColorDot.applyColorDot(colorDot, getThemeColor(getContext(), value), colorDot.isEnabled());
        } catch (Exception ex) {
            Logger.printException(() -> "Could not show theme color of: " + value, ex);
        }
    }

    @Override
    protected void onAttachedToHierarchy(PreferenceManager preferenceManager) {
        super.onAttachedToHierarchy(preferenceManager);

        SharedPreferences preferences = preferenceManager.getSharedPreferences();
        if (preferences != null) {
            preferences.registerOnSharedPreferenceChangeListener(customColorListener);
        }
    }

    @Override
    protected void onPrepareForRemoval() {
        super.onPrepareForRemoval();

        SharedPreferences preferences = getSharedPreferences();
        if (preferences != null) {
            preferences.unregisterOnSharedPreferenceChangeListener(customColorListener);
        }
    }
}
