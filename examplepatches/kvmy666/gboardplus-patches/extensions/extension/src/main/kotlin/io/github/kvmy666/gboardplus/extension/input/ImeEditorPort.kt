package io.github.kvmy666.gboardplus.extension.input

import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.view.KeyEvent
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import io.github.kvmy666.gboardplus.extension.GbpLog

/**
 * [EditorPort] over the running IME's [InputMethodService.currentInputConnection].
 *
 * Port of the module's `ImsEditorPort` (`GboardPlusHook.kt:480-576`). Every method is a
 * one-to-one InputConnection call; all normalisation stays in [CaretMath].
 *
 * The static build has no `setInputConnection` hook (the framework has no such method), so
 * the module's `rawIc ?: currentInputConnection` fallback always takes the
 * `currentInputConnection` branch here.
 *
 * Each catch logs one content-free line (class name only) and reports a refusal; the host
 * keyboard must keep working.
 */
class ImeEditorPort(
    private val service: InputMethodService,
    override val isMultiLine: Boolean,
) : EditorPort {

    /** `rawIc ?: service.currentInputConnection`; the static build has no raw IC writer. */
    private fun ic(): InputConnection? = try {
        service.currentInputConnection
    } catch (t: Throwable) {
        logOnce("current", t)
        null
    }

    override fun extractedText(): EditorPort.ExtractedRaw? {
        val ic = ic() ?: return null
        return try {
            val ext = ic.getExtractedText(ExtractedTextRequest().apply { token = 0 }, 0)
                ?: return null
            EditorPort.ExtractedRaw(
                text = ext.text?.toString(),
                startOffset = ext.startOffset,
                selectionStart = ext.selectionStart,
                selectionEnd = ext.selectionEnd,
                partialStartOffset = ext.partialStartOffset,
                partialEndOffset = ext.partialEndOffset,
            )
        } catch (t: Throwable) {
            logOnce("extracted", t)
            null
        }
    }

    override fun surroundingText(before: Int, after: Int): EditorPort.SurroundingRaw? {
        val ic = ic() ?: return null
        return try {
            val st = ic.getSurroundingText(before, after, 0) ?: return null
            EditorPort.SurroundingRaw(
                text = st.text?.toString(),
                offset = st.offset,
                selectionStart = st.selectionStart,
                selectionEnd = st.selectionEnd,
            )
        } catch (t: Throwable) {
            logOnce("surrounding", t)
            null
        }
    }

    override fun textBeforeCursor(n: Int): String? {
        val ic = ic() ?: return null
        return try {
            ic.getTextBeforeCursor(n, 0)?.toString()
        } catch (t: Throwable) {
            logOnce("before", t)
            null
        }
    }

    override fun textAfterCursor(n: Int): String? {
        val ic = ic() ?: return null
        return try {
            ic.getTextAfterCursor(n, 0)?.toString()
        } catch (t: Throwable) {
            logOnce("after", t)
            null
        }
    }

    override fun setSelection(anchor: Int, active: Int): Boolean {
        val ic = ic() ?: return false
        return try {
            ic.finishComposingText()
            ic.setSelection(anchor, active)
        } catch (t: Throwable) {
            logOnce("selection", t)
            false
        }
    }

    override fun sendDpad(keyCode: Int, shift: Boolean): Boolean {
        val ic = ic() ?: return false
        return try {
            val now = SystemClock.uptimeMillis()
            if (!shift) {
                ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
                ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
            } else {
                fun ev(action: Int, code: Int, meta: Int) =
                    KeyEvent(now, now, action, code, 0, meta)
                ic.sendKeyEvent(ev(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, 0))
                ic.sendKeyEvent(ev(KeyEvent.ACTION_DOWN, keyCode,
                    KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON))
                ic.sendKeyEvent(ev(KeyEvent.ACTION_UP, keyCode,
                    KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON))
                ic.sendKeyEvent(ev(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0))
            }
            true
        } catch (t: Throwable) {
            logOnce("dpad", t)
            false
        }
    }

    override fun selectedText(): String? {
        val ic = ic() ?: return null
        return try {
            ic.getSelectedText(0)?.toString()
        } catch (t: Throwable) {
            logOnce("selected", t)
            null
        }
    }

    private fun logOnce(what: String, t: Throwable) {
        GbpLog.once(
            "editorport:$what:${t.javaClass.name}",
            "editor port $what failed: ${t.javaClass.simpleName}",
        )
    }
}
