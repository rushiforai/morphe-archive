package io.github.kvmy666.gboardplus.extension.search

import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CorrectionInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.HandwritingGesture
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import android.view.inputmethod.InputContentInfo
import android.view.inputmethod.SurroundingText
import android.view.inputmethod.TextAttribute
import io.github.kvmy666.gboardplus.extension.GbpLog
import java.util.concurrent.Executor
import java.util.function.IntConsumer

/** `KeyEvent.COMBINING_ACCENT` (0x80000000), which is @hide in the public SDK. */
private const val COMBINING_ACCENT = Int.MIN_VALUE

/**
 * Process-wide state shared between the vault search UI and [SearchRedirectConnection].
 *
 * [editor] is the persistent `BaseInputConnection` backing the search field; it is set only
 * while search is open and cleared by [SearchGate.deactivate]. Nothing here holds clipboard,
 * search or editor text for longer than the redirect methods need it.
 */
object SearchState {
    @Volatile
    @JvmStatic
    var active: Boolean = false

    @Volatile
    @JvmStatic
    var editor: InputConnection? = null

    @Volatile
    @JvmStatic
    var onEdit: (() -> Unit)? = null
}

/**
 * Capture point for `InputMethodService.getCurrentInputConnection`, called from the added
 * `pbk.getCurrentInputConnection()` override.
 *
 * Reproduces the module's after-hook exactly: a thread-local unwrap lets the framework grant
 * see the real connection during `commitContent`; otherwise one wrapper is cached per
 * identical real connection and returned again on every call.
 */
object SearchGate {
    /** Set while a rich-content commit is in flight so the grant sees the real connection. */
    private val unwrap = ThreadLocal<Boolean>()

    @Volatile
    private var cachedReal: InputConnection? = null

    @Volatile
    private var cachedWrapper: SearchRedirectConnection? = null

    @JvmStatic
    fun onGetIc(service: InputMethodService, real: InputConnection?): InputConnection? {
        try {
            if (real == null) return null
            if (unwrap.get() == true) return real
            if (real is SearchRedirectConnection) return real
            val cached = cachedWrapper
            if (cached != null && cachedReal === real) return cached
            val wrapper = SearchRedirectConnection(real)
            cachedReal = real
            cachedWrapper = wrapper
            return wrapper
        } catch (t: Throwable) {
            GbpLog.once("search:gate", "search gate failed ${t.javaClass.simpleName}")
            return real
        }
    }

    @JvmStatic
    fun isActive(): Boolean = SearchState.active

    /** Clear the redirect state and the cached wrapper. Safe to call when already inactive. */
    @JvmStatic
    fun deactivate() {
        SearchState.active = false
        SearchState.editor = null
        SearchState.onEdit = null
        cachedReal = null
        cachedWrapper = null
    }

    // ── commitContent unwrap seam (also used from the V16 test) ──

    internal fun beginUnwrap() {
        unwrap.set(true)
    }

    internal fun endUnwrap() {
        unwrap.remove()
    }

    internal fun isUnwrapped(): Boolean = unwrap.get() == true
}

/**
 * Delegates everything to the real connection, EXCEPT while [SearchState.active] it routes
 * edits/reads to the clipboard search field's editor. This is how the keyboard "types into"
 * our search box without the host app seeing it.
 *
 * Mirrors the module's `GboardPlusHook.SearchRedirectConnection` (`:1970-2077`); the only
 * additions are guarded catches that log once with a class name (never text) and the
 * [SearchGate] unwrap seam.
 */
class SearchRedirectConnection(target: InputConnection) : InputConnectionWrapper(target, true) {

    // Runs the redirect block when search is active and returns its result; returns null to
    // signal "not redirected — caller should fall through to super". Only valid for the
    // boolean editing methods.
    private inline fun edit(block: (InputConnection) -> Boolean): Boolean? {
        if (!SearchState.active) return null
        val target = SearchState.editor ?: return null
        val result = try {
            block(target)
        } catch (t: Throwable) {
            GbpLog.once("search:edit", "search edit failed ${t.javaClass.simpleName}")
            true
        }
        notifyEdit()
        return result
    }

    private fun notifyEdit() {
        try {
            SearchState.onEdit?.invoke()
        } catch (t: Throwable) {
            GbpLog.once("search:onEdit", "search onEdit failed ${t.javaClass.simpleName}")
        }
    }

    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean =
        edit { it.commitText(text, newCursorPosition) } ?: super.commitText(text, newCursorPosition)

    override fun commitText(text: CharSequence, newCursorPosition: Int, textAttribute: TextAttribute?): Boolean =
        edit { it.commitText(text, newCursorPosition) } ?: super.commitText(text, newCursorPosition, textAttribute)

