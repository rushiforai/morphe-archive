package app.morphe.extension.youtube.swipecontrols

import android.graphics.Color
import app.morphe.extension.shared.settings.EnumSetting
import app.morphe.extension.shared.settings.Setting
import app.morphe.extension.shared.settings.preference.SeekBarPreference
import app.morphe.extension.shared.utils.Utils.validateColor
import app.morphe.extension.shared.utils.Utils.validateValue
import app.morphe.extension.youtube.settings.Settings
import app.morphe.extension.youtube.shared.LockModeState
import app.morphe.extension.youtube.shared.PlayerType
import app.morphe.extension.youtube.shared.ShortsSeekbar
import app.morphe.extension.youtube.swipecontrols.controller.gesture.core.SwipeDetector.SwipeDirection

/**
 * Provides configuration settings for edge-assigned swipe controls in the YouTube player.
 * Manages action assignments, enabling/disabling gestures, overlay appearance, and behavior
 * preferences.
 */
class SwipeControlsConfigurationProvider {

    /** Action assigned to one of the four swipe zones. */
    enum class SwipeZoneAction {
        OFF,
        VOLUME,
        BRIGHTNESS,
        SPEED,
        SEEK,
    }

    /**
     * Where a touch started. The zone settings, the zone size and the gesture rules depend on it.
     * The host sets it when a gesture begins and it stays the same until the next gesture.
     */
    enum class SwipeSurface {
        /** The watch player: its four edge zones apply. */
        PLAYER,

        /** The Shorts player: only the Shorts top and bottom zones apply. */
        SHORTS,
    }

    /** Makes a setting available when at least one player or Shorts edge has an assigned action. */
    class AnySwipeZoneAvailability : Setting.Availability {
        override fun isAvailable() =
            (playerEdgeSettings() + shortsEdgeSettings()).any { it.get() != SwipeZoneAction.OFF }

        override fun getParentSettings(): List<Setting<*>> = playerEdgeSettings() + shortsEdgeSettings()
    }

    /** Makes a setting available when at least one edge of the watch player has an assigned action. */
    class PlayerSwipeZonesAvailability : Setting.Availability {
        override fun isAvailable() = playerEdgeSettings().any { it.get() != SwipeZoneAction.OFF }

        override fun getParentSettings(): List<Setting<*>> = playerEdgeSettings()
    }

    /** Makes a setting available when a side zone has an assigned action. */
    class SideSwipeZonesAvailability : Setting.Availability {
        override fun isAvailable() =
            Settings.SWIPE_LEFT_ZONE.get() != SwipeZoneAction.OFF ||
                Settings.SWIPE_RIGHT_ZONE.get() != SwipeZoneAction.OFF

        override fun getParentSettings(): List<Setting<*>> =
            listOf(Settings.SWIPE_LEFT_ZONE, Settings.SWIPE_RIGHT_ZONE)
    }

    /** Makes a setting available when a top or bottom zone of the watch player or of Shorts has an assigned action. */
    class HorizontalSwipeZonesAvailability : Setting.Availability {
        override fun isAvailable() =
            Settings.SWIPE_TOP_ZONE.get() != SwipeZoneAction.OFF ||
                Settings.SWIPE_BOTTOM_ZONE.get() != SwipeZoneAction.OFF ||
                shortsEdgeSettings().any { it.get() != SwipeZoneAction.OFF }

        override fun getParentSettings(): List<Setting<*>> =
            listOf(Settings.SWIPE_TOP_ZONE, Settings.SWIPE_BOTTOM_ZONE) + shortsEdgeSettings()
    }

    /** Makes a setting available when a top or bottom zone of the watch player has an assigned action. */
    class PlayerHorizontalSwipeZonesAvailability : Setting.Availability {
        override fun isAvailable() =
            Settings.SWIPE_TOP_ZONE.get() != SwipeZoneAction.OFF ||
                Settings.SWIPE_BOTTOM_ZONE.get() != SwipeZoneAction.OFF

        override fun getParentSettings(): List<Setting<*>> =
            listOf(Settings.SWIPE_TOP_ZONE, Settings.SWIPE_BOTTOM_ZONE)
    }

    /** Makes a setting available when a top or bottom zone of Shorts has an assigned action. */
    class ShortsHorizontalSwipeZonesAvailability : Setting.Availability {
        override fun isAvailable() = shortsEdgeSettings().any { it.get() != SwipeZoneAction.OFF }

        override fun getParentSettings(): List<Setting<*>> = shortsEdgeSettings()
    }

