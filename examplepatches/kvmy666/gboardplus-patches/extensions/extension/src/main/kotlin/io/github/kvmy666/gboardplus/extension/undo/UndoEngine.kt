package io.github.kvmy666.gboardplus.extension.undo

import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.input.CaretMath
import io.github.kvmy666.gboardplus.extension.input.ImeEditorPort
import io.github.kvmy666.gboardplus.extension.input.UndoStack

/**
 * Undo-deletion tracking and restore for the static build.
 *
 * Port of the module's shadow-text engine (`GboardPlusHook.kt:755-840`, `:985-1089`). The
 * editor is diffed against a shadow snapshot on every selection callback, so every delete
 * path (backspace, cut, select-all+delete, selection replaced by typing/paste) is captured
 * uniformly. A continuous erase coalesces into one undo record.
 *
 * The logic is split into [UndoEngineCore], which is Android-free and driven by an injected
 * clock, and this object, which owns the single process-wide core and talks to the IME.
 * Logs carry only run ids, anchors and lengths — never editor text.
 */
object UndoEngine {

    /** Ignore the no-op selection echo right after our own edit so it cannot split a run. */
    internal const val ECHO_WINDOW_MS = 250L

    /** Do not shadow giant fields. */
    internal const val UNDO_TRACK_LIMIT = 20000

    private val core = UndoEngineCore()

    /** First-per-fact events and the counters behind the finish-of-view summary. */
    private val logPolicy = UndoLogPolicy()

    @Volatile
    private var multiLine = true

    @Volatile
    private var enabled = false

