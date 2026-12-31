/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.view.View.MeasureSpec;
import android.widget.ListView;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@SuppressWarnings("deprecation")
public class NewSettingsIndicatorTest {

    private Activity activity;
    private PreferenceScreen lastRoot;

    @Before
    public void setUp() throws Exception {
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, RuntimeEnvironment.getApplication());

        // The indicator keeps its saved state in a static, which outlives a test.
        Field preferences = NewSettingsIndicator.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        ((SharedPreferences) preferences.get(null)).edit().clear().commit();

        activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    /** A root with the keys directly in it, and the keys of the sub screen in a screen with key "sub". */
    private PreferenceScreen openSettings(String[] rootKeys, String... subKeys) {
        PreferenceScreen root = new TestPreferenceFragment().createScreen(activity);
        for (String key : rootKeys) {
            root.addPreference(row(key));
        }

        PreferenceScreen sub = new TestPreferenceFragment().createScreen(activity);
        sub.setKey("sub");
        sub.setTitle("Sub screen");
        root.addPreference(sub);
        for (String key : subKeys) {
            sub.addPreference(row(key));
        }

        NewSettingsIndicator.markNewPreferences(root);
        lastRoot = root;
        return root;
    }

    private Preference row(String key) {
        Preference preference = new Preference(activity);
        preference.setKey(key);
        preference.setTitle("Title " + key);
        return preference;
    }

    private boolean hasDot(String key) {
        return NewIndicatorSpan.isIn(lastRoot.findPreference(key).getTitle());
    }

    private static final class TestPreferenceFragment extends android.preference.PreferenceFragment {
        PreferenceScreen createScreen(Activity activity) {
            activity.getFragmentManager().beginTransaction().add(this, null).commitNow();
            return getPreferenceManager().createPreferenceScreen(activity);
        }
    }

    @Test
    public void nothingIsNewTheFirstTimeTheSettingsOpen() {
        openSettings(new String[]{"a"}, "b");

        assertFalse(hasDot("a"));
        assertFalse(hasDot("b"));
        assertFalse(hasDot("sub"));
    }

    @Test
    public void markAllSeenRemovesEveryDotAndNothingReturnsAfterRestart() {
        openSettings(new String[]{"a"}, "b");
        PreferenceScreen root = openSettings(new String[]{"a", "c"}, "b", "d");
        assertTrue(hasDot("c"));
        assertTrue(hasDot("d"));
        assertTrue(hasDot("sub"));

        NewSettingsIndicator.markAllSeen(root);

        assertFalse(hasDot("c"));
        assertFalse(hasDot("d"));
        assertFalse(hasDot("sub"));

        // Opening the settings again reads the saved state and finds nothing new.
        openSettings(new String[]{"a", "c"}, "b", "d");
        assertFalse(hasDot("c"));
        assertFalse(hasDot("d"));
        assertFalse(hasDot("sub"));
    }

    private static void layoutHome(ListView home) {
        home.measure(MeasureSpec.makeMeasureSpec(1080, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(640, MeasureSpec.EXACTLY));
        home.layout(0, 0, 1080, 640);
    }

    @Test
    public void repeatedShortcutTapsRefreshTheVisibleHomeRowWithoutReopeningSettings() {
        openSettings(new String[]{}, "old");
        PreferenceScreen root = openSettings(new String[]{}, "old", "new");
        ListView home = new ListView(activity);
        root.bind(home);
        NewSettingsIndicator.watchVisiblePreferences(home);
        layoutHome(home);
        TextView title = home.findViewById(android.R.id.title);
        assertTrue(NewIndicatorSpan.isIn(title.getText()));

        NewSettingsIndicator.markAllSeen(root);
        NewSettingsIndicator.markAllSeen(root);
        assertTrue(home.isLayoutRequested());
        layoutHome(home);

        TextView updatedTitle = home.findViewById(android.R.id.title);
        assertFalse(NewIndicatorSpan.isIn(updatedTitle.getText()));
        assertFalse(hasDot("new"));
    }

    @Test
    public void settingAddedAfterMarkAllSeenIsNew() {
        openSettings(new String[]{"a"}, "b");
        PreferenceScreen root = openSettings(new String[]{"a", "c"}, "b");
        NewSettingsIndicator.markAllSeen(root);

        openSettings(new String[]{"a", "c", "e"}, "b", "f");

        assertTrue(hasDot("e"));
        assertTrue(hasDot("f"));
        assertTrue(hasDot("sub"));
        assertFalse(hasDot("c"));
    }
}