    /** Makes a setting available when any player or Shorts edge is assigned the requested action. */
    class SwipeActionAvailability(private val action: SwipeZoneAction) : Setting.Availability {
        override fun isAvailable() = (playerEdgeSettings() + shortsEdgeSettings()).any { it.get() == action }

        override fun getParentSettings(): List<Setting<*>> = playerEdgeSettings() + shortsEdgeSettings()
    }

    // region swipe enable

    /**
     * The surface of the current gesture.
     * Everything below that depends on it, like the zone actions, reads it for every touch.
     */
    var surface = SwipeSurface.PLAYER

    private val isShortsSurface: Boolean
        get() = surface == SwipeSurface.SHORTS

    /** Whether any assigned edge can handle swipes in the current player mode. */
    val enableSwipeControls: Boolean
        get() = hasAssignedZones() && (isShortsSurface || isFullscreenVideo || enablePortraitSwipeControls)

    internal fun hasAssignedZones(): Boolean =
        leftZoneAction != SwipeZoneAction.OFF || rightZoneAction != SwipeZoneAction.OFF ||
            topZoneAction != SwipeZoneAction.OFF || bottomZoneAction != SwipeZoneAction.OFF

    private val portraitSwipeEnabled: Boolean
        get() = Settings.SWIPE_PORTRAIT.get()

    /** Orientation and the visible player bounds are checked by the host before accepting a touch. */
    val enablePortraitSwipeControls: Boolean
        get() = portraitSwipeEnabled && PlayerType.current == PlayerType.WATCH_WHILE_MAXIMIZED

    /**
     * Whether the gesture starts on a view that keeps its own touch handling: the portrait watch player
     * and Shorts. Such a touch is never consumed at DOWN. Taps, long presses and unrelated scrolls
     * continue to the native view until a swipe is claimed.
     */
    val usesInlineGestures: Boolean
        get() = isShortsSurface || enablePortraitSwipeControls

    /**
     * The action assigned to the left swipe zone. Shorts has no side zones, because
     * a vertical swipe pages through Shorts.
     */
    val leftZoneAction: SwipeZoneAction
        get() = if (isShortsSurface) SwipeZoneAction.OFF else Settings.SWIPE_LEFT_ZONE.get()

    /**
     * The action assigned to the right swipe zone.
     */
    val rightZoneAction: SwipeZoneAction
        get() = if (isShortsSurface) SwipeZoneAction.OFF else Settings.SWIPE_RIGHT_ZONE.get()

    /**
     * The action assigned to the top swipe zone.
     */
    val topZoneAction: SwipeZoneAction
        get() = if (isShortsSurface) shortsTopAction() else Settings.SWIPE_TOP_ZONE.get()

    /**
     * The action assigned to the bottom swipe zone.
     */
    val bottomZoneAction: SwipeZoneAction
        get() = if (isShortsSurface) shortsBottomAction() else Settings.SWIPE_BOTTOM_ZONE.get()

    /**
     * Indicates whether swipe controls for adjusting volume are enabled.
     */
    val enableVolumeControls: Boolean
        get() = isActionAssigned(SwipeZoneAction.VOLUME)

    /**
     * Indicates whether swipe controls for adjusting brightness are enabled.
     */
    val enableBrightnessControl: Boolean
        get() = isActionAssigned(SwipeZoneAction.BRIGHTNESS)

    /**
     * Indicates whether swipe controls for adjusting playback speed are enabled.
     */
    val enableSpeedControl: Boolean
        get() = isActionAssigned(SwipeZoneAction.SPEED)

    /**
     * Indicates whether swipe controls for seeking are enabled.
     */
    val enableSeekControl: Boolean
        get() = isActionAssigned(SwipeZoneAction.SEEK)

    private fun isActionAssigned(action: SwipeZoneAction) =
        leftZoneAction == action ||
            rightZoneAction == action ||
            topZoneAction == action ||
            bottomZoneAction == action

    /**
     * Whether the action is assigned to any watch player or Shorts edge. The host creates its
     * volume and brightness controllers once, so they must exist for every surface that needs them.
     */
    internal fun isActionAssignedOnAnySurface(action: SwipeZoneAction) =
        playerEdgeSettings().any { it.get() == action } ||
            shortsTopAction() == action ||
            shortsBottomAction() == action

    /**
     * Fix https://github.com/inotia00/ReVanced_Extended/issues/3052.
     */
    val fixTapAndHoldSpeed = Settings.FIX_SWIPE_TAP_AND_HOLD_SPEED.get()

