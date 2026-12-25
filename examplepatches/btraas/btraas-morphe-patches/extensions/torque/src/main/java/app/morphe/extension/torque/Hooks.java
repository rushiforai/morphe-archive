package app.morphe.extension.torque;

import android.app.Activity;

/** Entry point that the patches call when the main screen is created. */
@SuppressWarnings("unused")
public final class Hooks {
    private Hooks() {
    }

    /** Injection point. Called by the main screen after super.onCreate(). */
    public static void onMainCreated(Activity activity) {
        DefaultLayout.onMainCreated(activity);
        if (TargetSdkPatch.isPatchIncluded()) TargetSdkPatch.onMainCreated(activity);
        Network.onMainCreated(activity);
        if (UploadSettingsPatch.isPatchIncluded()) UploadSettingsPatch.register(activity.getApplication());
    }
}