    override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean =
        edit { it.setComposingText(text, newCursorPosition) } ?: super.setComposingText(text, newCursorPosition)

    override fun setComposingText(text: CharSequence, newCursorPosition: Int, textAttribute: TextAttribute?): Boolean =
        edit { it.setComposingText(text, newCursorPosition) } ?: super.setComposingText(text, newCursorPosition, textAttribute)

    override fun setComposingRegion(start: Int, end: Int): Boolean =
        edit { it.setComposingRegion(start, end) } ?: super.setComposingRegion(start, end)

    // API 33 overload. Redirect to the editor's 2-arg method (same pattern as the
    // commitText/setComposingText attribute overloads) so the older runtime never links the
    // default 3-arg implementation.
    override fun setComposingRegion(start: Int, end: Int, textAttribute: TextAttribute?): Boolean =
        edit { it.setComposingRegion(start, end) }
            ?: super.setComposingRegion(start, end, textAttribute)

    // API 30 replace. A bulk edit path the host can otherwise observe directly.
    override fun replaceText(
        start: Int,
        end: Int,
        text: CharSequence,
        newCursorPosition: Int,
        textAttribute: TextAttribute?
    ): Boolean =
        edit { it.replaceText(start, end, text, newCursorPosition, textAttribute) }
            ?: super.replaceText(start, end, text, newCursorPosition, textAttribute)

    // Select-all/cut/copy/paste and the other context-menu actions act on the focused editor.
    override fun performContextMenuAction(id: Int): Boolean =
        edit { it.performContextMenuAction(id) } ?: super.performContextMenuAction(id)

    // Batch transaction boundaries: an unmatched begin/end pair must never straddle the host
    // editor and the search editor.
    override fun beginBatchEdit(): Boolean = edit { it.beginBatchEdit() } ?: super.beginBatchEdit()

    override fun endBatchEdit(): Boolean = edit { it.endBatchEdit() } ?: super.endBatchEdit()

    // Cursor reads are a host-text read path. Both the API 21 one-arg form and the API 34
    // filtered form must stay on the search editor.
    override fun requestCursorUpdates(cursorUpdateMode: Int): Boolean =
        edit { it.requestCursorUpdates(cursorUpdateMode) }
            ?: super.requestCursorUpdates(cursorUpdateMode)

    override fun requestCursorUpdates(cursorUpdateMode: Int, filter: Int): Boolean =
        edit { it.requestCursorUpdates(cursorUpdateMode, filter) }
            ?: super.requestCursorUpdates(cursorUpdateMode, filter)

    // Handwriting gestures mutate text through a non-IMM path. While search is open route the
    // gesture at the search editor; the editor may report "unsupported", but the host sees
    // nothing.
    override fun performHandwritingGesture(
        gesture: HandwritingGesture,
        executor: Executor?,
        consumer: IntConsumer?
    ) {
        if (!SearchState.active) {
            super.performHandwritingGesture(gesture, executor, consumer)
            return
        }
        val target = SearchState.editor ?: return
        try {
            target.performHandwritingGesture(gesture, executor, consumer)
            notifyEdit()
        } catch (t: Throwable) {
            GbpLog.once("search:gesture", "search gesture failed ${t.javaClass.simpleName}")
        }
    }

    override fun finishComposingText(): Boolean =
        edit { it.finishComposingText() } ?: super.finishComposingText()

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean =
        edit { it.deleteSurroundingText(beforeLength, afterLength) } ?: super.deleteSurroundingText(beforeLength, afterLength)

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean =
        edit { it.deleteSurroundingTextInCodePoints(beforeLength, afterLength) }
            ?: super.deleteSurroundingTextInCodePoints(beforeLength, afterLength)

