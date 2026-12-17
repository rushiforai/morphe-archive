package app.morphe.extension.youtube.settings;

import app.morphe.extension.shared.settings.BaseActivityHook;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.preference.PreferenceFragment;

import app.morphe.extension.shared.settings.BaseHostActivity;
import app.morphe.extension.youtube.settings.icons.SettingsIcons;
import app.morphe.extension.youtube.settings.preference.YouTubePreferenceFragment;
import app.morphe.extension.youtube.utils.ThemeUtils;

public class YouTubeHostActivity extends BaseHostActivity {

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    @Override
    public void onBackPressed() {
        if (handleBackPress()) {
            BaseActivityHook.closeSettings(this);
        }
    }

    /**
     * Customizes the activity theme based on dark/light mode.
     */
    @Override
    protected void customizeActivityTheme(Activity activity) {
        activity.setTheme(ThemeUtils.getThemeId());
    }

    /**
     * Returns the resource ID for the YouTube settings layout.
     */
    @Override
    protected int getContentViewResourceId() {
        return LAYOUT_REVANCED_SETTINGS_WITH_TOOLBAR;
    }

    /**
     * Returns the toolbar background color based on dark/light mode.
     */
    @Override
    protected int getToolbarBackgroundColor() {
        return ThemeUtils.getToolbarBackgroundColor();
    }

    /**
     * Returns the navigation icon drawable for the toolbar.
     */
    @Override
    protected Drawable getNavigationIcon() {
        return SettingsIcons.getBackButtonDrawable();
    }

    /**
     * Creates a new {@link YouTubePreferenceFragment} for the activity.
     */
    @Override
    protected PreferenceFragment createPreferenceFragment() {
        return new YouTubePreferenceFragment();
    }

}
