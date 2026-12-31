package io.github.kvmy666.gboardplus.extension.undo

/**
 * Decide what the undo path is allowed to log, and how often.
 *
 * The selection callback fires on every edit, so logging one line per outcome floods the
 * bounded ring and rotates the useful history out while the user types. This
 * policy keeps only counts on the hot path: it returns an [Event] for the first occurrence of
 * each fact in the process, and a single aggregate [summary] for the end of a view session.
 *
 * Android-free on purpose so the throttle is provable in a plain JVM test.
 */
internal class UndoLogPolicy {

    internal data class Event(val fact: String, val message: String)

    private var insertions = 0
    private var deletions = 0
    private var coalesces = 0
    private var replacements = 0
    private var echoBreaks = 0
    private var undos = 0

    /** Zero-count summary, so an idle hide writes nothing. */
    private var lastSummary: String? = ZERO_SUMMARY

    /**
     * Count the step and return the first-per-fact [Event], or null when this step is not the
     * first of its kind. Counters advance on every call, including the ones that stay silent.
     */
    fun onOutcome(outcome: UndoEngineCore.UpdateOutcome): Event? = when (outcome.kind) {
        UndoEngineCore.Kind.INSERTION -> {
            insertions++
            if (insertions == 1) {
                Event("insertion", "undo run-break: insertion (first per process)")
            } else null
        }
        UndoEngineCore.Kind.ECHO_BREAK -> {
            echoBreaks++
            if (echoBreaks == 1) {
                Event("echo", "undo run-break: cursor move (echo=false) (first per process)")
            } else null
        }
        UndoEngineCore.Kind.DELETION -> {
            if (outcome.coalesced) {
                coalesces++
                if (coalesces == 1) {
                    val dir = if (outcome.prepended) "<" else ">"
                    Event(
                        "coalesce",
                        "undo COALESCE$dir first run=${outcome.runId} " +
                            "len=${outcome.removedLen} depth=${outcome.depth}",
                    )
                } else null
            } else {
                deletions++
                if (deletions == 1) {
                    Event(
                        "push",
                        "undo PUSH first run=${outcome.runId} anchor=${outcome.anchor} " +
                            "len=${outcome.removedLen} depth=${outcome.depth}",
                    )
                } else null
            }
        }
        UndoEngineCore.Kind.REPLACEMENT -> {
            replacements++
            if (replacements == 1) {
                Event(
                    "replace",
                    "undo REPLACE first run=${outcome.runId} anchor=${outcome.anchor} " +
                        "len=${outcome.removedLen} depth=${outcome.depth}",
                )
            } else null
        }
        UndoEngineCore.Kind.SEED,
        UndoEngineCore.Kind.UNCHANGED,
        UndoEngineCore.Kind.SKIPPED -> null
    }

    /** A user undo action is rare, so it is only counted here; the caller logs APPLY itself. */
    fun onUndo() {
        undos++
    }

    /**
     * One aggregate line per changed counter set. Returns null when nothing changed since the
     * last summary or the zero state, so repeated hides do not write.
     */
    fun summary(): String? {
        val current = "undo summary inserts=$insertions deletes=$deletions coalesced=$coalesces " +
            "replacements=$replacements echoBreaks=$echoBreaks undos=$undos"
        if (current == lastSummary) return null
        lastSummary = current
        return current
    }

    private companion object {
        const val ZERO_SUMMARY =
            "undo summary inserts=0 deletes=0 coalesced=0 replacements=0 echoBreaks=0 undos=0"
    }
}
