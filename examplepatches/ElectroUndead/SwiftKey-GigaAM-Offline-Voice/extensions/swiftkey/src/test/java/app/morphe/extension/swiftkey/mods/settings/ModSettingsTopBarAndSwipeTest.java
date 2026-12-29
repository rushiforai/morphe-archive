package app.morphe.extension.swiftkey.mods.settings;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ModSettingsTopBarAndSwipeTest {

    private SharedPreferences prefs;

    @Before
    public void setUp() {
        prefs = ModSettings.preferences(RuntimeEnvironment.getApplication());
        resetAllTestedPrefs();
    }

    @After
    public void tearDown() {
        resetAllTestedPrefs();
    }

    private void resetAllTestedPrefs() {
        ModSettings.resetTopBarSizing(prefs);
        prefs.edit()
                .putInt(ModSettings.SPACE_SWIPE_THRESHOLD, ModSettings.SPACE_SWIPE_THRESHOLD_DEFAULT)
                .putBoolean(ModSettings.SPACE_SWIPE_ANGLE_LOCK, ModSettings.SPACE_SWIPE_ANGLE_LOCK_DEFAULT)
                .apply();
    }

    @Test
    public void candidateStripHeightScalePersistsAndClamps() {
        assertEquals(1.0f, ModSettings.candidateStripHeightScale(), 0.001f);

        prefs.edit().putInt(ModSettings.CANDIDATE_STRIP_HEIGHT, 130).apply();
        assertEquals(1.3f, ModSettings.candidateStripHeightScale(), 0.001f);

        prefs.edit().putInt(ModSettings.CANDIDATE_STRIP_HEIGHT, 10).apply();
        assertEquals(0.6f, ModSettings.candidateStripHeightScale(), 0.001f);

        prefs.edit().putInt(ModSettings.CANDIDATE_STRIP_HEIGHT, 300).apply();
        assertEquals(1.6f, ModSettings.candidateStripHeightScale(), 0.001f);
    }

    @Test
    public void candidateFontSizeScalePersistsAndClamps() {
        assertEquals(1.0f, ModSettings.candidateFontSizeScale(), 0.001f);

        prefs.edit().putInt(ModSettings.CANDIDATE_FONT_SIZE, 125).apply();
        assertEquals(1.25f, ModSettings.candidateFontSizeScale(), 0.001f);

        prefs.edit().putInt(ModSettings.CANDIDATE_FONT_SIZE, 20).apply();
        assertEquals(0.7f, ModSettings.candidateFontSizeScale(), 0.001f);

        prefs.edit().putInt(ModSettings.CANDIDATE_FONT_SIZE, 250).apply();
        assertEquals(1.5f, ModSettings.candidateFontSizeScale(), 0.001f);
    }

    @Test
    public void toolbarHeightScalePersistsAndClamps() {
        assertEquals(1.0f, ModSettings.toolbarHeightScale(), 0.001f);

        prefs.edit().putInt(ModSettings.TOOLBAR_HEIGHT, 85).apply();
        assertEquals(0.85f, ModSettings.toolbarHeightScale(), 0.001f);

        prefs.edit().putInt(ModSettings.TOOLBAR_HEIGHT, 0).apply();
        assertEquals(0.6f, ModSettings.toolbarHeightScale(), 0.001f);

        prefs.edit().putInt(ModSettings.TOOLBAR_HEIGHT, 220).apply();
        assertEquals(1.6f, ModSettings.toolbarHeightScale(), 0.001f);
    }

    @Test
    public void toolbarIconSizeScalePersistsAndClamps() {
        assertEquals(1.0f, ModSettings.toolbarIconSizeScale(), 0.001f);

        prefs.edit().putInt(ModSettings.TOOLBAR_ICON_SIZE, 115).apply();
        assertEquals(1.15f, ModSettings.toolbarIconSizeScale(), 0.001f);

        prefs.edit().putInt(ModSettings.TOOLBAR_ICON_SIZE, 15).apply();
        assertEquals(0.6f, ModSettings.toolbarIconSizeScale(), 0.001f);

        prefs.edit().putInt(ModSettings.TOOLBAR_ICON_SIZE, 200).apply();
        assertEquals(1.5f, ModSettings.toolbarIconSizeScale(), 0.001f);
    }

    @Test
    public void spaceSwipeThresholdPercentPersistsAndClamps() {
        assertEquals(ModSettings.SPACE_SWIPE_THRESHOLD_DEFAULT, ModSettings.spaceSwipeThresholdPercent());

        prefs.edit().putInt(ModSettings.SPACE_SWIPE_THRESHOLD, 40).apply();
        assertEquals(40, ModSettings.spaceSwipeThresholdPercent());

        prefs.edit().putInt(ModSettings.SPACE_SWIPE_THRESHOLD, 1).apply();
        assertEquals(10, ModSettings.spaceSwipeThresholdPercent());

        prefs.edit().putInt(ModSettings.SPACE_SWIPE_THRESHOLD, 95).apply();
        assertEquals(60, ModSettings.spaceSwipeThresholdPercent());
    }

    @Test
    public void spaceSwipeAngleLockAndShowCandidateStripPersist() {
        assertFalse(ModSettings.spaceSwipeAngleLock());
        assertTrue(ModSettings.showCandidateStrip());

        prefs.edit()
                .putBoolean(ModSettings.SPACE_SWIPE_ANGLE_LOCK, true)
                .putBoolean(ModSettings.SHOW_CANDIDATE_STRIP, false)
                .apply();

        assertTrue(ModSettings.spaceSwipeAngleLock());
        assertFalse(ModSettings.showCandidateStrip());

        prefs.edit()
                .putBoolean(ModSettings.SPACE_SWIPE_ANGLE_LOCK, false)
                .putBoolean(ModSettings.SHOW_CANDIDATE_STRIP, true)
                .apply();

        assertFalse(ModSettings.spaceSwipeAngleLock());
        assertTrue(ModSettings.showCandidateStrip());
    }

    @Test
    public void resetTopBarSizingRestoresDefaults() {
        prefs.edit()
                .putBoolean(ModSettings.SHOW_CANDIDATE_STRIP, false)
                .putInt(ModSettings.CANDIDATE_STRIP_HEIGHT, 140)
                .putInt(ModSettings.CANDIDATE_FONT_SIZE, 120)
                .putInt(ModSettings.TOOLBAR_HEIGHT, 80)
                .putInt(ModSettings.TOOLBAR_ICON_SIZE, 130)
                .apply();

        assertFalse(ModSettings.showCandidateStrip());
        assertTrue(ModSettings.hasTopBarScaling());

        ModSettings.resetTopBarSizing(prefs);

        assertTrue(ModSettings.showCandidateStrip());
        assertFalse(ModSettings.hasTopBarScaling());
        assertEquals(1.0f, ModSettings.candidateStripHeightScale(), 0.001f);
        assertEquals(1.0f, ModSettings.candidateFontSizeScale(), 0.001f);
        assertEquals(1.0f, ModSettings.toolbarHeightScale(), 0.001f);
        assertEquals(1.0f, ModSettings.toolbarIconSizeScale(), 0.001f);
    }
}
