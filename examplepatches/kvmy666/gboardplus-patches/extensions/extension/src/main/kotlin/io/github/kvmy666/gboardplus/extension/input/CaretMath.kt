package io.github.kvmy666.gboardplus.extension.input

import java.text.BreakIterator
import kotlin.math.abs

/**
 * One normalised read of an editor. All offsets are ABSOLUTE document offsets; -1 means
 * the editor did not report that value. [text] is the slice the editor returned, which
 * starts at [windowStart] and may be partial.
 *
 * Mixing a relative extracted offset with an absolute surrounding offset (the old
 * `readSelection`/`readCaret`) is what threw the caret out of a windowed editor; every
 * consumer must use these absolute values.
 *
 * Ported verbatim from the module's `CaretMath.kt`; only the package moved.
 */
data class EditorSnapshot(
    val text: String?,
    val windowStart: Int,
    val selectionStart: Int,
    val selectionEnd: Int,
    val absoluteLength: Int?,
    val isPartial: Boolean,
) {
    val hasSelection: Boolean get() = selectionStart >= 0 && selectionEnd >= 0
    val active: Int get() = selectionEnd
    val anchorObserved: Int get() = selectionStart
    val windowEndExclusive: Int get() = windowStart + (text?.length ?: 0)

    companion object {
        val UNREADABLE = EditorSnapshot(null, 0, -1, -1, null, true)
    }
}

/**
 * Pure caret arithmetic: snapshot normalisation, grapheme stepping, paragraph direction
 * and word boundaries. No Android types, so it is exercised directly by unit tests.
 */
object CaretMath {

    // How much surrounding text to ask for when ExtractedText is unavailable. One call per
    // grab; enough to grapheme-step and to see the paragraph around the caret.
    const val SURROUNDING_WINDOW = 2000

    /**
     * THE single editor read used to seed a gesture: ExtractedText first (absolute offsets
     * = startOffset + relative), then SurroundingText. At most two IPC calls.
     */
    fun readSnapshot(port: EditorPort): EditorSnapshot {
        val ext = port.extractedText()
        if (ext != null) {
            val start = ext.startOffset
            val selStart = if (ext.selectionStart >= 0) start + ext.selectionStart else -1
            val selEnd = if (ext.selectionEnd >= 0) start + ext.selectionEnd else -1
            val text = ext.text
            if (text != null) {
                // The document length is known only when the window provably spans the
                // whole document: start 0 AND both platform partial offsets unset. An
                // end-truncated window at start 0 ("text too long") is NOT full.
                val full = ext.wholeDocument
                return EditorSnapshot(
                    text = text,
                    windowStart = start,
                    selectionStart = selStart,
                    selectionEnd = selEnd,
                    absoluteLength = if (full) text.length else null,
                    isPartial = !full,
                )
            }
            if (selStart >= 0 && selEnd >= 0) {
                return EditorSnapshot(null, start, selStart, selEnd, null, true)
            }
        }
        val sur = port.surroundingText(SURROUNDING_WINDOW, SURROUNDING_WINDOW)
        if (sur != null) {
            val start = sur.offset
            val selStart = if (sur.selectionStart >= 0) start + sur.selectionStart else -1
            val selEnd = if (sur.selectionEnd >= 0) start + sur.selectionEnd else -1
            val text = sur.text
            if (text != null) {
                // SurroundingText is always a window around the caret, so the document
                // length is only known when it provably reaches the end (see edge probe).
                return EditorSnapshot(
                    text = text,
                    windowStart = start,
                    selectionStart = selStart,
                    selectionEnd = selEnd,
                    absoluteLength = null,
                    isPartial = true,
                )
            }
            if (selStart >= 0 && selEnd >= 0) {
                return EditorSnapshot(null, start, selStart, selEnd, null, true)
            }
        }
        return EditorSnapshot.UNREADABLE
    }

    /**
     * Step [delta] grapheme clusters from [fromAbs] inside the snapshot window.
     * Never snaps a caret that sits outside the window (that was the windowed-editor
     * backward jump); the caller sees an unchanged target and reports a boundary.
     */
    fun stepGraphemes(snap: EditorSnapshot, fromAbs: Int, delta: Int): Int {
        if (delta == 0) return fromAbs
        val text = snap.text
        if (text == null) {
            // No text to step over: never invent a raw offset. High 4: unreadable means
            // edge probe or nothing, so report "no move" to the caller.
            return fromAbs
        }
        val wStart = snap.windowStart
        val local = fromAbs - wStart
        if (local < 0 || local > text.length) return fromAbs
        val bi = BreakIterator.getCharacterInstance()
        bi.setText(text)
        var idx = local
        var n = abs(delta)
        while (n > 0) {
            val next = if (delta > 0) bi.following(idx) else bi.preceding(idx)
            if (next == BreakIterator.DONE) break
            idx = next
            n--
        }
        var abs = wStart + idx
        val hi = snap.absoluteLength ?: snap.windowEndExclusive
        return abs.coerceIn(0, hi)
    }

    /**
     * Base direction of the paragraph containing [caretAbs]: first strong character from
     * the paragraph start, like EditText's FIRSTSTRONG_LTR default. Computed once per
     * gesture from the snapshot, never from a fixed 120-char window around the caret.
     */
    fun paragraphIsRtl(snap: EditorSnapshot, caretAbs: Int): Boolean {
        val text = snap.text ?: return false
        val local = (caretAbs - snap.windowStart).coerceIn(0, text.length)
        var pStart = local
        while (pStart > 0 && text[pStart - 1] != '\n') pStart--
        var i = pStart
        while (i < text.length) {
            if (text[i] == '\n') break
            val cp = text.codePointAt(i)
            when (Character.getDirectionality(cp)) {
                Character.DIRECTIONALITY_RIGHT_TO_LEFT,
                Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC,
                Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING,
                Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE -> return true
                Character.DIRECTIONALITY_LEFT_TO_RIGHT,
                Character.DIRECTIONALITY_LEFT_TO_RIGHT_EMBEDDING,
                Character.DIRECTIONALITY_LEFT_TO_RIGHT_OVERRIDE -> return false
            }
            i += Character.charCount(cp)
        }
        return false
    }

    /** True when the character immediately before [caretLocal] starts a new grapheme. */
    fun isGraphemeBoundary(text: String, caretLocal: Int): Boolean {
        if (caretLocal <= 0 || caretLocal >= text.length) return true
        val bi = BreakIterator.getCharacterInstance()
        bi.setText(text)
        return bi.isBoundary(caretLocal)
    }
}
