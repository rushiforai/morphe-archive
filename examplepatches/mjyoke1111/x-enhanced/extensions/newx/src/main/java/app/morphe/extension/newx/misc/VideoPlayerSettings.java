/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import androidx.annotation.Nullable;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Runtime backing for "NewX: Video player enhancements".
 *
 * <p>Resolves default video quality and playback speed for X's persistent video settings component
 * and provides dynamic feature-switch overrides for media playback tuning flags.
 */
public final class VideoPlayerSettings {
    static final String DEFAULT_QUALITY_SETTING = "newx.post_actions_media.video_default_quality";
    static final String DEFAULT_SPEED_SETTING = "newx.post_actions_media.video_default_speed";
    static final String HOLD_SPEED_SETTING = "newx.post_actions_media.video_hold_speed";
    static final String RESUME_POSITION_SETTING = "newx.post_actions_media.video_resume_position";
    static final String PREFER_HEVC_SETTING = "newx.post_actions_media.video_prefer_hevc";
    static final String DISABLE_FPS_SWITCH_SETTING =
            "newx.post_actions_media.video_disable_fps_switch";
    static final String DISABLE_ABR_CAP_SETTING = "newx.post_actions_media.video_disable_abr_cap";
    static final String SUPPRESS_AUTOPLAY_SCROLL_SETTING =
            "newx.post_actions_media.video_suppress_autoplay_scroll";
    static final String HIDE_SHORT_COUNTDOWN_SETTING =
            "newx.post_actions_media.video_hide_short_countdown";
    static final String OVERLAY_AUTO_HIDE_SETTING =
            "newx.post_actions_media.video_overlay_auto_hide";
    static final String DISABLE_DOUBLE_TAP_LIKE_SETTING =
            "newx.post_actions_media.video_disable_double_tap_like";
    static final String FORCE_PIP_SETTING = "newx.post_actions_media.video_force_pip";

    static final String QUALITY_AUTO = "auto";
    static final String SPEED_DEFAULT = "default";
    static final String SPEED_RESET_CONTROL = "control";
    static final String OVERLAY_AUTO_HIDE_DEFAULT = "default";
    static final String OVERLAY_AUTO_HIDE_NEVER = "never";
    static final int OVERLAY_AUTO_HIDE_ABORT = -1;
    static final int PIP_FORCE_USER_LEAVE_SDK_CAP = 30;

    static final String FLAG_SPEED_RESET_VARIANT = "xlite_video_playback_speed_reset_variant";
    static final String FLAG_GALLERY_SPEED_HOLD = "android_media_gallery_video_speed_hold_enabled";
    static final String FLAG_RESUME_POSITION = "android_media_playback_resume_position_enabled";
    static final String FLAG_RESUME_FAST_START = "android_media_playback_resume_fast_start_enabled";
    static final String FLAG_HEVC_PREFERRED = "android_media_playback_hevc_preferred_enabled";
    static final String FLAG_DISABLE_FRAME_RATE_CHANGE =
            "android_media_playback_disable_frame_rate_change_enabled";
    static final String FLAG_ABR_CONSERVATIVE_FRACTION =
            "android_media_playback_abr_conservative_fraction_enabled";
    static final String FLAG_SOFT_RENDITION_CAP =
            "android_media_playback_soft_rendition_cap_enabled";
    static final String FLAG_HOME_AUTOPLAY_FLING_SUPPRESSION =
            "x_android_timeline_home_autoplay_fling_suppression_enabled";
    static final String FLAG_PROFILE_AUTOPLAY_SCROLL_SUPPRESSION =
            "x_android_profile_timeline_autoplay_scroll_suppression_enabled";
    static final String FLAG_SEARCH_AUTOPLAY_SCROLL_SUPPRESSION =
            "x_android_search_timeline_autoplay_scroll_suppression_enabled";
    static final String FLAG_HIDE_SHORT_COUNTDOWN =
            "android_media_playback_hide_short_video_countdown_enabled";
    static final String FLAG_IMMERSIVE_PIP_EASIER_DROP =
            "xlite_immersive_pip_easier_drop_enabled";

