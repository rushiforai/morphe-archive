package io.github.kvmy666.gboardplus.extension.glyph

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * An ImageView that plays its one-shot animated icon when the finger goes down, then behaves
 * exactly like an ImageView. No click listener is added, so a host's click/drag handling stays
 * untouched — the animation rides the existing touch stream.
 */
class GlyphIconView(context: Context) : ImageView(context) {
    var oneShot: Drawable? = null

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            (oneShot as? Animatable)?.let { if (!it.isRunning) it.start() }
        }
        return super.dispatchTouchEvent(event)
    }
}

/**
 * Shared loading/rendering for the injected Lucide glyphs: static in a chip, animated on a
 * toolbar button.
 *
 * `name == null` is emoji mode and returns the original emoji TextView byte-for-byte. A name that
 * does not resolve also falls back to the emoji, so a missing resource can never blank a slot.
 */
object GlyphViews {

    fun load(context: Context, name: String, tint: Int): Drawable? =
        GlyphResolver.resolve(context, name, tint)

    /**
     * An icon when [name] is non-null and resolves; otherwise the emoji TextView.
     * Emoji mode passes name=null, so its look is byte-for-byte the old one.
     */
    @JvmStatic
    fun iconView(
        context: Context,
        name: String?,
        emoji: String,
        tint: Int,
        sizePx: Int,
        animate: Boolean = false,
    ): View {
        if (name != null) {
            val drawable = load(context, name, tint)
            if (drawable != null) {
                val view = if (animate) GlyphIconView(context) else ImageView(context)
                if (view is GlyphIconView) {
                    view.oneShot = load(context, GlyphTable.avdName(name), tint)
                }
                view.setImageDrawable(drawable)
                view.scaleType = ImageView.ScaleType.CENTER_INSIDE
                view.layoutParams = LinearLayout.LayoutParams(sizePx, sizePx)
                return view
            }
        }
        return TextView(context).apply {
            text = emoji
            textSize = 18f
            gravity = Gravity.CENTER
            setBackgroundColor(Color.TRANSPARENT)
        }
    }

    /**
     * Horizontal "icon + label" chip. In emoji mode the label keeps the emoji prefix so the
     * surface looks as it does today; [Chip.setLabel] keeps that prefix when the text changes
     * (sort mode, delete counts).
     */
    class Chip(
        val root: LinearLayout,
        val label: TextView,
        private val emojiPrefix: String?,
        private val useEmoji: Boolean,
    ) {
        fun setLabel(text: String) {
            label.text = if (useEmoji) "$emojiPrefix  $text" else text
        }
    }

    @JvmStatic
    fun chip(
        context: Context,
        name: String?,
        emoji: String,
        text: String,
        tint: Int,
        iconPx: Int,
        textSp: Float,
    ): Chip {
        val dp = context.resources.displayMetrics.density
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val label = TextView(context).apply {
            setTextColor(tint)
            textSize = textSp
        }
        if (name != null) {
            root.addView(
                iconView(context, name, emoji, tint, iconPx),
                LinearLayout.LayoutParams(iconPx, iconPx).apply { marginEnd = (5f * dp).toInt() },
            )
            label.text = text
        } else {
            label.text = "$emoji  $text"
        }
        root.addView(
            label,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        return Chip(root, label, if (name == null) emoji else null, name == null)
    }
}
