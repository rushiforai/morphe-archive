package app.hushmessenger.extension;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class StoryTrayTest {
    /** The own tile as the stories unit hands it over: your session, your story and your note. */
    static final class OwnTile {
        final Object A00 = "session";
        final Object A01 = "your story";
        final Object A02 = "your note";
    }

    private final OwnTile tile = new OwnTile();

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
    }

    @Test public void offLeavesTheTileWhereItIs() {
        assertSame(tile, StoryTray.ownTile(tile));
        assertTrue(Settings.activeAt.isEmpty());
    }

    @Test public void onTakesTheTileOutOfTheRow() {
        Settings.preferences.edit().putBoolean(StoryTray.KEY, true).commit();
        assertNull(StoryTray.ownTile(tile));
        assertTrue(Settings.activeAt.containsKey(StoryTray.KEY));
        // No tile, as on an account still loading, stays no tile.
        assertNull(StoryTray.ownTile(null));
    }

    @Test public void pauseAndSafeModeGiveTheTileBack() {
        for (String state : new String[] {"paused", "safe"}) {
            Settings.initialize(RuntimeEnvironment.getApplication());
            Settings.preferences.edit().clear().putBoolean(StoryTray.KEY, true)
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
            Settings.activeAt.clear();
            assertSame(state, tile, StoryTray.ownTile(tile));
            assertTrue(state, Settings.activeAt.isEmpty());
        }
    }

    @Test public void theSwitchSitsUnderHideStoriesAndStartsOff() {
        int stories = -1, own = -1;
        for (int i = 0; i < SettingsActivity.CONTROLS.length; i++) {
            if (SettingsActivity.CONTROLS[i][0].equals("stories")) stories = i;
            if (SettingsActivity.CONTROLS[i][0].equals(StoryTray.KEY)) own = i;
        }
        assertEquals(stories + 1, own);
        assertEquals("Hide Create story", SettingsActivity.CONTROLS[own][1]);
        assertEquals("stories_notes", SettingsActivity.CONTROLS[own][3]);
        assertTrue(Settings.installed.contains(StoryTray.KEY));
        assertFalse(Settings.preferences.getBoolean(StoryTray.KEY, false));
    }

    /** #224: Only your own story and note says yes only while it's on, and never while Paused or in safe mode. */
    @Test public void everyoneElsesTilesGoOnlyWhileTheSwitchIsOn() {
        assertFalse(StoryTray.othersHidden());
        assertTrue(Settings.activeAt.isEmpty());
        Settings.preferences.edit().putBoolean(StoryTray.OTHERS_KEY, true).commit();
        assertTrue(StoryTray.othersHidden());
        assertTrue(Settings.activeAt.containsKey(StoryTray.OTHERS_KEY));
        // Your own tile stays: the two switches are separate.
        assertSame(tile, StoryTray.ownTile(tile));
        for (String state : new String[] {"paused", "safe"}) {
            Settings.initialize(RuntimeEnvironment.getApplication());
            Settings.preferences.edit().clear().putBoolean(StoryTray.OTHERS_KEY, true)
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
            assertFalse(state, StoryTray.othersHidden());
        }
    }

    @Test public void onlyYourOwnSitsUnderHideCreateStoryAndStartsOffAsExperimental() {
        int create = -1, others = -1;
        for (int i = 0; i < SettingsActivity.CONTROLS.length; i++) {
            if (SettingsActivity.CONTROLS[i][0].equals(StoryTray.KEY)) create = i;
            if (SettingsActivity.CONTROLS[i][0].equals(StoryTray.OTHERS_KEY)) others = i;
        }
        assertEquals(create + 1, others);
        assertEquals("Only your own story and note", SettingsActivity.CONTROLS[others][1]);
        assertEquals("stories_notes", SettingsActivity.CONTROLS[others][3]);
        assertTrue(Settings.installed.contains(StoryTray.OTHERS_KEY));
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(StoryTray.OTHERS_KEY));
        assertFalse(Settings.preferences.getBoolean(StoryTray.OTHERS_KEY, false));
    }
}
