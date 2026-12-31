package io.github.kvmy666.gboardplus.extension.settings

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.widget.Switch
import kotlin.math.roundToInt

/**
 * A 52x32dp track + 24dp thumb switch that replaces the legacy `Switch` artwork.
 *
 * It still **is** an `android.widget.Switch` (and therefore a `CompoundButton`), so existing casts,
 * `isChecked`, `performClick()` and `setOnCheckedChangeListener` keep working. Only [onMeasure] and
 * [onDraw] are replaced: the platform switch's own track/thumb are never drawn. Colors come from the
 * settings palette, so dark and light stay on the brand tones.
 */
class MaterialSwitch(
    context: Context,
    private val trackOn: Int,
    private val trackOff: Int,
    private val thumbOn: Int,
    private val thumbOff: Int,
) : Switch(context) {

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        background = null
        setPadding(0, 0, 0, 0)
        showText = false
        minimumWidth = 0
        minimumHeight = 0
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            resolveSize(dp(52), widthMeasureSpec),
            resolveSize(dp(32), heightMeasureSpec),
        )
    }

    override fun setChecked(checked: Boolean) {
        super.setChecked(checked)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (width == 0 || height == 0) return
        val width = width.toFloat()
        val height = height.toFloat()

        trackPaint.color = if (isChecked) trackOn else trackOff
        val radius = height / 2f
        canvas.drawRoundRect(0f, 0f, width, height, radius, radius, trackPaint)

        val thumbDiameter = dp(24).toFloat()
        val inset = (height - thumbDiameter) / 2f
        val centerX = if (isChecked) {
            width - inset - thumbDiameter / 2f
        } else {
            inset + thumbDiameter / 2f
        }
        thumbPaint.color = if (isChecked) thumbOn else thumbOff
        canvas.drawCircle(centerX, height / 2f, thumbDiameter / 2f, thumbPaint)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).roundToInt()
}
