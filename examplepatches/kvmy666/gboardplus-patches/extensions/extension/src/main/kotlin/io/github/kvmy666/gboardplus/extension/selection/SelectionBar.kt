package io.github.kvmy666.gboardplus.extension.selection

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.glyph.GlyphTable
import io.github.kvmy666.gboardplus.extension.glyph.GlyphViews

/**
 * The shared OLED-dark tokens of the module's toolbar, selection bar and alert
 * (`GboardPlusHook.kt:1717-1750`), so the two floating surfaces keep one visual language.
 */
internal object GbpUi {
    val SURFACE = AndroidColor.parseColor("#191921")
    val ELEVATED = AndroidColor.parseColor("#23232E")
    val ACCENT = AndroidColor.parseColor("#7C8AFF")
    val TEXT = AndroidColor.parseColor("#ECECF1")
    val TEXT_DIM = AndroidColor.parseColor("#9A9AB0")
    val DIVIDER = AndroidColor.parseColor("#2A2A36")
    val RIPPLE = AndroidColor.parseColor("#33FFFFFF")

    /** Solid rounded rectangle. */
    fun roundRect(color: Int, radius: Float, strokeColor: Int? = null, strokeWidthPx: Int = 0) =
        GradientDrawable().apply {
            cornerRadius = radius
            setColor(color)
            if (strokeColor != null && strokeWidthPx > 0) setStroke(strokeWidthPx, strokeColor)
        }

    /** Ripple over an optional rounded base, clipped to the same radius. */
    fun ripple(baseColor: Int?, radius: Float): RippleDrawable {
        val content = baseColor?.let { roundRect(it, radius) }
        val mask = roundRect(AndroidColor.WHITE, radius)
        return RippleDrawable(ColorStateList.valueOf(RIPPLE), content, mask)
    }

    /** Contrast tint for icons: light glyph on dark keyboards, dark glyph on light ones. */
    fun toolbarIconTint(context: Context): Int {
        val night = (context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        return if (night) 0xFFE6E1E5.toInt() else 0xFF49454F.toInt()
    }
}

/**
 * Floating Cut/Copy/Paste/All bar, rendered by the keyboard itself and driven entirely
 * through the InputConnection + clipboard.
 *
 * Port of the module's `showSelectionMenu` (`GboardPlusHook.kt:1761-1906`): one popup at a
 * time, a draggable grip whose offsets persist across opens, non-focusable so the target
 * editor keeps focus and its selection, and ≥44dp touch targets. Icon mode uses the shared
 * [GlyphViews]/[GlyphTable] sites; emoji mode is the module's own look.
 */
object SelectionBar {
    internal const val TAG_GRIP = "gbp_selection_grip"
    internal const val TAG_CUT = "gbp_selection_cut"
    internal const val TAG_COPY = "gbp_selection_copy"
    internal const val TAG_PASTE = "gbp_selection_paste"
    internal const val TAG_ALL = "gbp_selection_all"

    @Volatile
    private var popup: PopupWindow? = null

    // Last drag position of the floating bar (null = default placement). Persisted across
    // opens so the bar reappears where the user left it.
    @Volatile
    private var offX: Int? = null

    @Volatile
    private var offY: Int? = null

    /** The single detach listener added to the toolbar anchor for the live popup. */
    @Volatile
    private var attachListener: View.OnAttachStateChangeListener? = null

    @Volatile
    private var attachAnchor: View? = null

    private fun removeAttachListener() {
        val listener = attachListener
        val anchor = attachAnchor
        attachListener = null
        attachAnchor = null
        if (listener != null && anchor != null) {
            try {
                anchor.removeOnAttachStateChangeListener(listener)
            } catch (t: Throwable) {
                logOnce("detach-remove", t)
            }
        }
    }

    /** Test seam: the live popup, so a test can drive dismissal without exposing the field. */
    internal fun popupForTest(): PopupWindow? = popup

    @JvmStatic
    fun show(context: Context, service: InputMethodService, anchor: View) {
        try {
            // One bar at a time.
            try {
                popup?.dismiss()
            } catch (t: Throwable) {
                logOnce("dismiss", t)
            }
            popup = null
            removeAttachListener()

            var ref: PopupWindow? = null
            val bar = buildContent(
                context = context,
                service = service,
                anchor = anchor,
                move = { x, y ->
                    try {
                        ref?.update(x, y, -1, -1)
                    } catch (t: Throwable) {
                        logOnce("move", t)
                    }
                },
                dismiss = {
                    try {
                        ref?.dismiss()
                    } catch (t: Throwable) {
                        logOnce("dismiss", t)
                    }
                },
            )
            val p = PopupWindow(
                bar,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                false,
            ).apply {
                setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
                elevation = 12f * context.resources.displayMetrics.density
                isOutsideTouchable = true
                isClippingEnabled = false
            }
            ref = p
            popup = p
            p.setOnDismissListener {
                if (popup === p) {
                    popup = null
                    removeAttachListener()
                }
            }

            // Dismiss on detach: the anchor (the toolbar) goes away with the input view.
            val listener = object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {}
                override fun onViewDetachedFromWindow(v: View) {
                    try {
                        p.dismiss()
                    } catch (t: Throwable) {
                        logOnce("detach", t)
                    }
                    if (attachListener === this) removeAttachListener()
                }
            }
            attachListener = listener
            attachAnchor = anchor
            anchor.addOnAttachStateChangeListener(listener)

            anchor.post {
                try {
                    p.showAtLocation(
                        anchor,
                        Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                        offX ?: 0,
                        offY ?: (anchor.height + (8f * context.resources.displayMetrics.density).toInt()),
                    )
                } catch (t: Throwable) {
                    logOnce("show", t)
                }
            }
        } catch (t: Throwable) {
            logOnce("build", t)
        }
    }