    private VideoPlayerSettings() {
    }

    /**
     * Hook target invoked right after reading {@code persistent_video_settings_quality}. Returns
     * the preferred pixel height when configured, or {@code savedHeight} unchanged when set to
     * {@code "auto"}.
     */
    public static int resolveDefaultQualityHeight(int savedHeight) {
        String configured = SettingsRegistry.getStringOrDefault(DEFAULT_QUALITY_SETTING, QUALITY_AUTO);
        return resolveDefaultQualityHeight(savedHeight, configured);
    }

    static int resolveDefaultQualityHeight(int savedHeight, @Nullable String configuredQuality) {
        if (configuredQuality == null) return savedHeight;
        return switch (configuredQuality.trim()) {
            case "480" -> 480;
            case "720" -> 720;
            case "1080" -> 1080;
            case "2160" -> 2160;
            default -> savedHeight;
        };
    }

    /**
     * Hook target invoked before constructing {@code PersistentVideoSettings}. Swaps the speed
     * enum constant to the configured default when != {@code "default"}.
     */
    @Nullable
    public static Object resolveDefaultSpeed(@Nullable Object currentSpeed) {
        String configured = SettingsRegistry.getStringOrDefault(DEFAULT_SPEED_SETTING, SPEED_DEFAULT);
        return resolveDefaultSpeed(currentSpeed, configured);
    }

    @Nullable
    static Object resolveDefaultSpeed(
            @Nullable Object currentSpeed,
            @Nullable String configuredSpeed
    ) {
        if (!(currentSpeed instanceof Enum<?> currentEnum)) {
            return currentSpeed;
        }
        String targetName = speedEnumNameForSetting(configuredSpeed);
        if (targetName == null || targetName.equals(currentEnum.name())) {
            return currentSpeed;
        }
        try {
            return Enum.valueOf(currentEnum.getDeclaringClass(), targetName);
        } catch (RuntimeException exception) {
            NewXLogger.printException(
                    () -> "Failed to resolve NewX default video speed constant " + targetName,
                    exception
            );
            return currentSpeed;
        }
    }

    /** Maps a single-choice setting value to X's {@code PlaybackSpeed} enum constant name. */
    @Nullable
    static String speedEnumNameForSetting(@Nullable String configuredSpeed) {
        if (configuredSpeed == null) return null;
        return switch (configuredSpeed.trim()) {
            case "0.5" -> "X_5";
            case "1.0" -> "X1";
            case "1.25" -> "X1_25";
            case "1.5" -> "X1_5";
            case "2.0" -> "X2";
            case "2.5" -> "X2_5";
            case "3.0" -> "X3";
            default -> null;
        };
    }

    /**
     * Hook target invoked before {@code FeatureSwitchStore.resolveString}. Forces
     * {@code xlite_video_playback_speed_reset_variant} to {@code "control"} whenever a non-default
     * playback speed is selected so X does not reset speed back to 1.0x.
     */
    @Nullable
    public static String resolveStringFlag(@Nullable String key, @Nullable String currentValue) {
        if (!FLAG_SPEED_RESET_VARIANT.equals(key)) return currentValue;
        String configuredSpeed =
                SettingsRegistry.getStringOrDefault(DEFAULT_SPEED_SETTING, SPEED_DEFAULT);
        return resolveStringFlag(key, currentValue, configuredSpeed);
    }

    @Nullable
    static String resolveStringFlag(
            @Nullable String key,
            @Nullable String currentValue,
            @Nullable String configuredSpeed
    ) {
        if (FLAG_SPEED_RESET_VARIANT.equals(key)
                && speedEnumNameForSetting(configuredSpeed) != null) {
            return SPEED_RESET_CONTROL;
        }
        return currentValue;
    }

