package app.nopro200.extension.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.preference.PreferenceFragment;
import android.view.View;
import android.widget.Toolbar;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseActivityHook;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.nopro200.extension.settings.preference.CarlyPreferenceFragment;

/**
 * Hooks {@code com.google.android.gms.common.api.GoogleApiActivity}, which the app ships but does
 * not use for its own settings, to show the Morphe settings instead. The activity is reused
 * instead of declaring a new one, because adding an activity to the manifest fails for root
 * installations.
 */
@SuppressWarnings({"unused", "deprecation", "RedundantSuppression"})
public class CarlyActivityHook extends BaseActivityHook {

    private static final String GOOGLE_API_ACTIVITY_CLASS =
            "com.google.android.gms.common.api.GoogleApiActivity";

    /**
     * Injection point.
     */
    public static void initialize(Activity parentActivity) {
        // The app is dark themed.
        Utils.setIsDarkModeEnabled(true);

        // When launched from the launcher alias there is no Morphe intent data, so retag it.
        // Without it the base hook treats the launch as unknown and shows a blank screen.
        Intent intent = parentActivity.getIntent();
        if (intent != null && !MORPHE_SETTINGS_INTENT.equals(intent.getDataString())) {
            intent.setData(Uri.parse(MORPHE_SETTINGS_INTENT));
        }

        BaseActivityHook.initialize(new CarlyActivityHook(), parentActivity);
    }

    /**
     * Opens the Morphe settings.
     */
    public static void openSettings(Context context) {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setData(Uri.parse(MORPHE_SETTINGS_INTENT));
            intent.setClassName(context, GOOGLE_API_ACTIVITY_CLASS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "Failed to open Morphe settings", ex);
        }
    }

    /**
     * Injection point.
     * <p>
     * Overrides {@code onBackPressed()} of the injection activity.
     *
     * @return if the original activity back press should be allowed to run.
     */
    @SuppressWarnings("unused")
    public static boolean handleBackPress(Activity activity) {
        return AbstractPreferenceFragment.showRestartDialogIfNeeded(activity);
    }

    @Override
    protected void customizeActivityTheme(Activity activity) {
        // Keep the app's own theme; nothing app specific is required.
    }

    @Override
    protected int getToolbarBackgroundColor() {
        // Matches the dark background used by the app.
        return 0xFF000000;
    }

    @Override
    protected Drawable getNavigationIcon() {
        return CarlyPreferenceFragment.getBackButtonDrawable();
    }

    @Override
    protected View.OnClickListener getNavigationClickListener(Activity activity) {
        return view -> activity.finish();
    }

    @Override
    protected PreferenceFragment createPreferenceFragment() {
        return new CarlyPreferenceFragment();
    }
}
