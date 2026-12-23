package app.morphed.extension.twitch.settings;

import android.app.Activity;

import app.morphed.extension.twitch.ui.Behaviour;

/** What Twitch does by itself as it starts and as a stream is opened, each off until switched on. */
public final class BehaviourPage {
    static final SwitchesPage PAGE = new SwitchesPage("Behaviour", new String[][]{
            {PatchSettings.OPEN_FOLLOWING, "Open on Following", "Home opens on the Following tab when the app starts."},
            {PatchSettings.OPEN_FULL_SCREEN, "Open streams in full screen",
                    "A stream you open starts horizontal, in full screen."},
    });

    private BehaviourPage() {
    }

    public static void show(Activity activity) {
        PAGE.show(activity, null);
    }

    static String summary() {
        return PAGE.summary(Behaviour.problem());
    }
}
