package app.jellyfinsta.extension.instagram.patches.mobileconfig;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.Map;

import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class OverrideMobileConfigBooleanFlagPatchTest {
    private boolean originalSeekbarStatus;

    @Before
    public void setUp() {
        originalSeekbarStatus = SettingsStatus.forceVideoSeekbar;
        SettingsStatus.forceVideoSeekbar = false;
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @org.junit.After
    public void tearDown() {
        SettingsStatus.forceVideoSeekbar = originalSeekbarStatus;
    }

    @Test
    public void extracts12BitAnd16BitFlagIds() {
        long legacySpec = (20L << 16); // bit 62 = 0 -> 12-bit mask
        assertEquals(20L, OverrideMobileConfigBooleanFlagPatch.getMobileConfigFlagId(legacySpec));

        long wideSpec = (1L << 62) | (0x1234L << 16); // bit 62 = 1 -> 16-bit mask
        assertEquals(0x1234L, OverrideMobileConfigBooleanFlagPatch.getMobileConfigFlagId(wideSpec));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void overridesRegisteredFlagsAndLeavesOthersNull() throws Exception {
        Field field = OverrideMobileConfigBooleanFlagPatch.class.getDeclaredField("OVERRIDES");
        field.setAccessible(true);
        Map<String, Boolean> map = (Map<String, Boolean>) field.get(null);
        map.put("58467::20", false);
        map.put("99999::1", true);

        long threadsSpec = (20L << 16);
        assertFalse(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(threadsSpec, 58467));
        assertTrue(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(1L << 16, 99999));
        assertNull(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(9L << 16, 71567));
    }

    @Test
    public void conditionalSeekbarFlagsFollowSettingState() {
        long durationCheckSpec = (1L << 16); // 82799::1 enable_scrubber_based_on_video_duration
        long segmentedSpec = (10L << 16);    // 129047::10 enable_segmented_scrubber

        // Without patch active -> no override
        assertNull(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(durationCheckSpec, 82799));
        assertNull(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(segmentedSpec, 129047));

        SettingsStatus.forceVideoSeekbar();
        app.jellyfinsta.extension.instagram.settings.SharedPref.setBooleanPref(
                app.jellyfinsta.extension.instagram.settings.Settings.FORCE_VIDEO_SEEKBAR.key,
                true
        );
        assertTrue(Pref.forceVideoSeekbar());
        assertFalse(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(durationCheckSpec, 82799));
        assertTrue(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(segmentedSpec, 129047));
        // Disable playback/buffering enabled-gating so SeekBar.setEnabled(false) is never called
        // on unready Reels, and leave the buffering fallback wrapper unoverridden.
        assertFalse(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(6L << 16, 82799));
        assertFalse(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(7L << 16, 82799));
        assertNull(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(15L << 16, 103692));

        // Toggling off in settings disables overrides cleanly
        app.jellyfinsta.extension.instagram.settings.SharedPref.setBooleanPref(
                app.jellyfinsta.extension.instagram.settings.Settings.FORCE_VIDEO_SEEKBAR.key,
                false
        );
        assertNull(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(durationCheckSpec, 82799));
    }
}
