package app.morphe.extension.kicktv.stoponminimize;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** STOP ON MINIMIZE row in the settings dialog. */
public final class StopOnMinimizeSection implements MorpheSection {

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        SettingsUi.toggle(activity, container,
                "Stop playback on minimize", "STOP ON MINIMIZE",
                "Audio and video stop when you leave the app.",
                StopOnMinimizePrefs.isStopOnMinimizeEnabled()
                        ? "On: playback stops in the background."
                        : "Off: playback keeps running in the background.",
                StopOnMinimizePrefs.isStopOnMinimizeEnabled(),
                checked -> StopOnMinimizePrefs.setStopOnMinimizeEnabled(checked));
    }
}
