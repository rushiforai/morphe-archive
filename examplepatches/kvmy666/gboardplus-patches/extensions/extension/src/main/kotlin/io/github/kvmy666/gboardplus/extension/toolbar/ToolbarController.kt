package io.github.kvmy666.gboardplus.extension.toolbar

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.inputmethod.ExtractedTextRequest
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.GbpRuntime
import io.github.kvmy666.gboardplus.extension.clipimg.ClipImageFeature
import io.github.kvmy666.gboardplus.extension.glyph.GlyphTable
import io.github.kvmy666.gboardplus.extension.glyph.GlyphViews
import io.github.kvmy666.gboardplus.extension.input.ImeEditorPort
import io.github.kvmy666.gboardplus.extension.selection.GbpUi
import io.github.kvmy666.gboardplus.extension.selection.SelectionBar
import io.github.kvmy666.gboardplus.extension.settings.GbpSettingsHost
import io.github.kvmy666.gboardplus.extension.shake.ShakeController
import io.github.kvmy666.gboardplus.extension.trackpad.TrackpadController
import io.github.kvmy666.gboardplus.extension.trackpad.TrackpadHapticsImpl
import io.github.kvmy666.gboardplus.extension.trackpad.TrackpadState
import io.github.kvmy666.gboardplus.extension.undo.UndoEngine
import io.github.kvmy666.gboardplus.extension.vault.ClipboardCapture
import io.github.kvmy666.gboardplus.extension.vault.ClipboardDatabase
import io.github.kvmy666.gboardplus.extension.vault.VaultPopup

/**
 * Toolbar injection for the static Gboard+ build, ported from the module's `hookSetInputView` and
 * `buildToolbar` (`GboardPlusHook.kt:1155-1293`, `:1395-1709`).
 *
 * The smali `setInputView` override calls [onSetInputView] after `super`, so the keyboard view is
 * already in its frame. The toolbar is added inside the `keyboard-base-area` content LinearLayout
 * (never around the full-screen `InputView`), letting Gboard resize its window the way it does for
 * the emoji picker.
 *
 * P2 button order: Clipboard, Select, Cursor left/right, Undo, Shortcut, Paste. The trackpad and
 * select-mode buttons stay with the selection controls. Emoji mode is the original look; icon mode (opt-in via
 * `toolbar_use_icons`) renders [GlyphViews] with the [GlyphTable] drawables and no text labels.
 *
 * Every entry point is guarded and content-free: no clipboard or editor text is logged, only class
 * names, counts and dimensions.
 */
object ToolbarController {
    /**
     * The LSPosed module's toolbar tag. The module injects its bar inside the same
     * `keyboard-base-area` content LinearLayout and sets this tag (`GboardPlusHook.kt:1157`,
     * `:1227`). Its hook is an `afterHookedMethod` on `InputMethodService.setInputView`; the
     * static build's added `pbk.setInputView` calls `invoke-super` and then
     * `ExtensionHooks.onSetInputView` (P1 pattern). So when the module is active and enabled its
     * bar is already a descendant of the incoming InputView before this runs; when the module is
     * active but its toolbar pref is off it injects nothing.
     */
    private const val MODULE_TOOLBAR_TAG = "gbp_kb_toolbar"

    /**
     * The extension's own toolbar tag. It must differ from [MODULE_TOOLBAR_TAG]: with the shared
     * P2 tag, "the module's bar is present" and "our bar is already present on a second
     * setInputView call" are indistinguishable, so coexistence could not be detected.
     */
    private const val TOOLBAR_TAG = "gbp_morphe_toolbar"

    /** The module's selected-pill tint (`UI.ACCENT_BG`); GbpUi carries the stroke token. */
    private const val ACCENT_BG = 0x332E3BFF

