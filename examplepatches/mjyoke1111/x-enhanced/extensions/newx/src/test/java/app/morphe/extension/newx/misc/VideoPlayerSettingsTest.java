/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

public final class VideoPlayerSettingsTest {
    private enum StubPlaybackSpeed {
        X_5,
        X1,
        X1_25,
        X1_5,
        X2,
        X2_5,
        X3
    }

    @Before
    public void clearSettingsBefore() throws ReflectiveOperationException {
        clearOwnedSettings();
    }

    @After
    public void clearSettingsAfter() throws ReflectiveOperationException {
        clearOwnedSettings();
    }

    private static void clearOwnedSettings() throws ReflectiveOperationException {
        Map<String, Object> map = settings();
        map.remove(VideoPlayerSettings.DEFAULT_QUALITY_SETTING);
        map.remove(VideoPlayerSettings.DEFAULT_SPEED_SETTING);
        map.remove(VideoPlayerSettings.HOLD_SPEED_SETTING);
        map.remove(VideoPlayerSettings.RESUME_POSITION_SETTING);
        map.remove(VideoPlayerSettings.PREFER_HEVC_SETTING);
        map.remove(VideoPlayerSettings.DISABLE_FPS_SWITCH_SETTING);
        map.remove(VideoPlayerSettings.DISABLE_ABR_CAP_SETTING);
        map.remove(VideoPlayerSettings.SUPPRESS_AUTOPLAY_SCROLL_SETTING);
        map.remove(VideoPlayerSettings.HIDE_SHORT_COUNTDOWN_SETTING);
        map.remove(VideoPlayerSettings.OVERLAY_AUTO_HIDE_SETTING);
        map.remove(VideoPlayerSettings.DISABLE_DOUBLE_TAP_LIKE_SETTING);
        map.remove(VideoPlayerSettings.FORCE_PIP_SETTING);
    }

    @Test
    public void resolvesDefaultQualityHeightOrPreservesSavedHeightOnAuto() {
        assertEquals(0, VideoPlayerSettings.resolveDefaultQualityHeight(0, "auto"));
        assertEquals(720, VideoPlayerSettings.resolveDefaultQualityHeight(720, "auto"));
        assertEquals(720, VideoPlayerSettings.resolveDefaultQualityHeight(720, null));
        assertEquals(720, VideoPlayerSettings.resolveDefaultQualityHeight(720, "unknown"));

        assertEquals(480, VideoPlayerSettings.resolveDefaultQualityHeight(0, "480"));
        assertEquals(720, VideoPlayerSettings.resolveDefaultQualityHeight(0, "720"));
        assertEquals(1080, VideoPlayerSettings.resolveDefaultQualityHeight(480, "1080"));
        assertEquals(2160, VideoPlayerSettings.resolveDefaultQualityHeight(720, "2160"));
    }