    /**
     * Checks if the video player is currently in fullscreen mode.
     */
    private val isFullscreenVideo: Boolean
        get() = if (fixTapAndHoldSpeed)
            PlayerType.current.isFullScreenOrSlidingFullScreen()
        else
            PlayerType.current == PlayerType.WATCH_WHILE_FULLSCREEN

    /**
     * is the video player currently in lock mode? Shorts has no lock mode.
     */
    val isScreenLocked: Boolean
        get() = !isShortsSurface && LockModeState.current.isLocked()

    val enableSwipeControlsLockMode: Boolean
        get() = Settings.SWIPE_LOCK_MODE.get()

    // endregion

    // region keys enable

    /**
     * Indicates whether volume key controls should be overridden by swipe controls.
     * Returns true if a watch player edge controls the volume and the video is in fullscreen mode.
     * Shorts zones never take over the volume keys.
     */
    val overwriteVolumeKeyControls: Boolean
        get() = playerEdgeSettings().any { it.get() == SwipeZoneAction.VOLUME } && isFullscreenVideo

    // endregion

    // region gesture adjustments

    /**
     * Indicates whether press-to-swipe mode is enabled, requiring a press before swiping to activate controls.
     */
    val shouldEnablePressToSwipe = Settings.SWIPE_PRESS_TO_ENGAGE.get()

    /**
     * The threshold for detecting swipe gestures, in pixels.
     * Loaded once to ensure consistent behavior during rapid scroll events.
     */
    val swipeMagnitudeThreshold = Settings.SWIPE_MAGNITUDE_THRESHOLD.get()

    /**
     * The sensitivity of volume swipe gestures, determining how much volume changes per swipe.
     * Resets to default if set to 0, as it would disable swiping.
     */
    val volumeSwipeSensitivity: Int by lazy {
        validateValue(
            Settings.SWIPE_VOLUMES_SENSITIVITY,
            1,
            1000,
            "revanced_swipe_volume_sensitivity_invalid_toast"
        )
    }

    /**
     * The distance of volume swipe gestures.
     */
    val volumeDistance: Float by lazy {
        validateValue(
            Settings.SWIPE_VOLUME_DISTANCE,
            1,
            1000,
            "revanced_swipe_distance_invalid"
        ).toFloat() / 100 * 10 // 10f
    }

    /**
     * The distance of brightness swipe gestures.
     */
    val brightnessDistance: Float by lazy {
        validateValue(
            Settings.SWIPE_BRIGHTNESS_DISTANCE,
            1,
            1000,
            "revanced_swipe_distance_invalid"
        ).toFloat() / 100 // 1f
    }

    /**
     * The distance of speed swipe gestures.
     */
    val speedDistance: Float by lazy {
        validateValue(
            Settings.SWIPE_SPEED_DISTANCE,
            1,
            1000,
            "revanced_swipe_distance_invalid"
        ).toFloat() / 100 * 10 // 10f
    }

    /**
     * The distance of seek swipe gestures.
     */
    val seekDistance: Float by lazy {
        validateValue(
            Settings.SWIPE_SEEK_DISTANCE,
            1,
            1000,
            "revanced_swipe_distance_invalid"
        ).toFloat() / 100 * 10 // 10f
    }

    // endregion

    // region overlay adjustments

    /**
     * Indicates whether haptic feedback should be enabled for swipe control interactions.
     */
    val shouldEnableHapticFeedback = Settings.SWIPE_HAPTIC_FEEDBACK.get()

    /**
     * The duration in milliseconds that the overlay should remain visible after a change.
     */
    val overlayShowTimeoutMillis = Settings.SWIPE_OVERLAY_TIMEOUT.get()

    /** The color picker controls RGB; the existing opacity slider is the only source of alpha. */
    val overlayBackgroundColor: Int by lazy {
        val opacity = SeekBarPreference.clampToRange(Settings.SWIPE_OVERLAY_OPACITY) * 255 / 100
        val color = validateColor(Settings.SWIPE_OVERLAY_BACKGROUND_COLOR)
        Color.argb(opacity, Color.red(color), Color.green(color), Color.blue(color))
    }

    /**
     * The color of the progress bar in the overlay for brightness.
     * Resets to default and shows a toast if the color string is invalid or empty.
     */
    val overlayBrightnessProgressColor: Int by lazy {
        // Use lazy to avoid repeat parsing. Changing color requires app restart.
        validateColor(Settings.SWIPE_OVERLAY_BRIGHTNESS_COLOR)
    }