    /** Post-super hook for the `setInputView(View)` override added by `P0ImeOverridesPatch`. */
    @JvmStatic
    fun onSetInputView(service: InputMethodService, view: View?) {
        try {
            val context = service.applicationContext ?: return
            if (!GbpPrefs.bool(context, "keyboard_enhancer_enabled")) return

            val kbView = view as? ViewGroup ?: return

            // The module's after-hook already ran on this InputView, so its bar is a descendant
            // of this tree. Never remove or mutate it: stand down and let the module own the bar.
            // Module active with its toolbar pref off injects nothing, so the own bar builds.
            if (kbView.findViewWithTag<View>(MODULE_TOOLBAR_TAG) != null) {
                GbpLog.once("coexist:module", "coexist:module toolbar present, standing down")
                return
            }

            // Gboard calls setInputView more than once on the same view (pbk.smali:4646, :16478);
            // the tag makes the second call a no-op.
            if (kbView.findViewWithTag<View>(TOOLBAR_TAG) != null) return

            val contentLayout = findKeyboardContentLayout(kbView)
            if (contentLayout == null) {
                logHierarchyOnce(kbView)
                return
            }

            // The module registers capture after the master gate and before building the bar.
            // The bar is still built when the vault is unavailable; the click re-checks.
            val db = GbpRuntime.ensureVault(context)
            if (db != null) ClipboardCapture.ensureRegistered(context, db)

            val density = context.resources.displayMetrics.density
            val heightMultiplier = GbpPrefs.float(context, "toolbar_height_multiplier")
            val buttonMultiplier = GbpPrefs.float(context, "toolbar_button_multiplier")
            val initialHeight = (44f * density).toInt()

            val toolbar = buildToolbar(context, service, buttonMultiplier)
            toolbar.tag = TOOLBAR_TAG
            toolbar.setBackgroundColor(Color.TRANSPARENT)

            contentLayout.addView(
                toolbar,
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, initialHeight)
            )

            // The shake-undo alert anchors to the toolbar; register it as soon as it exists.
            ShakeController.onToolbarReady(service, toolbar)

            contentLayout.post {
                try {
                    val referenceHeight = findEnterKeyHeight(kbView)
                    val toolbarHeight = ToolbarPolicy.toolbarHeightPx(
                        referenceHeight,
                        heightMultiplier,
                        density,
                        initialHeight
                    )
                    toolbar.layoutParams = toolbar.layoutParams.also { it.height = toolbarHeight }

                    val emojiSp = ToolbarPolicy.glyphSp(buttonMultiplier, toolbarHeight, density)
                    for (i in 0 until toolbar.childCount) {
                        val child = toolbar.getChildAt(i)
                        if (child is TextView) child.textSize = emojiSp
                    }
                    GbpLog.once(
                        "toolbar:size",
                        "toolbar h=$toolbarHeight ref=$referenceHeight buttons=${toolbar.childCount}"
                    )
                } catch (t: Throwable) {
                    GbpLog.once("toolbar:size:error", "toolbar size failed ${t.javaClass.simpleName}")
                }
            }
        } catch (t: Throwable) {
            GbpLog.once("toolbar:inject", "toolbar injection failed ${t.javaClass.simpleName}")
        }
    }

    /**
     * InputView → FrameLayout(tag contains `keyboard-base-area`) → first non-GONE LinearLayout.
     * A direct port of `findKeyboardContentLayout` (`GboardPlusHook.kt:1278-1293`).
     */
    private fun findKeyboardContentLayout(inputView: ViewGroup): LinearLayout? {
        for (i in 0 until inputView.childCount) {
            val child = inputView.getChildAt(i)
            val tag = child.tag?.toString() ?: ""
            if (tag.contains("keyboard-base-area") && child is ViewGroup) {
                for (j in 0 until child.childCount) {
                    val grandchild = child.getChildAt(j)
                    if (grandchild is LinearLayout && grandchild.visibility != View.GONE) {
                        return grandchild
                    }
                }
            }
        }
        return null
    }

    /**
     * Emit a bounded tree (class/size/id, depth ≤ 5) once per process when the content layout is
     * missing. The module logged the full tree; this caps it so one failure cannot flood the ring.
     */
    private fun logHierarchyOnce(root: View) {
        if (!GbpLog.once("toolbar:hierarchy", "toolbar content layout not found")) return
        var budget = 40
        fun walk(view: View, depth: Int) {
            if (depth > 5 || budget <= 0) return
            budget--
            GbpLog.log(
                "toolbar tree ${"  ".repeat(depth)}${view.javaClass.simpleName} " +
                    "${view.measuredWidth}x${view.measuredHeight} id=${view.id}"
            )
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) {
                    if (budget <= 0) break
                    walk(view.getChildAt(i), depth + 1)
                }
            }
        }
        walk(root, 0)
    }

    /**
     * Recursively locate the Enter key by its content description and return its measured height.
     * Port of `findEnterKeyHeight` (`GboardPlusHook.kt:3442-3458`); no per-node logging.
     */
    private fun findEnterKeyHeight(root: View): Int {
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                val child = root.getChildAt(i)
                val cd = child.contentDescription?.toString() ?: ""
                if (cd.contains("return", ignoreCase = true) ||
                    cd.contains("enter", ignoreCase = true) ||
                    cd.contains("done", ignoreCase = true)
                ) {
                    return child.measuredHeight
                }
                val result = findEnterKeyHeight(child)
                if (result > 0) return result
            }
        }
        return 0
    }

    /**
     * Build the horizontal, centred, transparent button bar. Emoji mode keeps the module's
     * [TextView] glyphs (18sp); icon mode renders [GlyphViews] with the animated companion and
     * adds no text labels.
     */
    private fun buildToolbar(
        context: Context,
        service: InputMethodService,
        buttonMultiplier: Float
    ): LinearLayout {
        val toolbar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.TRANSPARENT)
        }

        val density = context.resources.displayMetrics.density
        val buttonSize = ToolbarPolicy.buttonSizePx(density, buttonMultiplier)
        val useIcons = GbpPrefs.bool(context, "toolbar_use_icons")
        val iconTint = GbpUi.toolbarIconTint(context)

        fun glyph(site: String): GlyphTable.Glyph =
            GlyphTable.toolbar.first { it.site == site }

        fun makeButton(site: String): View {
            val g = glyph(site)
            if (useIcons) {
                val view = GlyphViews.iconView(
                    context = context,
                    name = g.drawable,
                    emoji = g.emoji,
                    tint = iconTint,
                    sizePx = buttonSize,
                    animate = true,
                )
                if (view is ImageView) {
                    val pad = (8f * density).toInt()
                    view.setPadding(pad, pad, pad, pad)
                    view.setBackgroundColor(Color.TRANSPARENT)
                    // Icon buttons must stay clickable/focusable so gestures keep their events.
                    view.isClickable = true
                    view.isFocusable = true
                }
                return view
            }
            return TextView(context).apply {
                text = g.emoji
                textSize = 18f // resized after measurement to follow the bar
                gravity = Gravity.CENTER
                setBackgroundColor(Color.TRANSPARENT)
            }
        }

        fun add(view: View) {
            toolbar.addView(
                view,
                LinearLayout.LayoutParams(buttonSize, LinearLayout.LayoutParams.MATCH_PARENT)
            )
        }

        // Button 1 — Clipboard 📋, long-press haptic, opens the vault.
        if (GbpPrefs.bool(context, "btn_clipboard_enabled")) {
            val button = makeButton("toolbar.clipboard")
            button.setOnClickListener {
                try {
                    button.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    val db = GbpRuntime.ensureVault(context)
                    if (db != null) VaultPopup.show(context, service, toolbar, db)
                } catch (t: Throwable) {
                    logOnce("clipboard", t)
                }
            }
            button.setOnLongClickListener {
                try {
                    button.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    GbpSettingsHost.open(service)
                } catch (t: Throwable) {
                    logOnce("clipboard:settings", t)
                }
                true
            }
            add(button)
        }

        // Button 2 — Select ✂️ (tap = last word, long-press = all), then the floating bar.
        if (GbpPrefs.bool(context, "btn_selectall_enabled")) {
            val button = makeButton("toolbar.select")
            val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()
            val handler = Handler(Looper.getMainLooper())
            var longPressFired = false

            button.setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        longPressFired = false
                        handler.postDelayed({
                            longPressFired = true
                            button.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            try {
                                val ic = service.currentInputConnection
                                if (ic != null) {
                                    ic.performContextMenuAction(android.R.id.selectAll)
                                    SelectionBar.show(context, service, toolbar)
                                }
                            } catch (t: Throwable) {
                                logOnce("select:long", t)
                            }
                        }, longPressTimeout)
                    }
                    MotionEvent.ACTION_UP -> {
                        handler.removeCallbacksAndMessages(null)
                        if (!longPressFired) {
                            button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            try {
                                selectLastWordOrShow(context, service, toolbar)
                            } catch (t: Throwable) {
                                logOnce("select:tap", t)
                            }
                        }
                    }
                    MotionEvent.ACTION_CANCEL -> handler.removeCallbacksAndMessages(null)
                }
                true
            }
            add(button)
        }

        // Button 3 — Cursor left ⬅️ and right ➡️ (tap = word, long-press = start/end).
        if (GbpPrefs.bool(context, "btn_cursor_enabled")) {
            val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()

            fun makeCursorButton(site: String, forward: Boolean): View {
                val button = makeButton(site)
                val handler = Handler(Looper.getMainLooper())
                var longFired = false
                button.setOnTouchListener { _, event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            longFired = false
                            handler.postDelayed({
                                longFired = true
                                button.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                try {
                                    val ic = service.currentInputConnection
                                    if (ic != null) {
                                        if (forward) {
                                            val req = ExtractedTextRequest().apply { token = 0 }
                                            val len = ic.getExtractedText(req, 0)?.text?.length ?: 0
                                            ic.setSelection(len, len)
                                        } else {
                                            ic.setSelection(0, 0)
                                        }
                                    }
                                } catch (t: Throwable) {
                                    logOnce("cursor:long", t)
                                }
                            }, longPressTimeout)
                        }
                        MotionEvent.ACTION_UP -> {
                            handler.removeCallbacksAndMessages(null)
                            if (!longFired) {
                                button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                moveCursorByWord(service, forward)
                            }
                        }
                        MotionEvent.ACTION_CANCEL -> handler.removeCallbacksAndMessages(null)
                    }
                    true
                }
                return button
            }

            add(makeCursorButton("toolbar.cursor_left", forward = false))
            add(makeCursorButton("toolbar.cursor_right", forward = true))
        }

        // Button 3a — Select mode 🖍️ (toggle).
        // Only meaningful with the trackpad, so it follows both toggles. While ON the stick
        // drags a selection instead of the bare caret: the grab offset stays anchored and the
        // moving caret extends the range. The button IS the state readout — dimmed when off,
        // lit as the module's accent tint + hairline pill when on.
        if (GbpPrefs.bool(context, "btn_trackpad_enabled") &&
            GbpPrefs.bool(context, "btn_selectmode_enabled")
        ) {
            val button = makeButton("toolbar.select_mode")
            val radius = 10f * density
            fun paint() {
                button.alpha = if (TrackpadState.selectModeOn) 1f else 0.45f
                button.background = if (TrackpadState.selectModeOn)
                    GbpUi.roundRect(ACCENT_BG, radius, GbpUi.ACCENT, (1f * density).toInt())
                else null
            }
            paint()
            button.setOnClickListener {
                try {
                    TrackpadState.selectModeOn = !TrackpadState.selectModeOn
                    TrackpadState.selAnchor = -1 // next grab re-anchors wherever the caret is
                    paint()
                    button.performHapticFeedback(
                        if (TrackpadState.selectModeOn) HapticFeedbackConstants.LONG_PRESS
                        else HapticFeedbackConstants.KEYBOARD_TAP
                    )
                    GbpLog.log("toolbar select mode ${if (TrackpadState.selectModeOn) "ON" else "OFF"}")
                } catch (t: Throwable) {
                    logOnce("selectmode", t)
                }
            }
            add(button)
        }

        // Button 3b — 2D Trackpad 🕹️ (free cursor control).
        // Press-and-hold + drag: X steps by grapheme via setSelection, Y is one line at a time
        // on a multi-line field (native DPAD + selection ack) or start/end on a single-line
        // field. The controller is recreated with the toolbar; the anchor/toggle/multi-line
        // state persists in [TrackpadState] so a rebuild does not lose the selection.
        if (GbpPrefs.bool(context, "btn_trackpad_enabled")) {
            val button = makeButton("toolbar.trackpad")
            val controller = TrackpadController(
                port = ImeEditorPort(service, TrackpadState.isMultiLine),
                haptics = TrackpadHapticsImpl(context),
                now = SystemClock::uptimeMillis,
                log = { event -> trackpadSummary(event) },
            )
            controller.selectMode = TrackpadState.selectModeOn
            controller.sensitivity = GbpPrefs.float(context, "trackpad_sensitivity")
            controller.persistedAnchor = TrackpadState.selAnchor
            controller.onRequestSelectionMenu = {
                try {
                    SelectionBar.show(context, service, toolbar)
                } catch (t: Throwable) {
                    logOnce("trackpad:menu", t)
                }
            }
            TrackpadState.controller = controller

            button.setOnTouchListener { view, event ->
                try {
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            controller.selectMode = TrackpadState.selectModeOn
                            controller.sensitivity = GbpPrefs.float(context, "trackpad_sensitivity")
                            controller.persistedAnchor = TrackpadState.selAnchor
                            controller.onDown(event.rawX, event.rawY)
                            // Keep the gesture ours — don't let the keyboard layout steal the drag.
                            view.parent?.requestDisallowInterceptTouchEvent(true)
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            controller.onMove(event.rawX, event.rawY)
                            true
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            view.parent?.requestDisallowInterceptTouchEvent(false)
                            controller.onUp()
                            TrackpadState.selAnchor = controller.persistedAnchor
                            true
                        }
                        else -> false
                    }
                } catch (t: Throwable) {
                    logOnce("trackpad:touch", t)
                    false
                }
            }
            add(button)
        }

        // Button 4 — Undo ↩️ (restore deleted text). Tap = undo one deletion.
        if (GbpPrefs.bool(context, "undo_button_enabled")) {
            val button = makeButton("toolbar.undo")
            button.setOnClickListener {
                try {
                    button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    UndoEngine.undo(service)
                } catch (t: Throwable) {
                    logOnce("undo", t)
                }
            }
            add(button)
        }

        // Button 5 — Shortcut ⭐ (tap = shortcut1, long-press = shortcut2).
        if (GbpPrefs.bool(context, "btn_shortcut_enabled")) {
            val button = makeButton("toolbar.shortcut")
            button.setOnClickListener {
                try {
                    button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    // In-process prefs are read at click time, so this is always the latest value.
                    val text = GbpPrefs.string(context, "shortcut_text_1")
                    if (text.isNotEmpty()) service.currentInputConnection?.commitText(text, 1)
                } catch (t: Throwable) {
                    logOnce("shortcut:1", t)
                }
            }
            button.setOnLongClickListener {
                try {
                    button.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    val text = GbpPrefs.string(context, "shortcut_text_2")
                    if (text.isNotEmpty()) service.currentInputConnection?.commitText(text, 1)
                } catch (t: Throwable) {
                    logOnce("shortcut:2", t)
                }
                true
            }
            add(button)
        }

        // Button 6 — Paste 📥 (image-first: newest vault image, else system clipboard text).
        if (GbpPrefs.bool(context, "btn_paste_enabled")) {
            val button = makeButton("toolbar.paste")
            button.setOnClickListener {
                try {
                    button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    val db = GbpRuntime.ensureVault(context)
                    val latest = db?.getAll(ClipboardDatabase.SortMode.NEWEST)?.firstOrNull()
                    if (latest != null && latest.isImage && ClipImageFeature.ensure(context)) {
                        if (ClipImageFeature.paste(service, latest)) return@setOnClickListener
                    }
                    val manager =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    val clip = manager?.primaryClip
                    val item = if (clip != null && clip.itemCount > 0) clip.getItemAt(0) else null
                    val text = item?.coerceToText(context)?.toString()
                    if (!text.isNullOrEmpty()) {
                        service.currentInputConnection?.commitText(text, 1)
                    }
                } catch (t: Throwable) {
                    logOnce("paste", t)
                }
            }
            add(button)
        }

        return toolbar
    }

    /** Select the last word (or keep an existing selection) and open the floating bar. */
    private fun selectLastWordOrShow(
        context: Context,
        service: InputMethodService,
        toolbar: View
    ) {
        val ic = service.currentInputConnection ?: return
        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            SelectionBar.show(context, service, toolbar)
            return
        }
        val before = ic.getTextBeforeCursor(200, 0)?.toString() ?: return
        val trimmed = before.trimEnd()
        val lastSpace = trimmed.lastIndexOf(' ').let { if (it == -1) trimmed.lastIndexOf('\n') else it }
        val wordStart = if (lastSpace == -1) 0 else lastSpace + 1
        val wordLen = trimmed.length - wordStart
        if (wordLen <= 0) return
        val req = ExtractedTextRequest().apply { token = 0 }
        val cursorPos = ic.getExtractedText(req, 0)?.selectionStart ?: before.length
        val selStart = cursorPos - (before.length - wordStart)
        val selEnd = cursorPos - (before.length - trimmed.length)
        if (selEnd > selStart) {
            ic.setSelection(selStart, selEnd)
            SelectionBar.show(context, service, toolbar)
        }
    }

    /** Port of `moveCursorByWord` (`GboardPlusHook.kt:1361-1389`). */
    private fun moveCursorByWord(service: InputMethodService, forward: Boolean) {
        try {
            val ic = service.currentInputConnection ?: return
            if (forward) {
                val after = ic.getTextAfterCursor(500, 0)?.toString() ?: return
                var i = 0
                while (i < after.length && after[i].isWhitespace()) i++
                while (i < after.length && !after[i].isWhitespace()) i++
                if (i > 0) {
                    val req = ExtractedTextRequest().apply { token = 0 }
                    val cursorPos = ic.getExtractedText(req, 0)?.selectionEnd ?: return
                    ic.setSelection(cursorPos + i, cursorPos + i)
                }
            } else {
                val before = ic.getTextBeforeCursor(500, 0)?.toString() ?: return
                var i = before.length
                while (i > 0 && before[i - 1].isWhitespace()) i--
                while (i > 0 && !before[i - 1].isWhitespace()) i--
                val req = ExtractedTextRequest().apply { token = 0 }
                val cursorPos = ic.getExtractedText(req, 0)?.selectionStart ?: return
                val newPos = cursorPos - (before.length - i)
                ic.setSelection(newPos, newPos)
            }
        } catch (t: Throwable) {
            logOnce("cursor:move", t)
        }
    }

    private fun logOnce(what: String, t: Throwable) {
        GbpLog.once("toolbar:$what:${t.javaClass.name}", "toolbar $what failed: ${t.javaClass.simpleName}")
    }

    /**
     * Production logger for the pure controller. The controller can emit a per-step string
     * for the JVM tests, but only the DOWN/UP summaries reach the device log: never one line
     * per MOVE, and never any editor text (lengths/offsets only).
     */
    private fun trackpadSummary(event: String) {
        if (event.startsWith("trackpad DOWN") || event.startsWith("trackpad UP")) {
            GbpLog.log(event)
        }
    }
}
