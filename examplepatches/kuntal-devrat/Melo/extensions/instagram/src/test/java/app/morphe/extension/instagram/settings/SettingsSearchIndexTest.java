package app.morphe.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.settings.preference.widgets.ButtonPref;
import app.morphe.extension.instagram.settings.preference.widgets.CategoryPref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class SettingsSearchIndexTest {
    public static class Host extends PreferenceActivity {}

    private Host host;
    private Context context;

    @Before
    public void setUp() {
        host = Robolectric.buildActivity(Host.class).create().get();
        context = host;
        Utils.setContext(host.getApplicationContext());
        host.getPreferenceManager().setSharedPreferencesName(Constants.PIKO_SETTINGS);
    }

    @Test
    public void createIndexesCategoriesNestedInsidePreferenceCategories() {
        PreferenceScreen root = host.getPreferenceManager().createPreferenceScreen(host);
        PreferenceCategory section = new CategoryPref(context);
        section.setTitle("Appearance");
        root.addPreference(section);

        ButtonPref appearanceBtn = new ButtonPref(context);
        appearanceBtn.setKey(Constants.PIKO_FRAGMENT_APPEARANCE);
        appearanceBtn.setTitle("Appearance");
        section.addPreference(appearanceBtn);

        SettingsSearchIndex index = SettingsSearchIndex.create(root, fragmentName -> {
            if (!Constants.PIKO_FRAGMENT_APPEARANCE.equals(fragmentName)) return null;
            PreferenceScreen child = host.getPreferenceManager().createPreferenceScreen(host);
            android.preference.SwitchPreference glassPref = new android.preference.SwitchPreference(context);
            glassPref.setKey("glass_navigation_bar");
            glassPref.setTitle("Liquid Glass bar");
            glassPref.setSummary("Adds frosted glass to the bottom navigation bar");
            child.addPreference(glassPref);
            return child;
        });

        List<SettingsSearchIndex.Result> matches = index.search("Liquid Glass");
        assertFalse(matches.isEmpty());
        assertEquals("glass_navigation_bar", matches.get(0).preferenceKey);
        assertEquals(Constants.PIKO_FRAGMENT_APPEARANCE, matches.get(0).fragmentName);
    }
}
