package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.ui.CustomDialog;

/**
 * Native Morphe confirmation preference that resets a single YouTube add-on feature's
 * settings back to their defaults.
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeAddonPreference extends Preference {

    public YouTubeAddonPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public YouTubeAddonPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public YouTubeAddonPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public YouTubeAddonPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        setSelectable(true);
    }

    @Override
    protected void onClick() {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            CharSequence title = getTitle();
            CharSequence summary = getSummary();
            String dialogTitle = title != null ? title.toString() : "Reset settings";
            String dialogMessage = summary != null
                    ? summary + "?"
                    : "Restore these settings to their defaults?";

            new CustomDialog.Builder(context)
                    .setTitle(dialogTitle)
                    .setMessage(dialogMessage)
                    .setOkButton("Reset", () -> {
                        try {
                            if (YouTubeAddonSettings.resetFeature(getKey())) {
                                AbstractPreferenceFragment.setRestartNeeded();
                            }
                        } catch (Exception ex) {
                            Logger.printException(() -> "YouTubeAddonPreference reset failure", ex);
                        }
                    })
                    .setCancelButton()
                    .show();
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeAddonPreference.onClick failure", ex);
        }
    }
}
