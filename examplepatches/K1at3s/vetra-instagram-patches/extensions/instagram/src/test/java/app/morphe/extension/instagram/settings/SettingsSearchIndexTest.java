package app.morphe.extension.instagram.settings;

import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.settings.preference.widgets.ButtonPref;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SettingsSearchIndexTest {
    public static class Host extends PreferenceActivity {
    }

    @Test
    public void findsPreferencesInsideGroupedHomeCategories() {
        try (var controller = Robolectric.buildActivity(Host.class).setup()) {
            Host host = controller.get();
            PreferenceScreen home = host.getPreferenceManager().createPreferenceScreen(host);
            PreferenceCategory instagram = new PreferenceCategory(host);
            instagram.setTitle("Instagram");
            home.addPreference(instagram);

            ButtonPref reels = new ButtonPref(host);
            reels.setTitle("Reels");
            reels.setKey(Constants.PIKO_FRAGMENT_REELS);
            instagram.addPreference(reels);

            PreferenceScreen reelsScreen = host.getPreferenceManager().createPreferenceScreen(host);
            Preference exactTime = new Preference(host);
            exactTime.setTitle("Reels'in tam saatini göster");
            exactTime.setKey("vetra_show_reel_post_time");
            reelsScreen.addPreference(exactTime);

            SettingsSearchIndex index = SettingsSearchIndex.create(home,
                    key -> Constants.PIKO_FRAGMENT_REELS.equals(key) ? reelsScreen : null);
            assertEquals(1, index.search("tam saatini").size());
        }
    }
}
