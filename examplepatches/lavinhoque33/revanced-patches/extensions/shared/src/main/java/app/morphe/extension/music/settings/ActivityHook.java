/*
 * Copyright (C) 2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-11-25
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.music.settings;

import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceFragment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.music.patches.utils.MusicLightTheme;
import app.morphe.extension.music.settings.preference.ReVancedPreferenceFragment;
import app.morphe.extension.music.settings.preference.YouTubeMusicPreferenceFragment;
import app.morphe.extension.shared.settings.BaseActivityHook;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * @noinspection ALL
 */
public class ActivityHook {
    private static final String RVX_SETTINGS_INSTANCE = "rvx.music.settings.instance";
    private static final boolean USE_BOLD_ICONS = Settings.SETTINGS_INITIALIZED.get();

    static {
        Utils.setAppIsUsingBoldIcons(USE_BOLD_ICONS);
    }

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    public static Activity getActivity() {
        return activityRef.get();
    }

    /** Separates the RVX host from the stock Google Play Services resolution activity. */
    public static boolean isRvxSettingsActivity(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && BaseActivityHook.REVANCED_SETTINGS_INTENT.equals(intent.getDataString());
    }

    public static void saveSettingsInstance(Activity activity, Bundle state) {
        if (isRvxSettingsActivity(activity)) {
            state.putBoolean(RVX_SETTINGS_INSTANCE, true);
        }
    }

    public static boolean handleFinish(Activity activity) {
        return isRvxSettingsActivity(activity) && (BaseActivityHook.handleSettingsSearchBack(activity)
                || AbstractPreferenceFragment.showRestartDialogIfNeeded(activity));
    }

    /**
     * Enables Music's bold icon set after first-run initialization.
     *
     * @param original the server-provided feature flag value
     * @return whether bold icons should be used
     */
    public static boolean useBoldIcons(boolean original) {
        return USE_BOLD_ICONS;
    }

    /**
     * Injection point.
     *
     * @param object object is usually Activity, but sometimes object cannot be cast to Activity.
     *               Check whether object can be cast as Activity for a safe hook.
     */
    public static void setActivity(@NonNull Object object) {
        if (object instanceof Activity mActivity) {
            activityRef = new WeakReference<>(mActivity);
        }
    }

    /** Returns true when the RVX host or an RVX preference action has handled this launch. */
    public static boolean initialize(@NonNull Activity baseActivity, @Nullable Bundle savedInstanceState) {
        try {
            if (isRvxSettingsActivity(baseActivity)) {
                BaseActivityHook.initialize(new SearchableSettingsActivityHook(), baseActivity);
                return true;
            }

            Intent baseActivityIntent = baseActivity.getIntent();
            if (savedInstanceState != null && savedInstanceState.getBoolean(RVX_SETTINGS_INSTANCE)) {
                Intent restoredIntent = baseActivityIntent == null ? new Intent() : new Intent(baseActivityIntent);
                restoredIntent.setData(Uri.parse(BaseActivityHook.REVANCED_SETTINGS_INTENT));
                baseActivity.setIntent(restoredIntent);
                BaseActivityHook.initialize(new SearchableSettingsActivityHook(), baseActivity);
                return true;
            }

            String dataString = baseActivityIntent == null ? null : baseActivityIntent.getDataString();
            if (dataString == null || !Settings.includeWithIntent(dataString)) return false;

            // Legacy action intents use this activity only to forward their request.
            baseActivity.finish();

            // Save intent data in settings activity.
            Activity mActivity = activityRef.get();
            Intent intent = mActivity.getIntent();
            intent.setData(Uri.parse(dataString));
            mActivity.setIntent(intent);

            // Starts a new PreferenceFragment to handle activities freely.
            mActivity.getFragmentManager()
                    .beginTransaction()
                    .add(new ReVancedPreferenceFragment(), "")
                    .commit();

            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "initializeSettings failure", ex);
        }
        return false;
    }

    private static class SearchableSettingsActivityHook extends BaseActivityHook {
        @Override
        protected void customizeActivityTheme(Activity activity) {
            activity.setTheme(ResourceUtils.getStyleIdentifier("Theme.ReVanced.YouTubeMusic.Settings"));
            activity.getWindow().getDecorView().setBackgroundColor(getSettingsBackgroundColor());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // The stock resolution activity is translucent; RVX is an opaque settings screen.
                activity.setTranslucent(false);
            }
        }

        @Override
        protected int getContentViewResourceId() {
            return LAYOUT_REVANCED_SETTINGS_WITH_TOOLBAR;
        }

        @Override
        protected int getToolbarBackgroundColor() {
            return getSettingsBackgroundColor();
        }

        @Override
        protected Drawable getNavigationIcon() {
            return BaseThemeUtils.getBackButtonDrawable();
        }

        @Override
        protected PreferenceFragment createPreferenceFragment() {
            return new YouTubeMusicPreferenceFragment();
        }

        private int getSettingsBackgroundColor() {
            return MusicLightTheme.isEnabled()
                    ? MusicLightTheme.SURFACE
                    : ResourceUtils.getColor("yt_black_pure");
        }
    }

}