    /**
     * Hook target invoked before {@code FeatureSwitchStore.resolveBoolean}. Applies all video
     * player boolean feature-switch overrides gated on their user settings.
     */
    public static boolean resolveBooleanFlag(@Nullable String key, boolean currentValue) {
        if (key == null) return currentValue;
        return switch (key) {
            case FLAG_GALLERY_SPEED_HOLD ->
                    SettingsRegistry.getBooleanOrDefault(HOLD_SPEED_SETTING, true)
                            ? true
                            : currentValue;
            case FLAG_RESUME_POSITION, FLAG_RESUME_FAST_START ->
                    SettingsRegistry.getBooleanOrDefault(RESUME_POSITION_SETTING, true)
                            ? true
                            : currentValue;
            case FLAG_HEVC_PREFERRED ->
                    SettingsRegistry.getBooleanOrDefault(PREFER_HEVC_SETTING, false)
                            ? true
                            : currentValue;
            case FLAG_DISABLE_FRAME_RATE_CHANGE ->
                    SettingsRegistry.getBooleanOrDefault(DISABLE_FPS_SWITCH_SETTING, false)
                            ? true
                            : currentValue;
            case FLAG_ABR_CONSERVATIVE_FRACTION, FLAG_SOFT_RENDITION_CAP ->
                    SettingsRegistry.getBooleanOrDefault(DISABLE_ABR_CAP_SETTING, false)
                            ? false
                            : currentValue;
            case FLAG_HOME_AUTOPLAY_FLING_SUPPRESSION,
                    FLAG_PROFILE_AUTOPLAY_SCROLL_SUPPRESSION,
                    FLAG_SEARCH_AUTOPLAY_SCROLL_SUPPRESSION ->
                    SettingsRegistry.getBooleanOrDefault(SUPPRESS_AUTOPLAY_SCROLL_SETTING, false)
                            ? true
                            : currentValue;
            case FLAG_HIDE_SHORT_COUNTDOWN ->
                    SettingsRegistry.getBooleanOrDefault(HIDE_SHORT_COUNTDOWN_SETTING, false)
                            ? true
                            : currentValue;
            case FLAG_IMMERSIVE_PIP_EASIER_DROP ->
                    SettingsRegistry.getBooleanOrDefault(FORCE_PIP_SETTING, false)
                            ? true
                            : currentValue;
            default -> currentValue;
        };
    }

    /**
     * Resolves the video overlay auto-hide duration in seconds.
     *
     * @return {@code originalSeconds} when set to {@code "default"} (or unrecognized), the
     *         configured duration ({@code 1}, {@code 2}, {@code 3}, {@code 5}, or {@code 10}), or
     *         {@link #OVERLAY_AUTO_HIDE_ABORT} ({@code -1}) when set to {@code "never"}.
     */
    public static int resolveOverlayAutoHideSeconds(int originalSeconds) {
        String configured =
                SettingsRegistry.getStringOrDefault(
                        OVERLAY_AUTO_HIDE_SETTING, OVERLAY_AUTO_HIDE_DEFAULT);
        return resolveOverlayAutoHideSeconds(originalSeconds, configured);
    }

    static int resolveOverlayAutoHideSeconds(
            int originalSeconds,
            @Nullable String configuredAutoHide
    ) {
        if (configuredAutoHide == null) return originalSeconds;
        return switch (configuredAutoHide.trim()) {
            case "1" -> 1;
            case "2" -> 2;
            case "3" -> 3;
            case "5" -> 5;
            case "10" -> 10;
            case OVERLAY_AUTO_HIDE_NEVER -> OVERLAY_AUTO_HIDE_ABORT;
            default -> originalSeconds;
        };
    }

