/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.util.TypedValue;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;

/** Connects the optional assistant to the exact RVX controller that owns its search panel. */
public abstract class ActivitySettingsAssistantHost implements SettingsAssistantHost {
    private final Activity activity;
    private final BaseSearchViewController controller;

    protected ActivitySettingsAssistantHost(Activity activity, BaseSearchViewController controller) {
        this.activity = activity;
        this.controller = controller;
    }

    @Override
    public final Activity getActivity() {
        return activity;
    }

    @Override
    public final BaseSearchViewController getSearchController() {
        return controller;
    }

    @Override
    public final int getTextColor() {
        return BaseThemeUtils.getAppForegroundColor();
    }

    @Override
    public final int getSecondaryTextColor() {
        return resolveThemeColor(android.R.attr.textColorSecondary);
    }

    @Override
    public final int getAccentColor() {
        return resolveThemeColor(android.R.attr.colorAccent);
    }

    @Override
    public final String getInputHint() {
        return str("morphe_settings_assistant_hint");
    }

    @Override
    public final String getOffTopicNote() {
        return str("morphe_settings_assistant_offtopic_note");
    }

    private int resolveThemeColor(int attr) {
        TypedValue value = new TypedValue();
        if (activity.getTheme().resolveAttribute(attr, value, true)) {
            if (value.resourceId != 0) {
                ColorStateList colors = activity.getColorStateList(value.resourceId);
                if (colors != null) {
                    return colors.getDefaultColor();
                }
            }
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return value.data;
            }
        }
        return getTextColor();
    }

    protected final void openBuiltIn(String activityClass, @Nullable String page,
                                     @Nullable String rootPage, String backExtra) {
        if (activity.isFinishing() || activity.isDestroyed()
                || AbstractPreferenceFragment.showRestartDialogIfNeeded(activity)) {
            return;
        }

        Intent intent = new Intent().setClassName(activity, activityClass);
        String targetPage = page != null && canLoadClass(activity, page) ? page : rootPage;
        if (targetPage != null) {
            intent.putExtra(":android:show_fragment", targetPage);
            intent.putExtra(backExtra, true);
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }

        try {
            activity.startActivity(intent);
            activity.finish();
        } catch (RuntimeException ex) {
            Logger.printDebug(() -> "Could not open stock settings", ex);
        }
    }

    protected static boolean canLoadClass(Activity activity, String className) {
        try {
            Class.forName(className, false, activity.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError ignored) {
            return false;
        }
    }
}
