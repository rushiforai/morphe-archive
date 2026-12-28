// Modified by lavin33, 2026-12-04.
package app.morphe.extension.youtube.patches.overlaybutton

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.View
import app.morphe.extension.shared.utils.Logger
import app.morphe.extension.shared.utils.StringRef
import app.morphe.extension.shared.utils.Utils
import app.morphe.extension.youtube.patches.video.PlaybackSpeedValues
import app.morphe.extension.youtube.settings.Settings
import app.morphe.extension.youtube.shared.PlayerControlButton
import app.morphe.extension.youtube.shared.RootView.isAdProgressTextVisible
import app.morphe.extension.youtube.shared.VideoInformation
import app.morphe.extension.youtube.utils.VideoUtils
import app.morphe.extension.youtube.videoplayer.PlayerIcons

@Suppress("unused")
object PlaybackSpeedDialogButton {
    private var instance: PlayerControlButton? = null
    private var styledIcon: Drawable? = null
    private var originalDescription: CharSequence? = null
    private var displayedSpeed: Float? = null
    private val refresh = Runnable { updateLabel() }

    init {
        VideoInformation.addOnPlaybackSpeedChangeListener {
            if (Settings.OVERLAY_BUTTON_SPEED_LABEL.get()) {
                Utils.runOnMainThreadNowOrLater(refresh)
            }
        }
    }

    /**
     * Injection point.
     */
    @JvmStatic
    fun initializeButton(controlsView: View) {
        try {
            instance = PlayerControlButton(
                controlsViewGroup = controlsView,
                imageViewButtonId = "revanced_playback_speed_dialog_button",
                buttonVisibility = { isButtonEnabled() },
                onClickListener = { view: View -> onClick(view) },
                onLongClickListener = { view: View ->
                    onLongClick(view)
                    true
                }
            )
            instance?.setStyledIcon("morphe_player_speed")
            val button = instance?.imageView() ?: return
            styledIcon = button.drawable
            originalDescription = button.contentDescription
            displayedSpeed = null
            updateLabel()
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
        if (visible) Utils.runOnMainThreadNowOrLater(refresh)
        instance?.setVisibilityImmediate(visible)
    }

    /**
     * injection point
     */
    @JvmStatic
    fun setVisibility(visible: Boolean, animated: Boolean) {
        if (visible) Utils.runOnMainThreadNowOrLater(refresh)
        instance?.setVisibility(visible, animated)
    }

    private fun updateLabel() {
        val speed = if (Settings.OVERLAY_BUTTON_SPEED_LABEL.get()) VideoInformation.getPlaybackSpeed() else null
        if (speed == displayedSpeed) return

        val button = instance?.imageView() ?: return
        if (speed == null) {
            button.setImageDrawable(styledIcon)
            button.contentDescription = originalDescription
        } else {
            val label = PlaybackSpeedValues.overlayLabel(speed)
            // Replace rather than mutate: the player's shadow wrapper caches the rendered icon.
            button.setImageDrawable(SpeedLabel(label, button.resources.displayMetrics.density))
            PlayerControlButton.applyIconShadow(button)
            button.contentDescription = StringRef.str("revanced_overlay_button_speed_label_current", label)
        }
        displayedSpeed = speed
    }

    private class SpeedLabel(private val label: String, density: Float) : Drawable() {
        private val maxSize = 16f * density
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            val bold = PlayerIcons.name("morphe_player_speed").endsWith("_bold")
            typeface = Typeface.create("sans-serif-condensed", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

        override fun onBoundsChange(bounds: Rect) {
            if (bounds.isEmpty) return

            // Reserve the same width for every standard preset, including two decimal places.
            paint.textSize = minOf(maxSize, bounds.height().toFloat())
            val width = maxOf(paint.measureText("8.88x"), paint.measureText(label))
            paint.textSize *= minOf(1f, bounds.width() * 0.9f / width)
        }

        override fun draw(canvas: Canvas) {
            val baseline = bounds.exactCenterY() - (paint.ascent() + paint.descent()) / 2f
            canvas.drawText(label, bounds.exactCenterX(), baseline, paint)
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
            invalidateSelf()
        }

        override fun setColorFilter(filter: ColorFilter?) {
            paint.colorFilter = filter
            invalidateSelf()
        }

        @Deprecated("Deprecated in Android")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }

    private fun isButtonEnabled(): Boolean {
        return Settings.OVERLAY_BUTTON_SPEED_DIALOG.get()
                && !isAdProgressTextVisible()
    }

    private fun onClick(view: View) {
        VideoUtils.showPlaybackSpeedDialog(view.context, Settings.OVERLAY_BUTTON_SPEED_DIALOG_TYPE)
    }

    private fun onLongClick(view: View) {
        if (!Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED.get() ||
            VideoInformation.getPlaybackSpeed() == Settings.DEFAULT_PLAYBACK_SPEED.get()
        ) {
            VideoInformation.overridePlaybackSpeed(1.0f)
            Utils.showToastShort(
                StringRef.str(
                    "revanced_overlay_button_speed_dialog_reset",
                    "1.0"
                )
            )
        } else {
            val defaultSpeed = Settings.DEFAULT_PLAYBACK_SPEED.get()
            VideoInformation.overridePlaybackSpeed(defaultSpeed)
            Utils.showToastShort(
                StringRef.str(
                    "revanced_overlay_button_speed_dialog_reset",
                    defaultSpeed
                )
            )
        }
    }
}