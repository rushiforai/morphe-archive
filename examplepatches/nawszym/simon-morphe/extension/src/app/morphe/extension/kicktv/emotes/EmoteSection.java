package app.morphe.extension.kicktv.emotes;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** EMOTES rows in the settings dialog. */
public final class EmoteSection implements MorpheSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        final Handler handler = new Handler(Looper.getMainLooper());
        final SettingsUi.ToggleRow[] statusHolder = new SettingsUi.ToggleRow[1];
        final Runnable refresh = () -> statusHolder[0].setState(EmoteRepository.getSummary());
        final SettingsUi.ChoiceRow[] sizeHolder = new SettingsUi.ChoiceRow[1];
        final View[] reloadHolder = new View[1];

        final SettingsUi.ToggleRow status = SettingsUi.toggle(activity, container,
                "Show custom emotes", "EMOTES",
                "7TV, BTTV, FFZ and KICK image emotes in chat.",
                EmoteRepository.getSummary(), EmotePrefs.isEnabled(), checked -> {
                    EmotePrefs.setEnabled(checked);
                    if (checked) {
                        EmoteRepository.ensureStarted();
                    }
                    if (sizeHolder[0] != null) {
                        sizeHolder[0].setEnabled(checked);
                    }
                    if (reloadHolder[0] != null) {
                        reloadHolder[0].setEnabled(checked);
                        reloadHolder[0].setAlpha(checked ? 1f : 0.45f);
                    }
                });

        statusHolder[0] = status;
        sizeHolder[0] = SettingsUi.choice(activity, container,
                "Emote size", "EMOTES",
                "Bigger image emotes, closer to Twitch TV.",
                sizeValue(), () -> {
                    EmotePrefs.setTwitchSize(!EmotePrefs.isTwitchSize());
                    sizeHolder[0].setValue(sizeValue());
                });

        reloadHolder[0] = SettingsUi.action(activity, container,
                "Reload emotes", "EMOTES",
                "Fetch the latest 7TV, BTTV and FFZ sets.", () -> {
                    statusHolder[0].setState("Reloading emote sets...");
                    EmoteRepository.reload();
                    handler.removeCallbacks(refresh);
                    handler.postDelayed(refresh, 4000);
                });

        boolean enabled = EmotePrefs.isEnabled();
        sizeHolder[0].setEnabled(enabled);
        reloadHolder[0].setEnabled(enabled);
        reloadHolder[0].setAlpha(enabled ? 1f : 0.45f);
    }

    private static String sizeValue() {
        return EmotePrefs.isTwitchSize() ? "Twitch-like" : "Native";
    }
}
