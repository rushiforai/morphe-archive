package app.morphe.extension.kicktv.maturewarning;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** SKIP 18+ WARNING row in the settings dialog. */
public final class MatureWarningSection implements MorpheSection {

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        SettingsUi.toggle(activity, container,
                "Skip the 18+ warning", "SKIP 18+ WARNING",
                "Mature streams start without the extra confirmation click.",
                MatureWarningPrefs.isAutoAcceptEnabled()
                        ? "On: the warning is accepted automatically."
                        : "Off: the warning is shown as usual.",
                MatureWarningPrefs.isAutoAcceptEnabled(),
                checked -> MatureWarningPrefs.setAutoAcceptEnabled(checked));
    }
}
