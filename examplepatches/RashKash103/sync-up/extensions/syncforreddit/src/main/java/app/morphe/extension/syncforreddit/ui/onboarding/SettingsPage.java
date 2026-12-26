package app.morphe.extension.syncforreddit.ui.onboarding;

import android.view.ViewGroup;

import androidx.preference.Preference;
import androidx.preference.TwoStatePreference;

import com.laurencedawson.reddit_sync.singleton.SettingsSingleton;
import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.AbstractOnboardingViewHolder;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Sync's own *Settings* page, standing in for it. Sync's held the new style of flair, the new
 * style of awards, and Crashlytics, which reports crashes to a project of the original
 * developer's that nobody reads any more. This holds the first two, wired exactly as Sync wires
 * them, and then a few of Sync Up's switches that are commonly changed, under a heading of their
 * own. The rows are copied from their own screens as the app is patched, so they write the same
 * settings and only those in the build are offered.
 *
 * @noinspection unused
 */
public class SettingsPage extends AbstractOnboardingViewHolder {
    static final String XML = "sync_up_onboarding_settings";

    public SettingsPage(ViewGroup parent) {
        super(parent);
    }

    static boolean available() {
        return ResourceUtils.getIdentifier(ResourceType.XML, XML) != 0;
    }

    @Override
    public int getIconRes() {
        return Pages.icon(itemView.getContext(), "outline_settings_24");
    }

    @Override
    public String getTitle() {
        return "Settings";
    }

    @Override
    public String getDescription() {
        return "Sync has more than the average number of settings but here are a final few to "
                + "check before starting.";
    }

    @Override
    protected void setup() {
        Embedded.screen(itemView, new SettingsScreen());
    }

    /** The rows themselves. Its own class, since a fragment is rebuilt from its class name. */
    public static class SettingsScreen extends pa.d {
        @Override
        public void C3(android.os.Bundle state, String rootKey) {
            t3(ResourceUtils.getIdentifier(ResourceType.XML, XML));
            super.C3(state, rootKey);
            try {
                SettingsSingleton.Settings now = SettingsSingleton.x();
                wire("onboarding_flair", now.flairModern, "flair");
                wire("onboarding_awards", now.awardsModern, "awards");
            } catch (Throwable ex) {
                Logger.printInfo(() -> "onboarding: could not wire Sync's rows: " + ex);
            }
        }

        /**
         * As Sync's own page does: the row starts at the setting, and turning it on asks for the
         * new style and turning it off for the minimal one.
         */
        private void wire(String key, boolean modern, String what) {
            Preference row = y(key);
            if (!(row instanceof TwoStatePreference)) {
                return;
            }
            TwoStatePreference toggle = (TwoStatePreference) row;
            toggle.P0(modern);
            toggle.A0(tapped -> {
                boolean on = toggle.O0();
                SettingsSingleton.Settings settings = SettingsSingleton.x();
                if (what.equals("flair")) {
                    settings.flairModern = on;
                    settings.flairMinimal = !on;
                    settings.flairNone = false;
                } else {
                    settings.awardsModern = on;
                    settings.awardsMinimal = !on;
                    settings.awardsNone = false;
                }
                SettingsSingleton store = SettingsSingleton.d();
                store.y(what + "_modern", on);
                store.y(what + "_minimal", !on);
                store.y(what + "_none", false);
                return false;
            });
        }
    }
}