    /**
     * Build the bar content without showing it, so Robolectric can assert the chips and the
     * two glyph modes. [move] applies a drag offset to the popup; [dismiss] closes it.
     */
    internal fun buildContent(
        context: Context,
        service: InputMethodService,
        anchor: View,
        move: (Int, Int) -> Unit,
        dismiss: () -> Unit,
    ): LinearLayout {
        val dp = context.resources.displayMetrics.density
        val useIcons = GbpPrefs.bool(context, "toolbar_use_icons")
        val radius = 18f * dp

        val bar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GbpUi.roundRect(GbpUi.SURFACE, radius, GbpUi.DIVIDER, (1f * dp).toInt())
            clipToOutline = true
            setPadding((4f * dp).toInt(), (4f * dp).toInt(), (6f * dp).toInt(), (4f * dp).toInt())
        }

        fun clip(): ClipboardManager? =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager

        fun selectedText(): CharSequence? =
            service.currentInputConnection?.getSelectedText(0)

        // ── Drag handle ── grip the bar and move it anywhere on screen.
        var curX = offX ?: 0
        var curY = offY ?: (anchor.height + (8f * dp).toInt())
        val gripGlyph = glyph("selection.grip")
        val handle: View = if (useIcons) {
            GlyphViews.iconView(
                context, gripGlyph.drawable, gripGlyph.emoji, GbpUi.TEXT_DIM, (20f * dp).toInt(),
            ).apply {
                minimumWidth = (28f * dp).toInt()
                minimumHeight = (48f * dp).toInt()
                setPadding((4f * dp).toInt(), 0, (4f * dp).toInt(), 0)
            }
        } else {
            TextView(context).apply {
                text = gripGlyph.emoji
                textSize = 16f
                setTextColor(GbpUi.TEXT_DIM)
                gravity = Gravity.CENTER
                minWidth = (28f * dp).toInt()
                minHeight = (48f * dp).toInt()
                setPadding((4f * dp).toInt(), 0, (4f * dp).toInt(), 0)
            }
        }
        handle.tag = TAG_GRIP
        var downRawX = 0f
        var downRawY = 0f
        var startX = 0
        var startY = 0
        handle.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = e.rawX
                    downRawY = e.rawY
                    startX = curX
                    startY = curY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    curX = startX + (e.rawX - downRawX).toInt()
                    curY = startY - (e.rawY - downRawY).toInt()
                    move(curX, curY)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    offX = curX
                    offY = curY
                    true
                }
                else -> false
            }
        }
        bar.addView(
            handle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        fun item(site: String, tag: String, label: String, onClick: () -> Unit) {
            val glyph = glyph(site)
            val chip = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                minimumWidth = (54f * dp).toInt()
                minimumHeight = (48f * dp).toInt() // CRITICAL: ≥44dp touch target
                setPadding((8f * dp).toInt(), (6f * dp).toInt(), (8f * dp).toInt(), (6f * dp).toInt())
                background = GbpUi.ripple(null, 12f * dp)
                this.tag = tag
            }
            if (useIcons) {
                chip.addView(
                    GlyphViews.iconView(
                        context, glyph.drawable, glyph.emoji, GbpUi.TEXT, (20f * dp).toInt(),
                    ),
                )
            } else {
                chip.addView(TextView(context).apply {
                    text = glyph.emoji
                    textSize = 17f
                    gravity = Gravity.CENTER
                })
            }
            chip.addView(TextView(context).apply {
                text = label
                setTextColor(GbpUi.TEXT)
                textSize = 11f
                gravity = Gravity.CENTER
                isSingleLine = true
                setPadding(0, (2f * dp).toInt(), 0, 0)
            })
            chip.setOnClickListener {
                chip.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                try {
                    onClick()
                } catch (t: Throwable) {
                    logOnce("action", t)
                }
            }
            bar.addView(
                chip,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ),
            )
        }

        item("selection.cut", TAG_CUT, "Cut") {
            val ic = service.currentInputConnection
            val s = selectedText()
            if (ic != null && !s.isNullOrEmpty()) {
                clip()?.setPrimaryClip(ClipData.newPlainText("", s))
                ic.commitText("", 1) // replace selection with nothing = delete
            }
            dismiss()
        }
        item("selection.copy", TAG_COPY, "Copy") {
            val s = selectedText()
            if (!s.isNullOrEmpty()) clip()?.setPrimaryClip(ClipData.newPlainText("", s))
            dismiss()
        }
        item("selection.paste", TAG_PASTE, "Paste") {
            val ic = service.currentInputConnection
            val t = clip()?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)
            if (ic != null && !t.isNullOrEmpty()) ic.commitText(t, 1)
            dismiss()
        }
        item("selection.all", TAG_ALL, "All") {
            service.currentInputConnection?.performContextMenuAction(android.R.id.selectAll)
            // keep the bar open so the user can immediately Cut/Copy the whole field
        }

        return bar
    }

    private fun glyph(site: String): GlyphTable.Glyph =
        GlyphTable.sites.first { it.site == site }

    private fun logOnce(what: String, t: Throwable) {
        GbpLog.once("selection:$what:${t.javaClass.name}", "selection bar $what failed: ${t.javaClass.simpleName}")
    }
}