    @Test
    public void mapsAllConfiguredPlaybackSpeedsToEnumConstants() {
        assertNull(VideoPlayerSettings.speedEnumNameForSetting(null));
        assertNull(VideoPlayerSettings.speedEnumNameForSetting("default"));
        assertNull(VideoPlayerSettings.speedEnumNameForSetting("4.0"));

        assertSame(StubPlaybackSpeed.X1, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "default"));
        assertSame(StubPlaybackSpeed.X_5, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "0.5"));
        assertSame(StubPlaybackSpeed.X1, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X2, "1.0"));
        assertSame(StubPlaybackSpeed.X1_25, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "1.25"));
        assertSame(StubPlaybackSpeed.X1_5, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "1.5"));
        assertSame(StubPlaybackSpeed.X2, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "2.0"));
        assertSame(StubPlaybackSpeed.X2_5, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "2.5"));
        assertSame(StubPlaybackSpeed.X3, VideoPlayerSettings.resolveDefaultSpeed(StubPlaybackSpeed.X1, "3.0"));

        assertNull(VideoPlayerSettings.resolveDefaultSpeed(null, "1.5"));
        Object nonEnum = "not-an-enum";
        assertSame(nonEnum, VideoPlayerSettings.resolveDefaultSpeed(nonEnum, "1.5"));
    }

    @Test
    public void forcesSpeedResetVariantToControlOnlyWhenCustomDefaultSpeedIsSet()
            throws ReflectiveOperationException {
        assertEquals(
                "reset_on_app_launch",
                VideoPlayerSettings.resolveStringFlag(
                        VideoPlayerSettings.FLAG_SPEED_RESET_VARIANT,
                        "reset_on_app_launch"
                )
        );

        StringSetting speedSetting =
                new StringSetting(VideoPlayerSettings.DEFAULT_SPEED_SETTING, "default");
        settings().put(VideoPlayerSettings.DEFAULT_SPEED_SETTING, speedSetting);
        speedSetting.save("1.5");

        assertEquals(
                "control",
                VideoPlayerSettings.resolveStringFlag(
                        VideoPlayerSettings.FLAG_SPEED_RESET_VARIANT,
                        "reset_on_app_launch"
                )
        );
        assertEquals(
                "untouched",
                VideoPlayerSettings.resolveStringFlag("some_other_string_flag", "untouched")
        );
    }

    @Test
    public void defaultTrueVideoFlagsForceTrueUntilDisabled() throws ReflectiveOperationException {
        // Default-true toggles: video_hold_speed and video_resume_position.
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_GALLERY_SPEED_HOLD, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_RESUME_POSITION, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_RESUME_FAST_START, false));

        BooleanSetting holdSetting = new BooleanSetting(VideoPlayerSettings.HOLD_SPEED_SETTING, true, false);
        BooleanSetting resumeSetting = new BooleanSetting(VideoPlayerSettings.RESUME_POSITION_SETTING, true, false);
        settings().put(VideoPlayerSettings.HOLD_SPEED_SETTING, holdSetting);
        settings().put(VideoPlayerSettings.RESUME_POSITION_SETTING, resumeSetting);
        holdSetting.save(false);
        resumeSetting.save(false);

        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_GALLERY_SPEED_HOLD, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_RESUME_POSITION, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_RESUME_FAST_START, false));
    }

    @Test
    public void optInVideoFlagsApplyOnlyWhenEnabled() throws ReflectiveOperationException {
        // Defaults are false -> stock values preserved.
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_HEVC_PREFERRED, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_DISABLE_FRAME_RATE_CHANGE, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_ABR_CONSERVATIVE_FRACTION, true));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_SOFT_RENDITION_CAP, true));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_HOME_AUTOPLAY_FLING_SUPPRESSION, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_PROFILE_AUTOPLAY_SCROLL_SUPPRESSION, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_SEARCH_AUTOPLAY_SCROLL_SUPPRESSION, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_HIDE_SHORT_COUNTDOWN, false));

        enableBoolean(VideoPlayerSettings.PREFER_HEVC_SETTING);
        enableBoolean(VideoPlayerSettings.DISABLE_FPS_SWITCH_SETTING);
        enableBoolean(VideoPlayerSettings.DISABLE_ABR_CAP_SETTING);
        enableBoolean(VideoPlayerSettings.SUPPRESS_AUTOPLAY_SCROLL_SETTING);
        enableBoolean(VideoPlayerSettings.HIDE_SHORT_COUNTDOWN_SETTING);

        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_HEVC_PREFERRED, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_DISABLE_FRAME_RATE_CHANGE, false));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_ABR_CONSERVATIVE_FRACTION, true));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_SOFT_RENDITION_CAP, true));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_HOME_AUTOPLAY_FLING_SUPPRESSION, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_PROFILE_AUTOPLAY_SCROLL_SUPPRESSION, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_SEARCH_AUTOPLAY_SCROLL_SUPPRESSION, false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(VideoPlayerSettings.FLAG_HIDE_SHORT_COUNTDOWN, false));

        // Unrelated & null keys remain untouched.
        assertTrue(VideoPlayerSettings.resolveBooleanFlag("unrelated_flag", true));
        assertFalse(VideoPlayerSettings.resolveBooleanFlag("unrelated_flag", false));
        assertTrue(VideoPlayerSettings.resolveBooleanFlag(null, true));
    }

    @Test
    public void resolvesOverlayAutoHideSecondsAndOverrides() throws ReflectiveOperationException {
        // Default preserves the caller's native duration (3s for alpha fade, 5s for visibility state).
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "default"));
        assertEquals(5, VideoPlayerSettings.resolveOverlayAutoHideSeconds(5, "default"));
        assertEquals(0, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(3, "default"));
        assertEquals(0, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(5, "default"));

        // Invalid / null / blank values safely fall back to the native duration.
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, null));
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, ""));
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "0"));
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "-1"));
        assertEquals(5, VideoPlayerSettings.resolveOverlayAutoHideSeconds(5, "99"));
        assertEquals(5, VideoPlayerSettings.resolveOverlayAutoHideSeconds(5, "invalid"));
        assertEquals(0, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(5, "invalid"));

        // Explicit positive durations (with whitespace tolerance).
        assertEquals(1, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "1"));
        assertEquals(2, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, " 2 "));
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(5, "3"));
        assertEquals(5, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "5"));
        assertEquals(10, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "10"));

        // Override returns 0 when the chosen duration already equals the native duration.
        assertEquals(0, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(3, "3"));
        assertEquals(0, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(5, "5"));
        assertEquals(10, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(3, "10"));
        assertEquals(1, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(5, "1"));

        // "never" signals immediate coroutine abort (-1) regardless of native duration.
        assertEquals(
                VideoPlayerSettings.OVERLAY_AUTO_HIDE_ABORT,
                VideoPlayerSettings.resolveOverlayAutoHideSeconds(3, "never")
        );
        assertEquals(
                VideoPlayerSettings.OVERLAY_AUTO_HIDE_ABORT,
                VideoPlayerSettings.resolveOverlayAutoHideSeconds(5, " never ")
        );
        assertEquals(
                VideoPlayerSettings.OVERLAY_AUTO_HIDE_ABORT,
                VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(3, "never")
        );
        assertEquals(
                VideoPlayerSettings.OVERLAY_AUTO_HIDE_ABORT,
                VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(5, "never")
        );

        // Registry-backed resolution via SettingsRegistry.
        assertEquals(3, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3));
        assertEquals(0, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(3));

        StringSetting autoHideSetting =
                new StringSetting(VideoPlayerSettings.OVERLAY_AUTO_HIDE_SETTING, "default");
        settings().put(VideoPlayerSettings.OVERLAY_AUTO_HIDE_SETTING, autoHideSetting);
        autoHideSetting.save("10");
        assertEquals(10, VideoPlayerSettings.resolveOverlayAutoHideSeconds(3));
        assertEquals(10, VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(3));

        autoHideSetting.save("never");
        assertEquals(
                VideoPlayerSettings.OVERLAY_AUTO_HIDE_ABORT,
                VideoPlayerSettings.resolveOverlayAutoHideSeconds(5)
        );
        assertEquals(
                VideoPlayerSettings.OVERLAY_AUTO_HIDE_ABORT,
                VideoPlayerSettings.resolveOverlayAutoHideOverrideSeconds(5)
        );
    }

    @Test
    public void gatesDoubleTapToLikeOnlyWhenDisabledSettingIsEnabled()
            throws ReflectiveOperationException {
        // Default is false -> double-tap-to-like works normally.
        assertFalse(VideoPlayerSettings.isDisableDoubleTapLikeEnabled());
        assertTrue(VideoPlayerSettings.shouldAllowDoubleTapLike(true));
        assertFalse(VideoPlayerSettings.shouldAllowDoubleTapLike(false));
        assertTrue(VideoPlayerSettings.shouldAllowDoubleTapLike(true, false));
        assertFalse(VideoPlayerSettings.shouldAllowDoubleTapLike(false, false));

        // Enabled -> suppresses double-tap-to-like handler & VideoDoubleTapLiked event.
        enableBoolean(VideoPlayerSettings.DISABLE_DOUBLE_TAP_LIKE_SETTING);
        assertTrue(VideoPlayerSettings.isDisableDoubleTapLikeEnabled());
        assertFalse(VideoPlayerSettings.shouldAllowDoubleTapLike(true));
        assertFalse(VideoPlayerSettings.shouldAllowDoubleTapLike(false));
        assertFalse(VideoPlayerSettings.shouldAllowDoubleTapLike(true, true));
        assertFalse(VideoPlayerSettings.shouldAllowDoubleTapLike(false, true));
    }

    @Test
    public void forcePipAppliesOnlyWithActiveMediaAndWhenEnabled()
            throws ReflectiveOperationException {
        Object activePipModeParams = new Object();

        // Default is false -> stock behavior preserved everywhere.
        assertFalse(VideoPlayerSettings.isForcePipEnabled());
        assertFalse(VideoPlayerSettings.resolveAutoEnterPip(false, activePipModeParams));
        assertTrue(VideoPlayerSettings.resolveAutoEnterPip(true, activePipModeParams));
        assertFalse(VideoPlayerSettings.resolveAutoEnterPip(false, null));
        assertEquals(35, VideoPlayerSettings.resolvePipUserLeaveSdkInt(35));
        assertEquals(31, VideoPlayerSettings.resolvePipUserLeaveSdkInt(31));
        assertEquals(30, VideoPlayerSettings.resolvePipUserLeaveSdkInt(30));
        assertFalse(
                VideoPlayerSettings.resolveBooleanFlag(
                        VideoPlayerSettings.FLAG_IMMERSIVE_PIP_EASIER_DROP,
                        false
                )
        );

        // Enabled -> forces auto-enter ONLY when PipModeParams is non-null (active video player),
        // NEVER on text feeds where PipModeParams is null.
        enableBoolean(VideoPlayerSettings.FORCE_PIP_SETTING);
        assertTrue(VideoPlayerSettings.isForcePipEnabled());
        assertTrue(VideoPlayerSettings.resolveAutoEnterPip(false, activePipModeParams));
        assertTrue(VideoPlayerSettings.resolveAutoEnterPip(true, activePipModeParams));
        assertFalse(VideoPlayerSettings.resolveAutoEnterPip(false, null));
        assertTrue(VideoPlayerSettings.resolveAutoEnterPip(true, null));

        // Caps API 31+ to 30 in onUserLeaveHint PiP entry (after active-media null check).
        assertEquals(30, VideoPlayerSettings.resolvePipUserLeaveSdkInt(35));
        assertEquals(30, VideoPlayerSettings.resolvePipUserLeaveSdkInt(31));
        assertEquals(30, VideoPlayerSettings.resolvePipUserLeaveSdkInt(30));
        assertEquals(29, VideoPlayerSettings.resolvePipUserLeaveSdkInt(29));

        // Enables xlite_immersive_pip_easier_drop_enabled when Force PiP is enabled.
        assertTrue(
                VideoPlayerSettings.resolveBooleanFlag(
                        VideoPlayerSettings.FLAG_IMMERSIVE_PIP_EASIER_DROP,
                        false
                )
        );
    }

    private static void enableBoolean(String key) throws ReflectiveOperationException {
        BooleanSetting setting = new BooleanSetting(key, false, false);
        settings().put(key, setting);
        setting.save(true);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
