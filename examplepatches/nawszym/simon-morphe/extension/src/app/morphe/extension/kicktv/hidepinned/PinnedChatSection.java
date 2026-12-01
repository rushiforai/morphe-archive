package app.morphe.extension.kicktv.hidepinned;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** HIDE PINNED row in the settings dialog. */
public final class PinnedChatSection implements MorpheSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        SettingsUi.toggle(activity, container,
                "Hide the pinned message", "HIDE PINNED",
                "Removes the pinned card and its ad banner from chat.",
                PinnedChatPrefs.isHidePinnedEnabled()
                        ? "On: the pinned card is hidden."
                        : "Off: the pinned card is shown.",
                PinnedChatPrefs.isHidePinnedEnabled(),
                checked -> PinnedChatPrefs.setHidePinnedEnabled(checked));
    }
}
