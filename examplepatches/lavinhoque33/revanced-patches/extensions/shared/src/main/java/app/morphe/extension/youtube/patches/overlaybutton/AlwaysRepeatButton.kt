package app.morphe.extension.youtube.patches.overlaybutton

import android.graphics.ColorFilter
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import androidx.core.graphics.toColorInt
import app.morphe.extension.shared.utils.Logger
import app.morphe.extension.shared.utils.ResourceUtils
import app.morphe.extension.shared.utils.StringRef.str
import app.morphe.extension.shared.utils.Utils.showToastShort
import app.morphe.extension.youtube.settings.Settings
import app.morphe.extension.youtube.shared.PlayerControlButton
import app.morphe.extension.youtube.shared.RootView.isAdProgressTextVisible
import app.morphe.extension.youtube.videoplayer.PlayerIcons

@Suppress("unused")
object AlwaysRepeatButton {
    private val alwaysRepeat = Settings.ALWAYS_REPEAT
    private val alwaysRepeatPause = Settings.ALWAYS_REPEAT_PAUSE
    private val cf: ColorFilter =
        PorterDuffColorFilter("#fffffc79".toColorInt(), PorterDuff.Mode.SRC_ATOP)
    private var instance: PlayerControlButton? = null

    /**
     * Injection point.
     */
    @JvmStatic
    fun initializeButton(controlsView: View) {
        try {
            instance = PlayerControlButton(
                controlsViewGroup = controlsView,
                imageViewButtonId = "revanced_always_repeat_button",
                buttonVisibility = { isButtonEnabled() },
                onClickListener = { view: View ->
                    toggleRepeat()
                    updateRepeatState(view as ImageView)
                },
                onLongClickListener = { view: View ->
                    toggleRepeatPause()
                    updateRepeatState(view as ImageView)
                    true
                }
            )
            instance?.setStyledIcon(
                iconName = "morphe_loop_video_button_off",
                activatedIconName = "morphe_loop_video_button_on",
                activatedState = android.R.attr.state_selected,
                activatedTintColor = activatedTint(controlsView),
            )
            instance?.imageView()?.let(::updateRepeatState)
        } catch (ex: Exception) {
            Logger.printException({ "initializeButton failure" }, ex)
        }
    }

    /**
     * injection point
     */
    @JvmStatic
    fun setVisibilityNegatedImmediate() {
        instance?.setVisibilityNegatedImmediate()
    }

    /**
     * injection point
     */
    @JvmStatic
    fun setVisibilityImmediate(visible: Boolean) {
        instance?.setVisibilityImmediate(visible)
    }

    /**
     * injection point
     */
    @JvmStatic
    fun setVisibility(visible: Boolean, animated: Boolean) {
        instance?.setVisibility(visible, animated)
    }

    private fun isButtonEnabled(): Boolean {
        return Settings.OVERLAY_BUTTON_ALWAYS_REPEAT.get()
                && !isAdProgressTextVisible()
    }

    /**
     * The tint the stock repeat selector uses for the selected state, `?attr/ytCallToAction`.
     * Icons of a custom icon pack are shown as they are, the pack has its own selected icon.
     *
     * @return The theme color, or null to keep the color of the icon.
     */
    @JvmStatic
    fun activatedTint(view: View): Int? {
        if (Settings.PLAYER_ICON_STYLE.get() == PlayerIcons.Style.CUSTOM) return null

        val attr = ResourceUtils.getAttrIdentifier("ytCallToAction")
        if (attr == 0) return null

        val value = TypedValue()
        if (!view.context.theme.resolveAttribute(attr, value, true)) return null
        if (value.type < TypedValue.TYPE_FIRST_COLOR_INT || value.type > TypedValue.TYPE_LAST_COLOR_INT) {
            return null
        }

        return value.data
    }

    @JvmStatic
    fun toggleRepeat() {
        if (alwaysRepeatPause.get()) {
            showToastShort(str("revanced_overlay_button_not_allowed_warning"))
            return
        }
        alwaysRepeat.save(!alwaysRepeat.get())
    }

    /**
     * Switches always repeat from outside of the button, such as from the launcher of the hold gesture,
     * and shows the new state on the button. A repeat that pauses after repeating is switched off,
     * since the button asks for a tap and hold to change that.
     */
    @JvmStatic
    fun toggleRepeatFromLauncher() {
        if (alwaysRepeatPause.get()) {
            alwaysRepeatPause.save(false)
            alwaysRepeat.save(false)
        } else {
            alwaysRepeat.save(!alwaysRepeat.get())
        }
        showToastShort(str(
            if (alwaysRepeat.get()) "morphe_hold_gesture_launcher_loop_toast_on"
            else "morphe_hold_gesture_launcher_loop_toast_off"
        ))
        instance?.imageView()?.let(::updateRepeatState)
    }

    @JvmStatic
    fun toggleRepeatPause() {
        alwaysRepeat.save(true)
        alwaysRepeatPause.save(!alwaysRepeatPause.get())
    }

    @JvmStatic
    fun updateRepeatState(imageView: ImageView) {
        imageView.isSelected = alwaysRepeat.get()
        imageView.colorFilter = if (alwaysRepeatPause.get()) cf else null
    }

}