    /**
     * H2: a new (or restarted) field starts a fresh undo session. The open deletion run is
     * closed so it cannot bleed into another field. No editor text is read.
     */
    @JvmStatic
    fun onStartInput(service: InputMethodService, editorInfo: EditorInfo?) {
        try {
            val info = editorInfo ?: service.currentInputEditorInfo
            multiLine = ((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
            enabled = try {
                GbpPrefs.bool(service, "undo_enabled")
            } catch (t: Throwable) {
                logOnce("startInput:prefs", t)
                true
            }
            core.onStartInput()
            GbpLog.log("undo session=${core.sessionId} cleared multiLine=$multiLine")
        } catch (t: Throwable) {
            logOnce("startInput", t)
        }
    }

    /**
     * H3: diff the current editor text against the shadow. Partial windows, unreadable text
     * and oversized fields stop tracking. No text is logged.
     */
    @JvmStatic
    fun onUpdateSelection(service: InputMethodService) {
        try {
            if (!enabled || core.suppressCapture) return
            val ic = service.currentInputConnection ?: return
            val ext = try {
                ic.getExtractedText(ExtractedTextRequest().apply { token = 0 }, 0)
            } catch (t: Throwable) {
                logOnce("updateSelection:read", t)
                null
            }
            val cur = ext?.text?.toString()
            val outcome = core.onUpdate(cur, ext?.startOffset ?: 0, SystemClock.uptimeMillis())
            log(outcome)
        } catch (t: Throwable) {
            logOnce("updateSelection", t)
        }
    }

    /**
     * Restore the most recent deletion: re-insert at its anchor, caret after the text. If
     * the anchor is no longer valid (the field changed a lot), insert at the live cursor.
     *
     * @return true when a record was restored.
     */
    @JvmStatic
    fun undo(service: InputMethodService): Boolean {
        return try {
            val ic = service.currentInputConnection ?: return false
            val currentLength = readLen(service)
            val rec = core.pop(currentLength) ?: run {
                GbpLog.once("undo:nothing", "undo: nothing to restore")
                return false
            }
            logPolicy.onUndo()
            core.closeRun()
            core.suppressCapture = true
            try {
                ic.beginBatchEdit()
                val anchor = rec.anchor
                if (anchor != null) {
                    ic.setSelection(anchor, anchor)
                    ic.commitText(rec.text, 1)
                    GbpLog.log("undo APPLY anchor=$anchor len=${rec.text.length}")
                } else {
                    ic.commitText(rec.text, 1)
                    GbpLog.log("undo APPLY fallback-at-cursor len=${rec.text.length} current=$currentLength")
                }
                ic.endBatchEdit()
                // Refresh the shadow so this re-insertion is not captured as an edit.
                val ext = ic.getExtractedText(ExtractedTextRequest().apply { token = 0 }, 0)
                core.refreshShadow(ext?.text?.toString())
            } finally {
                core.suppressCapture = false
            }
            true
        } catch (t: Throwable) {
            logOnce("undo", t)
            false
        }
    }

    /**
     * One aggregate, content-free line when the keyboard hides. Silent when no counter
     * changed since the last summary, so an idle hide does not touch the ring.
     */
    @JvmStatic
    fun onFinishInputView() {
        try {
            logPolicy.summary()?.let { GbpLog.log(it) }
        } catch (t: Throwable) {
            logOnce("finishInputView", t)
        }
    }

    @JvmStatic
    fun hasUndo(): Boolean = try {
        core.hasUndo()
    } catch (t: Throwable) {
        logOnce("hasUndo", t)
        false
    }

    /** Test seam: capture gating is off until [onStartInput] has read the preference. */
    internal fun captureEnabledForTest(): Boolean = enabled

    /** For the alert card only. Never logged. */
    @JvmStatic
    fun lastDeletedPreview(): String? = try {
        core.lastPreview()
    } catch (t: Throwable) {
        logOnce("preview", t)
        null
    }

    private fun readLen(service: InputMethodService): Int = try {
        CaretMath.readSnapshot(ImeEditorPort(service, multiLine)).absoluteLength ?: -1
    } catch (t: Throwable) {
        logOnce("readLen", t)
        -1
    }

    /**
     * The selection callback fires on every edit, so the hot path only counts. The policy
     * yields a line for the first occurrence of each fact per process; [GbpLog.once] is the
     * second guard so no per-keystroke or per-step I/O can reach the ring.
     */
    private fun log(outcome: UndoEngineCore.UpdateOutcome) {
        val event = logPolicy.onOutcome(outcome) ?: return
        GbpLog.once("undo:${event.fact}", event.message)
    }

    private fun logOnce(key: String, t: Throwable) {
        GbpLog.once("undo:$key:${t.javaClass.name}", "undo $key failed: ${t.javaClass.simpleName}")
    }
}

/**
 * Android-free undo state machine: shadow text, session id, the open deletion run and the
 * [UndoStack]. The clock is injected so the echo/coalescing windows are provable in a JVM
 * test.
 */
internal class UndoEngineCore(
    private val stack: UndoStack = UndoStack(),
    private val echoWindowMs: Long = UndoEngine.ECHO_WINDOW_MS,
    private val trackLimit: Int = UndoEngine.UNDO_TRACK_LIMIT,
    private val now: () -> Long = { SystemClock.uptimeMillis() },
) {
    internal enum class Kind { SKIPPED, SEED, UNCHANGED, ECHO_BREAK, DELETION, REPLACEMENT, INSERTION }

    internal data class UpdateOutcome(
        val kind: Kind,
        val removedLen: Int = 0,
        val anchor: Int = 0,
        val coalesced: Boolean = false,
        val prepended: Boolean = false,
        val runId: Int = 0,
        val depth: Int = 0,
    )

    var sessionId: Int = 0
        private set
    var runOpen: Boolean = false
        private set
    var shadowText: String? = null
        private set
    var shadowValid: Boolean = false
        private set
    var lastEditMs: Long = 0L
        private set

    /** True while the engine re-inserts its own text; the capture path must stand down. */
    var suppressCapture: Boolean = false

    /** A new field: drop history, bump the session, forget the shadow and the open run. */
    fun onStartInput() {
        stack.clear()
        sessionId++
        shadowText = null
        shadowValid = false
        runOpen = false
        lastEditMs = 0L
    }

    fun onUpdate(cur: String?, startOffset: Int, nowMs: Long): UpdateOutcome {
        // Can't read text, partial window, or oversized field → stop tracking it.
        if (cur == null || startOffset != 0 || cur.length > trackLimit) {
            shadowValid = false
            runOpen = false
            return UpdateOutcome(Kind.SKIPPED)
        }
        val old = if (shadowValid) shadowText else null
        if (old == null) {
            shadowText = cur
            shadowValid = true
            return UpdateOutcome(Kind.SEED)
        }

        if (cur == old) {
            // No text change → a pure selection / cursor move. The settling echo that fires
            // immediately after OUR OWN edit also lands here (text already equals the
            // shadow); ignore it within the echo window so it can't split a run. A move
            // that happens later is a genuine reposition → it ends the run.
            if (runOpen && nowMs - lastEditMs > echoWindowMs) {
                runOpen = false
                return UpdateOutcome(Kind.ECHO_BREAK)
            }
            return UpdateOutcome(Kind.UNCHANGED)
        }

        val d = diff(old, cur)
        val outcome = when {
            d.removed.isNotEmpty() && d.inserted.isEmpty() ->
                // Pure deletion → part of the current deletion run (coalescable).
                pushDeletion(d.removed, d.anchor, coalescable = true, nowMs)

            d.removed.isNotEmpty() && d.inserted.isNotEmpty() -> {
                // Selection overwritten by typing/paste/autocorrect: store the removed
                // block as its own single record, and end the run.
                pushDeletion(d.removed, d.anchor, coalescable = false, nowMs)
                    .copy(kind = Kind.REPLACEMENT)
                    .also { runOpen = false }
            }

            else -> {
                // Pure insertion → ends any open deletion run; nothing to capture.
                if (runOpen) runOpen = false
                UpdateOutcome(Kind.INSERTION)
            }
        }
        lastEditMs = nowMs
        shadowText = cur
        shadowValid = true
        return outcome
    }

    private fun pushDeletion(removed: String, anchor: Int, coalescable: Boolean, nowMs: Long): UpdateOutcome {
        val out = stack.push(removed, anchor, coalescable, nowMs, sessionId, runOpen)
            ?: return UpdateOutcome(Kind.SKIPPED)
        runOpen = out.runOpen
        return UpdateOutcome(
            kind = Kind.DELETION,
            removedLen = removed.length,
            anchor = anchor,
            coalesced = out.coalesced,
            prepended = out.prepended,
            runId = out.runId,
            depth = out.depth,
        )
    }

    fun pop(currentLength: Int): UndoStack.Restore? = stack.pop(currentLength)

    fun closeRun() {
        runOpen = false
    }

    fun refreshShadow(cur: String?) {
        shadowText = cur
        shadowValid = cur != null
    }

    fun hasUndo(): Boolean = stack.isNotEmpty()

    fun lastPreview(): String? = stack.lastOrNull()?.deletedText

    internal data class TextDiff(val removed: String, val inserted: String, val anchor: Int)

    companion object {
        /** Isolate the changed middle slice via common prefix/suffix. */
        internal fun diff(old: String, cur: String): TextDiff {
            var p = 0
            val maxP = minOf(old.length, cur.length)
            while (p < maxP && old[p] == cur[p]) p++
            var s = 0
            while (s < (minOf(old.length, cur.length) - p) &&
                old[old.length - 1 - s] == cur[cur.length - 1 - s]
            ) {
                s++
            }
            return TextDiff(
                removed = old.substring(p, old.length - s),
                inserted = cur.substring(p, cur.length - s),
                anchor = p,
            )
        }
    }
}