    // Hardware-style key events. In non-dummy BaseInputConnection, sendKeyEvent does NOT edit
    // the buffer, so the Backspace key (delivered as KEYCODE_DEL) would do nothing. Handle DEL
    // and printable chars against the search editor ourselves, and consume everything else so
    // no key leaks to the host app while searching.
    override fun sendKeyEvent(event: KeyEvent?): Boolean {
        if (!SearchState.active) return super.sendKeyEvent(event)
        // Consume even with no editor: returning super here would leak the key to the host.
        val target = SearchState.editor ?: return true
        try {
            if (event != null && event.action == KeyEvent.ACTION_DOWN) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DEL -> {
                        deleteCodePoint(target)
                        notifyEdit()
                    }
                    KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> { /* consumed */ }
                    else -> {
                        // metaState is required: unicodeChar alone drops Shift/Caps. A dead key
                        // carries COMBINING_ACCENT and must not be committed as a raw char.
                        val u = event.getUnicodeChar(event.metaState)
                        if (u != 0 && (u and COMBINING_ACCENT) == 0) {
                            target.commitText(u.toChar().toString(), 1)
                            notifyEdit()
                        }
                    }
                }
            }
        } catch (t: Throwable) {
            GbpLog.once("search:key", "search key failed ${t.javaClass.simpleName}")
        }
        return true
    }

    // Delete one code point, not one UTF-16 unit, so a surrogate pair is removed whole.
    private fun deleteCodePoint(target: InputConnection) {
        try {
            target.deleteSurroundingTextInCodePoints(1, 0)
        } catch (e: NoSuchMethodError) {
            GbpLog.once(
                "search:delCodepoint",
                "search codepoint delete unavailable ${e.javaClass.simpleName}"
            )
            target.deleteSurroundingText(1, 0)
        }
    }

    // GIF / sticker insertion. Never redirected into the clipboard-search editor — that
    // editor holds plain text only, and the image belongs in the host app either way.
    // Unwrapped for the duration of the call so the framework grants the receiving app read
    // access to the URI.
    override fun commitContent(
        inputContentInfo: InputContentInfo,
        flags: Int,
        opts: Bundle?
    ): Boolean {
        SearchGate.beginUnwrap()
        return try {
            super.commitContent(inputContentInfo, flags, opts)
        } finally {
            SearchGate.endUnwrap()
        }
    }

    override fun commitCompletion(text: CompletionInfo?): Boolean =
        edit { it.commitCompletion(text) } ?: super.commitCompletion(text)

    override fun commitCorrection(info: CorrectionInfo?): Boolean =
        edit { it.commitCorrection(info) } ?: super.commitCorrection(info)

    override fun performEditorAction(action: Int): Boolean =
        edit { it.performEditorAction(action) } ?: super.performEditorAction(action)

    override fun setSelection(start: Int, end: Int): Boolean =
        edit { it.setSelection(start, end) } ?: super.setSelection(start, end)

    override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence? {
        if (SearchState.active) {
            val target = SearchState.editor ?: return super.getTextBeforeCursor(n, flags)
            return try {
                target.getTextBeforeCursor(n, flags)
            } catch (t: Throwable) {
                GbpLog.once("search:readBefore", "search read failed ${t.javaClass.simpleName}")
                null
            }
        }
        return super.getTextBeforeCursor(n, flags)
    }

    override fun getTextAfterCursor(n: Int, flags: Int): CharSequence? {
        if (SearchState.active) {
            val target = SearchState.editor ?: return super.getTextAfterCursor(n, flags)
            return try {
                target.getTextAfterCursor(n, flags)
            } catch (t: Throwable) {
                GbpLog.once("search:readAfter", "search read failed ${t.javaClass.simpleName}")
                null
            }
        }
        return super.getTextAfterCursor(n, flags)
    }

    override fun getSelectedText(flags: Int): CharSequence? {
        if (SearchState.active) {
            val target = SearchState.editor ?: return super.getSelectedText(flags)
            return try {
                target.getSelectedText(flags)
            } catch (t: Throwable) {
                GbpLog.once("search:readSelected", "search read failed ${t.javaClass.simpleName}")
                null
            }
        }
        return super.getSelectedText(flags)
    }

    // Host-text read: never fall through to the host while search is active. Returns null on a
    // missing editor or a failed read instead of leaking the host context.
    override fun getSurroundingText(beforeLength: Int, afterLength: Int, flags: Int): SurroundingText? {
        if (SearchState.active) {
            val target = SearchState.editor ?: return null
            return try {
                target.getSurroundingText(beforeLength, afterLength, flags)
            } catch (t: Throwable) {
                GbpLog.once(
                    "search:readSurrounding",
                    "search read failed ${t.javaClass.simpleName}"
                )
                null
            }
        }
        return super.getSurroundingText(beforeLength, afterLength, flags)
    }

    override fun getCursorCapsMode(reqModes: Int): Int {
        if (SearchState.active) {
            val target = SearchState.editor ?: return super.getCursorCapsMode(reqModes)
            return try {
                target.getCursorCapsMode(reqModes)
            } catch (t: Throwable) {
                GbpLog.once("search:readCaps", "search read failed ${t.javaClass.simpleName}")
                0
            }
        }
        return super.getCursorCapsMode(reqModes)
    }

    override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText? {
        if (SearchState.active) {
            val target = SearchState.editor ?: return super.getExtractedText(request, flags)
            return try {
                target.getExtractedText(request, flags)
            } catch (t: Throwable) {
                GbpLog.once("search:readExtracted", "search read failed ${t.javaClass.simpleName}")
                null
            }
        }
        return super.getExtractedText(request, flags)
    }
}
