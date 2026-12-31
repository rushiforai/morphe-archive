package io.github.kvmy666.gboardplus.extension.input

/**
 * Pure, Android-free undo history for deleted editor text.
 *
 * Extracted from the hook so the tricky parts — deletion-run coalescing, the anchor that
 * decides where text is restored, the depth/character caps and what happens after an
 * external edit — are testable without a running IME.
 *
 * State is per process and per field generation. The caller supplies [sessionId] (it owns
 * the editor lifecycle) so a delete can never coalesce with a record from another field.
 * Every public method is synchronized on the instance; the hook calls in from both the IME
 * main thread and the shake handler.
 *
 * Ported verbatim from the module's `UndoStack.kt`; only the package moved.
 */
class UndoStack(
    private val maxDepth: Int = DEFAULT_MAX_DEPTH,
    private val maxChars: Int = DEFAULT_MAX_CHARS,
    private val runPauseMs: Long = DEFAULT_RUN_PAUSE_MS
) {

    companion object {
        const val DEFAULT_MAX_DEPTH = 20
        const val DEFAULT_MAX_CHARS = 20000
        const val DEFAULT_RUN_PAUSE_MS = 1000L
    }

    /** One deletion. [anchor] is the absolute index where the text was removed. */
    data class Record(
        var deletedText: String,
        var anchor: Int,
        var timestamp: Long,
        val sessionId: Int
    )

    /**
     * What [push] did: a coalesced update of the open run or a brand-new record.
     * [topText] is the record after the update, for the existing diagnostic line.
     */
    data class PushOutcome(
        val coalesced: Boolean,
        val prepended: Boolean,
        val runId: Int,
        val runOpen: Boolean,
        val depth: Int,
        val topText: String
    )

    /** [anchor] is null when the original position is no longer valid. */
    data class Restore(val text: String, val anchor: Int?)

    private val records = ArrayDeque<Record>()
    private var runId = 0

    @Synchronized
    fun size(): Int = records.size

    @Synchronized
    fun isNotEmpty(): Boolean = records.isNotEmpty()

    @Synchronized
    fun lastOrNull(): Record? = records.lastOrNull()

    /** Drop every record. Called when the input field changes. */
    @Synchronized
    fun clear() {
        records.clear()
    }

    /**
     * Record a deletion. A coalescable delete merges into the open run while it stays
     * contiguous — backspace sits immediately before the previous removal and prepends,
     * forward-delete sits at the same anchor and appends — and no pause exceeds [runPauseMs].
     * Anything else becomes its own record and starts a new run when [coalescable].
     *
     * @return null when [removed] is empty (nothing was deleted).
     */
    @Synchronized
    fun push(
        removed: String,
        anchor: Int,
        coalescable: Boolean,
        now: Long,
        sessionId: Int,
        runOpen: Boolean
    ): PushOutcome? {
        if (removed.isEmpty()) return null

        val top = records.lastOrNull()
        if (coalescable && runOpen && top != null && top.sessionId == sessionId &&
            now - top.timestamp <= runPauseMs
        ) {
            // Backspace: this removal sits immediately before the previous one → prepend.
            if (anchor + removed.length == top.anchor) {
                top.deletedText = removed + top.deletedText
                top.anchor = anchor
                top.timestamp = now
                return PushOutcome(true, true, runId, runOpen, records.size, top.deletedText)
            }
            // Forward-delete: same anchor as the previous removal → append.
            if (anchor == top.anchor) {
                top.deletedText = top.deletedText + removed
                top.timestamp = now
                return PushOutcome(true, false, runId, runOpen, records.size, top.deletedText)
            }
            // Non-contiguous: the run is over, fall through to a new record.
        }

        runId++
        records.addLast(Record(removed, anchor, now, sessionId))
        while (records.size > maxDepth) records.removeFirst()
        var total = records.sumOf { it.deletedText.length }
        while (total > maxChars && records.size > 1) {
            total -= records.removeFirst().deletedText.length
        }
        return PushOutcome(false, false, runId, coalescable, records.size, removed)
    }

    /**
     * Remove and return the newest record.
     *
     * @param currentLength the editor's current length, or a negative value when unknown.
     *   A known length shorter than the record's anchor means an external edit moved or
     *   removed the text; the restore then returns a null anchor and the caller inserts at
     *   the live cursor.
     */
    @Synchronized
    fun pop(currentLength: Int): Restore? {
        val rec = records.removeLastOrNull() ?: return null
        val valid = rec.anchor >= 0 && (currentLength < 0 || rec.anchor <= currentLength)
        return Restore(rec.deletedText, if (valid) rec.anchor else null)
    }
}