    /**
     * The color of the progress bar in the overlay for volume.
     * Resets to default and shows a toast if the color string is invalid or empty.
     */
    val overlayVolumeProgressColor: Int by lazy {
        validateColor(Settings.SWIPE_OVERLAY_VOLUME_COLOR)
    }

    /**
     * The color of the progress bar in the overlay for speed.
     * Resets to default and shows a toast if the color string is invalid or empty.
     */
    val overlaySpeedProgressColor: Int by lazy {
        validateColor(Settings.SWIPE_OVERLAY_SPEED_COLOR)
    }

    /**
     * The color of the progress bar in the overlay for seeking.
     * Resets to default and shows a toast if the color string is invalid or empty.
     */
    val overlaySeekProgressColor: Int by lazy {
        validateColor(Settings.SWIPE_OVERLAY_SEEK_COLOR)
    }

    /**
     * The background color used for the filled portion of the progress bar in the overlay.
     */
    val overlayFillBackgroundPaint = 0x80D3D3D3.toInt()

    /**
     * The color used for text and icons in the overlay.
     */
    internal val overlayForegroundColor: Int by lazy {
        validateColor(Settings.SWIPE_OVERLAY_FOREGROUND_COLOR) or Color.BLACK
    }

    /**
     * The text size in the overlay, in scale-independent pixels (sp).
     */
    val overlayTextSize: Int
        get() = SeekBarPreference.clampToRange(Settings.SWIPE_OVERLAY_TEXT_SIZE)

    /**
     * Percentage of the effective player width reserved at both sides for vertical swipes.
     */
    val verticalSwipeZoneSize: Int by lazy {
        validateValue(
            Settings.SWIPE_VERTICAL_ZONE,
            0,
            50,
            "revanced_swipe_overlay_rect_size_invalid_toast"
        )
    }

    private val playerHorizontalZoneSize: Int by lazy {
        validateValue(
            Settings.SWIPE_HORIZONTAL_ZONE,
            0,
            50,
            "revanced_swipe_overlay_rect_size_invalid_toast"
        )
    }

    private val shortsHorizontalZoneSize: Int by lazy {
        validateValue(
            Settings.SWIPE_SHORTS_HORIZONTAL_ZONE,
            SHORTS_ZONE_SIZE_MIN,
            SHORTS_ZONE_SIZE_MAX,
            "revanced_swipe_overlay_rect_size_invalid_toast"
        )
    }

    /**
     * Percentage of the effective player height reserved at the top and bottom for horizontal swipes.
     * Shorts has an area setting of its own.
     */
    val horizontalSwipeZoneSize: Int
        get() = if (isShortsSurface) shortsHorizontalZoneSize else playerHorizontalZoneSize

    /**
     * How many times larger than the vertical movement the horizontal movement must be before a swipe
     * counts as horizontal. Diagonal movement in Shorts stays with the native pager that pages by
     * vertical swipes. The watch player keeps its plain dominant axis rule.
     */
    val horizontalDominance: Float
        get() = if (isShortsSurface) SHORTS_HORIZONTAL_DOMINANCE else 1f

    /**
     * Defines the style of the swipe controls overlay, determining its layout and appearance.
     *
     * @property isMinimal Indicates whether the style is minimalistic, omitting detailed progress indicators.
     * @property isHorizontalCenter Indicates whether the horizontal bar is centered vertically.
     * @property isCircular Indicates whether the style uses a circular progress bar.
     * @property isVertical Indicates whether the style uses a vertical progress bar.
     */
    @Suppress("unused")
    enum class SwipeOverlayStyle(
        val isLegacy: Boolean = false,
        val isMinimal: Boolean = false,
        val isHorizontalCenter: Boolean = false,
        val isCircular: Boolean = false,
        val isVertical: Boolean = false
    ) {
        /**
         * Legacy style used until 2024.
         */
        LEGACY(isLegacy = true),

        /**
         * A full horizontal progress bar with detailed indicators.
         */
        HORIZONTAL,

        HORIZONTAL_CENTER(isHorizontalCenter = true),

        /**
         * A minimal horizontal progress bar positioned at the top.
         */
        HORIZONTAL_MINIMAL_TOP(isMinimal = true),

        /**
         * A minimal horizontal progress bar centered vertically.
         */
        HORIZONTAL_MINIMAL_CENTER(isMinimal = true, isHorizontalCenter = true),

        /**
         * A full circular progress bar with detailed indicators.
         */
        CIRCULAR(isCircular = true),

        /**
         * A minimal circular progress bar.
         */
        CIRCULAR_MINIMAL(isMinimal = true, isCircular = true),

        /**
         * A full vertical progress bar with detailed indicators.
         */
        VERTICAL(isVertical = true),

        /**
         * A minimal vertical progress bar.
         */
        VERTICAL_MINIMAL(isMinimal = true, isVertical = true),

        FOLLOW_DEFAULT,
    }