    /**
     * Hook target invoked before {@code DurationKt.toDuration(int, DurationUnit)} in X's video
     * overlay auto-hide coroutines.
     *
     * @return {@code 0} when the original delay should run unchanged,
     *         {@link #OVERLAY_AUTO_HIDE_ABORT} ({@code -1}) when the auto-hide coroutine should
     *         exit immediately so controls remain visible, or a positive replacement delay in
     *         seconds.
     */
    public static int resolveOverlayAutoHideOverrideSeconds(int originalSeconds) {
        int resolved = resolveOverlayAutoHideSeconds(originalSeconds);
        if (resolved < 0) return OVERLAY_AUTO_HIDE_ABORT;
        return resolved == originalSeconds ? 0 : resolved;
    }

    static int resolveOverlayAutoHideOverrideSeconds(
            int originalSeconds,
            @Nullable String configuredAutoHide
    ) {
        int resolved = resolveOverlayAutoHideSeconds(originalSeconds, configuredAutoHide);
        if (resolved < 0) return OVERLAY_AUTO_HIDE_ABORT;
        return resolved == originalSeconds ? 0 : resolved;
    }

    /**
     * Hook target invoked at the entry of the immersive video double-tap-to-like gesture handler.
     */
    public static boolean isDisableDoubleTapLikeEnabled() {
        return SettingsRegistry.getBooleanOrDefault(DISABLE_DOUBLE_TAP_LIKE_SETTING, false);
    }

    /**
     * Hook target invoked right after {@code event instanceof VideoDoubleTapLiked} checks in the
     * immersive video tab event dispatcher.
     */
    public static boolean shouldAllowDoubleTapLike(boolean isDoubleTapLikeEvent) {
        return shouldAllowDoubleTapLike(isDoubleTapLikeEvent, isDisableDoubleTapLikeEnabled());
    }

    static boolean shouldAllowDoubleTapLike(
            boolean isDoubleTapLikeEvent,
            boolean disableDoubleTapLike
    ) {
        return isDoubleTapLikeEvent && !disableDoubleTapLike;
    }

    /**
     * Returns {@code true} when the Force Picture-in-Picture toggle is enabled.
     */
    public static boolean isForcePipEnabled() {
        return SettingsRegistry.getBooleanOrDefault(FORCE_PIP_SETTING, false);
    }

    /**
     * Hook target invoked before {@code PictureInPictureParams.Builder.setAutoEnterEnabled(boolean)}
     * inside {@code DefaultPipModeController}. Only forces auto-enter to {@code true} when a video
     * player has registered non-null {@code PipModeParams}; never forces PiP without active media.
     */
    public static boolean resolveAutoEnterPip(
            boolean currentAutoEnter,
            @Nullable Object pipModeParams
    ) {
        return resolveAutoEnterPip(currentAutoEnter, pipModeParams, isForcePipEnabled());
    }

    static boolean resolveAutoEnterPip(
            boolean currentAutoEnter,
            @Nullable Object pipModeParams,
            boolean forcePipEnabled
    ) {
        if (forcePipEnabled && pipModeParams != null) {
            return true;
        }
        return currentAutoEnter;
    }

    /**
     * Hook target invoked in {@code DefaultPipModeController}'s user-leave PiP entry path (only
     * reached after verifying active non-null {@code PipModeParams}). On API 31+, caps the
     * compared SDK level to {@link #PIP_FORCE_USER_LEAVE_SDK_CAP} when Force PiP is enabled so
     * leaving via {@code onUserLeaveHint} also calls {@code enterPictureInPictureMode}.
     */
    public static int resolvePipUserLeaveSdkInt(int sdkInt) {
        return resolvePipUserLeaveSdkInt(sdkInt, isForcePipEnabled());
    }

    static int resolvePipUserLeaveSdkInt(int sdkInt, boolean forcePipEnabled) {
        if (forcePipEnabled && sdkInt > PIP_FORCE_USER_LEAVE_SDK_CAP) {
            return PIP_FORCE_USER_LEAVE_SDK_CAP;
        }
        return sdkInt;
    }
}
