package app.morphe.extension.instagram.patches.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35}, manifest = Config.NONE)
public class ReelSeekBarTest {
    private boolean previousStatus;

    private enum FakeMediaType {
        VIDEO,
        PHOTO_WITH_MUSIC,
        CAROUSEL_WITH_MUSIC
    }

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        previousStatus = SettingsStatus.reelSeekBar;
        SettingsStatus.reelSeekBar = true;
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, false);
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR_THUMB.key, false);
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR_PHOTOS.key, false);
    }

    @After
    public void tearDown() {
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, false);
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR_THUMB.key, false);
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR_PHOTOS.key, false);
        SettingsStatus.reelSeekBar = previousStatus;
    }

    @Test
    public void defaultsOffPreservingStockThresholds() {
        assertFalse(Settings.REEL_SEEK_BAR.defaultValue);
        assertEquals(15L, ReelSeekBar.minSeconds(15L));
        assertTrue(ReelSeekBar.lazy(1));
        assertFalse(ReelSeekBar.lazy(0));
        assertFalse(ReelSeekBar.forgetSeekTarget());
    }

    @Test
    public void enabledForcesOneSecondThresholdNonLazyAndForgetSeekTarget() {
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, true);
        assertEquals(1L, ReelSeekBar.minSeconds(15L));
        assertEquals(0L, ReelSeekBar.minSeconds(0L));
        assertFalse(ReelSeekBar.lazy(1));
        assertTrue(ReelSeekBar.forgetSeekTarget());
    }

    @Test
    public void photoWithMusicHooksOnlyAffectPhotoAndCarouselTypes() {
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR.key, true);
        SharedPref.setBooleanPref(Settings.REEL_SEEK_BAR_PHOTOS.key, true);

        assertTrue(ReelSeekBar.photoReel(0, FakeMediaType.PHOTO_WITH_MUSIC, "r1"));
        assertTrue(ReelSeekBar.photoReel(0, FakeMediaType.CAROUSEL_WITH_MUSIC, "r2"));
        assertFalse(ReelSeekBar.photoReel(0, FakeMediaType.VIDEO, "r3"));

        assertFalse(ReelSeekBar.photoTouchOnly(1, FakeMediaType.PHOTO_WITH_MUSIC, "r1"));
        assertTrue(ReelSeekBar.photoTouchOnly(1, FakeMediaType.VIDEO, "r3"));
    }

    @Test
    public void formatsTimestampsCleanly() {
        assertEquals("0:10 / 0:55", ReelTimeLabel.text(10_000, 55_000));
        assertEquals("1:05:00 / 1:10:00", ReelTimeLabel.text(3_900_000, 4_200_000));
    }
}
