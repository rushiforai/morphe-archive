package app.morphe.extension.instagram.patches.uploadQuality;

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
@Config(sdk = {35}, manifest = Config.NONE)
public class UploadQualityTest {
    private enum ShareType {
        FEED,
        STORY,
        QUICKSNAP,
        CLIPS,
        STORY_AND_DIRECT_STORY_SHARE
    }

    private static boolean fourK(int width, int height, int fps) {
        return width <= 2160 && height <= 3840 && fps <= 120;
    }

    private static boolean emulator(int width, int height, int fps) {
        if (width > 2048 || height > 2048) return false;
        long blocks = (long) ((width + 15) / 16) * ((height + 15) / 16);
        return fps <= 0 || blocks * fps <= 245_760;
    }

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SettingsStatus.uploadFullQuality = true;
        resetPrefs();
        UploadQuality.resetForTests();
    }

    @After
    public void tearDown() {
        resetPrefs();
        SettingsStatus.uploadFullQuality = false;
        UploadQuality.resetForTests();
    }

    private static void resetPrefs() {
        SharedPref.setBooleanPref(Settings.UPLOAD_STORIES_AT_FULL_QUALITY.key, false);
        SharedPref.setStringPref(Settings.UPLOAD_QUALITY_APPLIES_TO.key, "stories");
        SharedPref.setStringPref(Settings.UPLOAD_VIDEO_BITRATE.key, "0");
        SharedPref.setStringPref(Settings.UPLOAD_VIDEO_RESOLUTION.key, "0");
        SharedPref.setStringPref(Settings.UPLOAD_FRAME_RATE.key, "0");
        SharedPref.setStringPref(Settings.UPLOAD_PHOTO_QUALITY.key, "0");
        SharedPref.setStringPref(Settings.UPLOAD_PHOTO_SIZE.key, "0");
        SharedPref.setBooleanPref(Settings.INSTANTS_FULL_QUALITY.key, false);
        SharedPref.setStringPref(Settings.INSTANTS_TRANSCODE_BITRATE.key, "6");
        SharedPref.setStringPref(Settings.INSTANTS_TRANSCODE_FRAME_RATE.key, "30");
    }

    @Test
    public void defaultsFailOpenToInstagram() {
        for (ShareType type : ShareType.values()) {
            assertFalse(type.name(), UploadQuality.fullQuality(type));
            assertEquals(9_000_000, UploadQuality.bitrate(type, 9_000_000));
            assertEquals(1080, UploadQuality.resolution(type, 1080));
            assertEquals(30, UploadQuality.frameRate(type, 30));
        }
        assertEquals(84, UploadQuality.photoQuality(84));
        assertEquals(0, UploadQuality.photoTier(3072, 0));
        assertEquals(6_000_000, UploadQuality.instantsTranscodeBitrate());
        assertEquals(30, UploadQuality.instantsTranscodeFrameRate(1080, 1920));
    }

    @Test
    public void storiesToggleCoversStoryOnlyUnlessScopeIsAll() {
        SharedPref.setBooleanPref(Settings.UPLOAD_STORIES_AT_FULL_QUALITY.key, true);
        assertTrue(UploadQuality.fullQuality(ShareType.STORY));
        assertFalse(UploadQuality.fullQuality(ShareType.QUICKSNAP));
        assertFalse(UploadQuality.fullQuality(ShareType.FEED));
        assertFalse(UploadQuality.fullQuality(ShareType.CLIPS));

        SharedPref.setStringPref(Settings.UPLOAD_QUALITY_APPLIES_TO.key, "all");
        for (ShareType type : ShareType.values()) {
            assertTrue(type.name(), UploadQuality.fullQuality(type));
        }
        assertFalse(UploadQuality.fullQuality(null));
        assertFalse(UploadQuality.fullQuality("STORY"));
    }

    @Test
    public void instantsToggleCoversQuicksnapIndependently() {
        SharedPref.setBooleanPref(Settings.INSTANTS_FULL_QUALITY.key, true);
        SharedPref.setStringPref(Settings.UPLOAD_VIDEO_BITRATE.key, "25");
        SharedPref.setStringPref(Settings.UPLOAD_PHOTO_QUALITY.key, "100");
        SharedPref.setStringPref(Settings.UPLOAD_PHOTO_SIZE.key, "4096");

        assertTrue(UploadQuality.fullQuality(ShareType.QUICKSNAP));
        assertFalse(UploadQuality.fullQuality(ShareType.STORY));
        assertFalse(UploadQuality.fullQuality(ShareType.FEED));
        assertEquals(25_000_000, UploadQuality.bitrate(ShareType.QUICKSNAP, 9_000_000));
        assertEquals(4_000_000, UploadQuality.bitrate(ShareType.FEED, 4_000_000));
        assertEquals(100, UploadQuality.photoQuality(84));
        assertEquals(1, UploadQuality.photoTier(3072, 0));
        assertEquals(1, UploadQuality.photoTier(4096, 0));
        assertEquals(0, UploadQuality.photoTier(8192, 0));
    }

    @Test
    public void resolutionAndUploadSizeRespectEncoderLimits() {
        UploadQuality.encoderForTests(UploadQualityTest::fourK);
        SharedPref.setBooleanPref(Settings.UPLOAD_STORIES_AT_FULL_QUALITY.key, true);
        SharedPref.setStringPref(Settings.UPLOAD_VIDEO_RESOLUTION.key, "2160");

        assertEquals(1440, UploadQuality.resolution(ShareType.STORY, 1080));
        assertEquals(2160, UploadQuality.renderWidth(1440, 2160));
        assertEquals(2160, UploadQuality.uploadSize(ShareType.STORY, 1080, 1));
        assertEquals(3840, UploadQuality.uploadSize(ShareType.STORY, 1920, 0));

        UploadQuality.encoderForTests(UploadQualityTest::emulator);
        assertEquals(1080, UploadQuality.resolution(ShareType.STORY, 1080));
        assertEquals(1080, UploadQuality.renderWidth(1440, 2160));
        assertEquals(1080, UploadQuality.uploadSize(ShareType.STORY, 1080, 1));
    }

    @Test
    public void resolutionAndRenderWidthPreserveOriginalOnFallback() {
        SharedPref.setBooleanPref(Settings.UPLOAD_STORIES_AT_FULL_QUALITY.key, true);
        SharedPref.setStringPref(Settings.UPLOAD_VIDEO_RESOLUTION.key, "2160");

        // Null encoder leaves Instagram's original width untouched.
        UploadQuality.encoderForTests(null);
        assertEquals(1080, UploadQuality.resolution(ShareType.STORY, 1080));
        assertEquals(1080, UploadQuality.renderWidth(1080, 2160));

        // Encoder rejecting 1440p does not ask Instagram's width step for 1440p.
        UploadQuality.encoderForTests(UploadQualityTest::emulator);
        assertEquals(1080, UploadQuality.resolution(ShareType.STORY, 1080));
        assertEquals(1080, UploadQuality.renderWidth(1440, 2160));

        // Encoder rejecting every candidate (including 1080p) falls back to the original width,
        // without undoing source-size capping when width is smaller than original.
        UploadQuality.encoderForTests(UploadQualityTest::fourK);
        assertEquals(1440, UploadQuality.resolution(ShareType.STORY, 1080));
        UploadQuality.encoderForTests((w, h, fps) -> false);
        assertEquals(1080, UploadQuality.renderWidth(1440, 2160));

        UploadQuality.encoderForTests(UploadQualityTest::fourK);
        assertEquals(1440, UploadQuality.resolution(ShareType.STORY, 1080));
        UploadQuality.encoderForTests(null);
        assertEquals(720, UploadQuality.renderWidth(720, 720));

        // Never lower Instagram's own 1440 width to 1080 when the probe rejects 1440+.
        UploadQuality.encoderForTests(UploadQualityTest::emulator);
        assertEquals(1440, UploadQuality.resolution(ShareType.STORY, 1440));
        assertEquals(1440, UploadQuality.renderWidth(1440, 2160));
    }

    @Test
    public void frameRateAbove60ChecksEncoder() {
        SharedPref.setBooleanPref(Settings.INSTANTS_FULL_QUALITY.key, true);
        SharedPref.setStringPref(Settings.UPLOAD_FRAME_RATE.key, "120");
        UploadQuality.encoderForTests(UploadQualityTest::fourK);
        assertEquals(120, UploadQuality.frameRate(ShareType.QUICKSNAP, 30));

        UploadQuality.encoderForTests(UploadQualityTest::emulator);
        assertEquals(60, UploadQuality.frameRate(ShareType.QUICKSNAP, 30));

        // Explicit upload dimension is checked directly instead of shared global state.
        UploadQuality.encoderForTests((w, h, fps) -> w <= 1080 && fps <= 120);
        assertEquals(120, UploadQuality.frameRate(ShareType.QUICKSNAP, 30, 1080, 1));
        assertEquals(120, UploadQuality.frameRate(ShareType.QUICKSNAP, 30, 1920, 0));
        assertEquals(60, UploadQuality.frameRate(ShareType.QUICKSNAP, 30, 2160, 1));
        assertEquals(60, UploadQuality.frameRate(ShareType.QUICKSNAP, 30, 0, 1));

        // Two-arg overload respects the configured resolution when no dimension is passed.
        SharedPref.setStringPref(Settings.UPLOAD_VIDEO_RESOLUTION.key, "2160");
        assertEquals(60, UploadQuality.frameRate(ShareType.QUICKSNAP, 30));
    }

    @Test
    public void instantsTranscodeSettingsClampAndCheckEncoder() {
        SharedPref.setStringPref(Settings.INSTANTS_TRANSCODE_BITRATE.key, "16");
        SharedPref.setStringPref(Settings.INSTANTS_TRANSCODE_FRAME_RATE.key, "60");
        assertEquals(16_000_000, UploadQuality.instantsTranscodeBitrate());

        UploadQuality.encoderForTests(UploadQualityTest::fourK);
        assertEquals(60, UploadQuality.instantsTranscodeFrameRate(1080, 1920));

        UploadQuality.encoderForTests((w, h, fps) -> fps <= 30);
        assertEquals(30, UploadQuality.instantsTranscodeFrameRate(1080, 1920));

        SharedPref.setStringPref(Settings.INSTANTS_TRANSCODE_BITRATE.key, "999");
        assertEquals(25_000_000, UploadQuality.instantsTranscodeBitrate());
        SharedPref.setStringPref(Settings.INSTANTS_TRANSCODE_BITRATE.key, "2");
        assertEquals(6_000_000, UploadQuality.instantsTranscodeBitrate());
    }
}