    fun overlayStyle(direction: SwipeDirection): SwipeOverlayStyle {
        val style = when (direction) {
            SwipeDirection.VERTICAL -> Settings.SWIPE_SIDE_OVERLAY_STYLE.get()
            SwipeDirection.HORIZONTAL -> Settings.SWIPE_TOP_BOTTOM_OVERLAY_STYLE.get()
            SwipeDirection.NONE -> SwipeOverlayStyle.FOLLOW_DEFAULT
        }
        if (style != SwipeOverlayStyle.FOLLOW_DEFAULT) return style

        return Settings.SWIPE_OVERLAY_STYLE.get().let {
            if (it == SwipeOverlayStyle.FOLLOW_DEFAULT) SwipeOverlayStyle.HORIZONTAL else it
        }
    }

    // endregion

    // region behaviour

    /**
     * Indicates whether the brightness level should be saved and restored when entering or exiting fullscreen mode.
     */
    val shouldSaveAndRestoreBrightness = Settings.SWIPE_SAVE_AND_RESTORE_BRIGHTNESS.get()

    /**
     * Indicates whether auto-brightness should be enabled when the brightness gesture reaches its lowest value.
     */
    val shouldLowestValueEnableAutoBrightness =
        Settings.SWIPE_LOWEST_VALUE_ENABLE_AUTO_BRIGHTNESS.get()

    /**
     * The saved brightness value for the swipe gesture, used to restore brightness in fullscreen mode.
     */
    var savedScreenBrightnessValue: Float
        get() = Settings.SWIPE_BRIGHTNESS_VALUE.get()
        set(value) = Settings.SWIPE_BRIGHTNESS_VALUE.save(value)

    // endregion

    companion object {
        private const val SHORTS_HORIZONTAL_DOMINANCE = 1.5f
        private const val SHORTS_ZONE_SIZE_MIN = 0
        private const val SHORTS_ZONE_SIZE_MAX = 50

        /**
         * The action assigned to the top swipe zone of a Short, which is what the gesture and the settings
         * preview of the Shorts zones act on.
         */
        @JvmStatic
        fun shortsTopAction(): SwipeZoneAction = shortsAction(Settings.SWIPE_SHORTS_TOP_ZONE)

        /**
         * The action assigned to the bottom swipe zone of a Short.
         */
        @JvmStatic
        fun shortsBottomAction(): SwipeZoneAction = shortsAction(Settings.SWIPE_SHORTS_BOTTOM_ZONE)

        /**
         * A Shorts seek goes through the Shorts seekbar. If the patch could not hook it, the gesture
         * is left to the native player instead of doing nothing.
         */
        private fun shortsAction(setting: EnumSetting<SwipeZoneAction>): SwipeZoneAction {
            val action = setting.get()
            if (action == SwipeZoneAction.SEEK && !ShortsSeekbar.isHookInstalled()) return SwipeZoneAction.OFF

            return action
        }

        /**
         * The percentage of the height of a Short that each horizontal zone takes. A stored value out of range
         * counts as the default, which is what the gesture resets it to. It is read at every call, so
         * the settings preview follows the slider without a restart.
         */
        @JvmStatic
        fun shortsHorizontalZonePercent(): Int {
            val setting = Settings.SWIPE_SHORTS_HORIZONTAL_ZONE
            val percent = setting.get()

            return if (percent in SHORTS_ZONE_SIZE_MIN..SHORTS_ZONE_SIZE_MAX) percent else setting.defaultValue
        }
    }
}

private fun playerEdgeSettings(): List<EnumSetting<SwipeControlsConfigurationProvider.SwipeZoneAction>> =
    listOf(Settings.SWIPE_LEFT_ZONE, Settings.SWIPE_RIGHT_ZONE, Settings.SWIPE_TOP_ZONE, Settings.SWIPE_BOTTOM_ZONE)

private fun shortsEdgeSettings(): List<EnumSetting<SwipeControlsConfigurationProvider.SwipeZoneAction>> =
    listOf(Settings.SWIPE_SHORTS_TOP_ZONE, Settings.SWIPE_SHORTS_BOTTOM_ZONE)
