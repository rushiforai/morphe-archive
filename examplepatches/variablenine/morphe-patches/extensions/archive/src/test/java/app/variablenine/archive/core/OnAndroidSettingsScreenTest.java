package app.variablenine.archive.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.variablenine.archive.core.Switches.Switch;

/**
 * The switches on a settings screen made of Android's preference classes, as the one of
 * the Morphe patches is, on the simulated Android. What that screen looks like with
 * these rows in it, only a phone can show.
 */
@SuppressWarnings("deprecation")
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidSettingsScreenTest {

    /** Stands in for the fragment of Morphe's screen: it builds its entries, then hands itself over. */
    public static final class Screen extends PreferenceFragment {
        static boolean pages;

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            Context context = getActivity();
            PreferenceScreen root = getPreferenceManager().createPreferenceScreen(context);
            setPreferenceScreen(root);
            Preference about = new Preference(context);
            about.setTitle("About");
            root.addPreference(about);
            if (pages) {
                PreferenceScreen page = getPreferenceManager().createPreferenceScreen(context);
                page.setKey("morphe_comments_screen");
                page.setTitle("Comments");
                root.addPreference(page);
            } else {
                PreferenceCategory heading = new PreferenceCategory(context);
                heading.setTitle("Comments");
                root.addPreference(heading);
            }
            SettingsScreen.add(this);
        }
    }

    @Before
    public void setUp() {
        Switches.forget();
        Switches.attach(RuntimeEnvironment.getApplication());
        for (Switch which : Switch.values()) Switches.set(which, true);
        FeaturesTesting.applied(true, true, true);
        FeaturesTesting.preview(true);
    }

    @After
    public void tearDown() {
        for (Switch which : Switch.values()) Switches.set(which, true);
        Switches.forget();
        FeaturesTesting.restore();
    }

    private static Screen open(boolean pages) {
        Screen.pages = pages;
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Screen screen = new Screen();
        activity.getFragmentManager().beginTransaction().add(screen, "settings").commitNow();
        return screen;
    }

    /** The titles in a group, a heading with what stands under it in brackets. */
    private static List<String> titles(PreferenceGroup group) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            out.add(row instanceof PreferenceGroup ? row.getTitle() + " " + titles((PreferenceGroup) row)
                    : String.valueOf(row.getTitle()));
        }
        return out;
    }

    private static SwitchPreference row(Screen screen, Switch which) {
        return (SwitchPreference) screen.getPreferenceScreen().findPreference(SettingsScreen.KEY + which.key);
    }

    @Test
    public void aScreenOfPagesGetsAPageWithAHeadingForEachPatch() {
        Screen screen = open(true);
        PreferenceScreen root = screen.getPreferenceScreen();
        assertEquals(3, root.getPreferenceCount());
        Preference page = root.getPreference(2);
        assertTrue(page instanceof PreferenceScreen);
        assertEquals("Archive and preview", page.getTitle());
        assertEquals("Profile archive, Thread archive, Subreddit archive, Markdown preview", page.getSummary());
        assertEquals(Arrays.asList(
                "Profile archive [Fill profiles, Sign on a hiding profile]",
                "Thread archive [Removed and deleted comments, Removed comments nobody answered, "
                        + "Removed and deleted posts, "
                        + "Earlier text of what was edited, Deleted and suspended accounts]",
                "Subreddit archive [Gone posts in New, \"Removed\" in the sort menu]",
                "Markdown preview [Markdown while writing a comment]",
                "Everywhere [Signs in lists, Messages]"), titles((PreferenceGroup) page));
        // Every switch there is has a row, and every row is on and says what it does.
        for (Switch which : Switch.values()) {
            SwitchPreference row = row(screen, which);
            assertNotNull(which.name(), row);
            assertTrue(which.name(), row.isChecked());
            assertTrue(which.name(), row.getSummary().length() > 20);
            // The screen's own file is Morphe's. Nothing of ours is written into it.
            assertFalse(which.name(), row.isPersistent());
        }
    }

    @Test
    public void aScreenThatIsOneLongListGetsEverythingUnderOneHeading() {
        Screen screen = open(false);
        PreferenceScreen root = screen.getPreferenceScreen();
        assertEquals(3, root.getPreferenceCount());
        Preference heading = root.getPreference(2);
        assertTrue(heading instanceof PreferenceCategory);
        assertEquals("Archive and preview", heading.getTitle());
        assertEquals(Switch.values().length, ((PreferenceGroup) heading).getPreferenceCount());
        for (int i = 0; i < ((PreferenceGroup) heading).getPreferenceCount(); i++) {
            assertTrue(((PreferenceGroup) heading).getPreference(i) instanceof SwitchPreference);
        }
    }

    @Test
    public void onlyWhatWasPatchedInHasASwitch() {
        FeaturesTesting.applied(false, true, false);
        FeaturesTesting.preview(false);
        Screen screen = open(true);
        Preference page = screen.getPreferenceScreen().getPreference(2);
        assertEquals("Archive", page.getTitle());
        assertEquals("Thread archive", page.getSummary());
        assertEquals(Arrays.asList(
                "Thread archive [Removed and deleted comments, Removed comments nobody answered, "
                        + "Removed and deleted posts, "
                        + "Earlier text of what was edited, Deleted and suspended accounts]",
                "Everywhere [Messages]"), titles((PreferenceGroup) page));
        assertNull(row(screen, Switch.PROFILE));
        assertNull(row(screen, Switch.ROW_SIGNS));
        assertNull(row(screen, Switch.PREVIEW));

        // The preview alone: a page by its name, and nothing about an archive on it.
        FeaturesTesting.applied(false, false, false);
        FeaturesTesting.preview(true);
        page = open(true).getPreferenceScreen().getPreference(2);
        assertEquals("Markdown preview", page.getTitle());
        assertEquals("Markdown preview", page.getSummary());
        assertEquals(Arrays.asList("Markdown preview [Markdown while writing a comment]"),
                titles((PreferenceGroup) page));
        FeaturesTesting.preview(false);

        // And in an app none of the patches was applied to, the screen stays as it was.
        FeaturesTesting.applied(false, false, false);
        assertEquals(2, open(true).getPreferenceScreen().getPreferenceCount());
    }

    @Test
    public void aRowThatIsSwitchedSwitchesWhatItStandsForAndIsRememberedTheNextTime() {
        Screen screen = open(true);
        SwitchPreference row = row(screen, Switch.COMMENTS);
        // What the screen does when somebody taps the row.
        assertTrue(row.getOnPreferenceChangeListener().onPreferenceChange(row, Boolean.FALSE));
        assertFalse(Switches.on(Switch.COMMENTS));
        assertTrue(Switches.on(Switch.POST_TEXT));

        // The app is started again: the file is read anew.
        Switches.forget();
        Switches.attach(RuntimeEnvironment.getApplication());
        assertFalse(Switches.on(Switch.COMMENTS));
        // And the screen shows it as it is.
        Screen again = open(true);
        assertFalse(row(again, Switch.COMMENTS).isChecked());
        assertTrue(row(again, Switch.POST_TEXT).isChecked());

        SwitchPreference back = row(again, Switch.COMMENTS);
        back.getOnPreferenceChangeListener().onPreferenceChange(back, Boolean.TRUE);
        assertTrue(Switches.on(Switch.COMMENTS));
    }

    @Test
    public void handedOverTwiceOrHandedSomethingElseNothingIsAddedAndNothingBreaks() {
        Screen screen = open(true);
        SettingsScreen.add(screen);
        assertEquals(3, screen.getPreferenceScreen().getPreferenceCount());
        SettingsScreen.add(null);
        SettingsScreen.add("not a screen");
        SettingsScreen.add(new PreferenceFragment() {
        });
    }

    @Test
    public void everythingIsOnWhereNothingWasEverSwitchedAndWhereNothingCanBeRead() {
        Switches.forget();
        for (Switch which : Switch.values()) assertTrue(which.name(), Switches.on(which));
        assertTrue(Switches.any(Switch.COMMENTS, Switch.EDITS));
        // Switched without an app to save it in: it holds for as long as this runs.
        Switches.set(Switch.EDITS, false);
        assertFalse(Switches.on(Switch.EDITS));
        assertFalse(Switches.any(Switch.EDITS));
        assertTrue(Switches.any(Switch.EDITS, Switch.NAMES));
    }

    @Test
    public void everySwitchIsSavedUnderANameOfItsOwn() {
        List<String> keys = new ArrayList<>();
        for (Switch which : Switch.values()) {
            assertFalse(which.name(), keys.contains(which.key));
            keys.add(which.key);
        }
        // More than 32 would not fit the one number they are kept in.
        assertTrue(keys.size() <= 32);
    }
}
