package io.github.kvmy666.gboardplus.extension.trackpad

import io.github.kvmy666.gboardplus.extension.input.CaretMath
import io.github.kvmy666.gboardplus.extension.input.EditorPort
import io.github.kvmy666.gboardplus.extension.input.EditorSnapshot

/**
 * Haptic callbacks the controller fires; the hook maps these to the module's vibrator.
 */
interface TrackpadHaptics {
    /** Heavy "pop" on grab. */
    fun grab()
    /** Subtle tick per successful step (already throttled by the controller). */
    fun tick()
    /** Firm bump when the caret hits a boundary. */
    fun boundary()
}

/**
 * The two-dimensional trackpad gesture, extracted from buildToolbar so it can be
 * unit-tested over an [EditorPort]. One instance per toolbar build; the selection anchor
 * is carried in [persistedAnchor] across gestures (the hook keeps it in `selAnchor`).
 *
 * Invariants enforced here:
 *  - one [CaretMath.readSnapshot] per grab (absolute offsets, no relative/absolute mix);
 *  - horizontal always names offsets with setSelection and steps by grapheme clusters;
 *  - a single-line field never receives a vertical DPAD;
 *  - a multi-line field has at most one vertical key in flight, released by the next
 *    onUpdateSelection ack or a 150 ms timeout, and never sends one at a probed edge.
 *
 * Ported verbatim from the module's `TrackpadController.kt`; only the package
 * moved and the imports now name the extension's [CaretMath]/[EditorPort]. The per-step
 * `log` strings stay available to the pure JVM tests; the production caller passes a
 * summary-only logger (one line per DOWN/UP).
 */
class TrackpadController(
    private val port: EditorPort,
    private val haptics: TrackpadHaptics,
    private val now: () -> Long = { System.nanoTime() / 1_000_000L },
    private val log: (String) -> Unit = {},
) {
    companion object {
        const val STEP_X = 16f
        const val STEP_Y = 22f
        const val VERT_TIMEOUT_MS = 150L
        private const val TICK_MIN_GAP_MS = 14L
        private const val TAIL_PROBE = 1_000_000
    }

    var selectMode: Boolean = false
    var sensitivity: Float = 1f
    /** The fixed selection end kept between gestures; -1 = none. */
    var persistedAnchor: Int = -1
    /** Invoked on release when select mode produced a non-empty selection. */
    var onRequestSelectionMenu: (() -> Unit)? = null

    var escaped: Boolean = false
        private set
    var steps: Int = 0
        private set

    private var active = false
    private var lastX = 0f
    private var lastY = 0f
    private var accX = 0f
    private var accY = 0f
    private var predIndex = -1
    private var anchor = -1
    private var rtl = false
    private var canTrack = false
    private var needsResync = false
    private var snapshot: EditorSnapshot = EditorSnapshot.UNREADABLE
    private val blocked = HashSet<Int>()
    private var inputRestart = false
    private var lastTickMs = 0L
    private var vertInFlight = false
    private var vertSentAt = 0L

    // ── gesture lifecycle ───────────────────────────────────────────────

    fun onDown(rawX: Float, rawY: Float) {
        active = true
        accX = 0f; accY = 0f; steps = 0
        lastX = rawX; lastY = rawY
        blocked.clear(); escaped = false; needsResync = false; inputRestart = false
        vertInFlight = false; vertSentAt = 0L

        // ONE read per grab. Absolute offsets, partial flag and known length all come out
        // of this snapshot; nothing below re-reads the editor to seed the gesture.
        snapshot = CaretMath.readSnapshot(port)

        if (selectMode && snapshot.hasSelection) {
            val lo = minOf(snapshot.selectionStart, snapshot.selectionEnd)
            val hi = maxOf(snapshot.selectionStart, snapshot.selectionEnd)
            when {
                lo == hi -> { anchor = lo; predIndex = lo }
                persistedAnchor == hi -> { anchor = hi; predIndex = lo }
                else -> { anchor = lo; predIndex = hi }
            }
            persistedAnchor = anchor
        } else {
            anchor = -1
            predIndex = if (snapshot.hasSelection) snapshot.active else -1
            if (!selectMode) persistedAnchor = -1
        }
        rtl = snapshot.hasSelection && CaretMath.paragraphIsRtl(snapshot, predIndex)
        canTrack = predIndex >= 0
        haptics.grab()
        log("trackpad DOWN caret=$predIndex anchor=$anchor sel=$selectMode len=${snapshot.absoluteLength} rtl=$rtl track=$canTrack")
    }

    fun onMove(rawX: Float, rawY: Float) {
        if (!active || escaped) return
        accX += rawX - lastX
        accY += rawY - lastY
        lastX = rawX; lastY = rawY
        val sens = sensitivity.coerceIn(0.25f, 6f)
        val stepX = STEP_X / sens
        val stepY = STEP_Y / sens

        if (vertInFlight && now() - vertSentAt > VERT_TIMEOUT_MS) {
            vertInFlight = false
            needsResync = true
        }
        if (fieldLost()) return

        // Horizontal drains fully — setSelection is one call regardless of distance.
        var hSteps = 0
        while (accX >= stepX)  { hSteps++; accX -= stepX }
        while (accX <= -stepX) { hSteps--; accX += stepX }
        if (hSteps != 0) {
            if (!applyHoriz(hSteps)) accX = 0f
        }

        // Vertical takes ONE step per event and caps the leftover.
        if (accY >= stepY) {
            if (emitVert(KeyCodes.DPAD_DOWN)) accY = (accY - stepY).coerceAtMost(stepY)
            else accY = 0f
        } else if (accY <= -stepY) {
            if (emitVert(KeyCodes.DPAD_UP)) accY = (accY + stepY).coerceAtLeast(-stepY)
            else accY = 0f
        }
    }

    fun onUp() {
        active = false
        if (selectMode && anchor >= 0) persistedAnchor = anchor
        val finalCaret = CaretMath.readSnapshot(port).active
        log("trackpad UP steps=$steps pred=$predIndex anchor=$anchor actual=$finalCaret escaped=$escaped")
        if (selectMode && !escaped && steps > 0) {
            val sel = try {
                port.selectedText()
            } catch (t: Throwable) {
                // P11: one content-free line, never a silent swallow.
                log("trackpad selectedText failed: ${t.javaClass.simpleName}")
                null
            }
            if (!sel.isNullOrEmpty()) {
                log("select mode: opening action bar len=${sel.length}")
                onRequestSelectionMenu?.invoke()
            }
        }
    }

    /** onStartInput: a new field must never inherit the previous field's anchor. */
    fun onFieldChanged() {
        active = false
        anchor = -1
        predIndex = -1
        persistedAnchor = -1
        canTrack = false
        needsResync = false
        escaped = false
        inputRestart = false
        snapshot = EditorSnapshot.UNREADABLE
        blocked.clear()
        vertInFlight = false
        vertSentAt = 0L
        accX = 0f; accY = 0f; steps = 0
    }

    /** onUpdateSelection: the app has applied the vertical key we sent, so release it. */
    fun onSelectionAck() {
        if (vertInFlight) {
            vertInFlight = false
            needsResync = true
            log("trackpad V-ack")
        }
    }

    /** onStartInputView with inputType == 0. */
    fun onInputRestartedNonEditable() {
        inputRestart = true
    }

    // ── haptics ─────────────────────────────────────────────────────────

    private fun tick() {
        val t = now()
        if (t - lastTickMs < TICK_MIN_GAP_MS) return
        lastTickMs = t
        haptics.tick()
    }

    // ── snapshot helpers ────────────────────────────────────────────────

    private fun ensureCaret(): Boolean {
        if (canTrack) return true
        val s = CaretMath.readSnapshot(port)
        if (!s.hasSelection) return false
        snapshot = s
        predIndex = s.active
        canTrack = true
        return true
    }

    private fun fieldLost(): Boolean {
        if (escaped) return true
        if (!inputRestart) return false
        inputRestart = false
        if (CaretMath.readSnapshot(port).active >= 0) return false
        escaped = true
        haptics.boundary()
        log("trackpad ESCAPED (input restarted with no text field) steps=$steps")
        return true
    }

    private fun resync(): Boolean {
        val s = CaretMath.readSnapshot(port)
        if (!s.hasSelection) return false
        snapshot = s
        if (selectMode && anchor >= 0) {
            when {
                // Collapsed: the editor ignored SHIFT and just moved the caret. Rebuild the
                // range around it, which is the part only the app could do (place the caret).
                s.selectionStart == s.selectionEnd -> {
                    predIndex = s.selectionStart
                    if (predIndex != anchor) {
                        port.setSelection(anchor, predIndex)
                        log("trackpad V-repair anchor=$anchor active=$predIndex")
                    }
                }
                s.selectionStart == anchor -> predIndex = s.selectionEnd
                s.selectionEnd == anchor -> predIndex = s.selectionStart
                else -> { anchor = s.selectionStart; persistedAnchor = anchor; predIndex = s.selectionEnd }
            }
        } else {
            predIndex = s.active
        }
        return true
    }

    // ── horizontal: offsets only ────────────────────────────────────────

    private fun applyHoriz(visualSteps: Int): Boolean {
        if (visualSteps == 0) return false
        if (!canTrack && !ensureCaret()) return false
        if (needsResync) {
            if (!resync()) { canTrack = false; return false }
            needsResync = false
        }
        val delta = if (rtl) -visualSteps else visualSteps
        val target = CaretMath.stepGraphemes(snapshot, predIndex, delta)
        if (target == predIndex) {
            haptics.boundary()
            log("trackpad H-edge pred=$predIndex len=${snapshot.absoluteLength}")
            return false
        }
        val moved = if (selectMode && anchor >= 0)
            port.setSelection(anchor, target)
        else
            port.setSelection(target, target)
        if (!moved) { canTrack = false; return false }
        steps += kotlin.math.abs(target - predIndex)
        predIndex = target
        // A horizontal move means the caret is no longer parked at the old edge.
        blocked.remove(KeyCodes.DPAD_UP)
        blocked.remove(KeyCodes.DPAD_DOWN)
        tick()
        log("trackpad H-set pred=$predIndex anchor=$anchor")
        return true
    }

    // ── vertical ────────────────────────────────────────────────────────

    private fun emitVert(keyCode: Int): Boolean {
        if (keyCode in blocked) return false
        if (vertInFlight) {
            if (now() - vertSentAt <= VERT_TIMEOUT_MS) return false
            vertInFlight = false
            needsResync = true
        }
        if (!canTrack && !ensureCaret()) {
            escaped = true; haptics.boundary()
            log("trackpad ESCAPED key=$keyCode (caret unreadable)")
            return false
        }
        if (needsResync) {
            if (!resync()) {
                canTrack = false; escaped = true; haptics.boundary()
                log("trackpad ESCAPED key=$keyCode (resync failed)")
                return false
            }
            needsResync = false
        }
        return if (port.isMultiLine) emitVertMultiLine(keyCode) else emitVertSingleLine(keyCode)
    }

    /**
     * Single-line: vertical is start/end, named with setSelection. A vertical DPAD on a
     * one-line field is the case that fell through to focus search.
     */
    private fun emitVertSingleLine(keyCode: Int): Boolean {
        val caret = predIndex
        val atEdge: Boolean
        val target: Int
        if (keyCode == KeyCodes.DPAD_UP) {
            atEdge = port.textBeforeCursor(1) == ""
            target = 0
        } else {
            atEdge = port.textAfterCursor(1) == ""
            val len = snapshot.absoluteLength
            target = when {
                len != null -> len
                else -> {
                    val tail = port.textAfterCursor(TAIL_PROBE)
                    if (tail != null) caret + tail.length else -1
                }
            }
        }
        if (atEdge || target < 0 || target == caret) {
            blocked.add(keyCode)
            haptics.boundary()
            log("trackpad V-boundary key=$keyCode pred=$caret single")
            return false
        }
        val moved = if (selectMode && anchor >= 0)
            port.setSelection(anchor, target)
        else
            port.setSelection(target, target)
        if (!moved) { canTrack = false; return false }
        steps++
        predIndex = target
        blocked.remove(KeyCodes.DPAD_LEFT)
        blocked.remove(KeyCodes.DPAD_RIGHT)
        tick()
        log("trackpad V-step key=$keyCode from=$caret to=$target single")
        return true
    }

    /**
     * Multi-line: the app owns its wrapping, so a DPAD is still the only way to change
     * line. One key in flight at most; the edge probe prevents the escaping key.
     */
    private fun emitVertMultiLine(keyCode: Int): Boolean {
        val probe = if (keyCode == KeyCodes.DPAD_UP) port.textBeforeCursor(1)
                    else port.textAfterCursor(1)
        if (probe == null) {
            escaped = true; haptics.boundary()
            log("trackpad ESCAPED key=$keyCode (edge unreadable)")
            return false
        }
        if (probe.isEmpty()) {
            blocked.add(keyCode)
            haptics.boundary()
            log("trackpad V-boundary key=$keyCode pred=$predIndex")
            return false
        }
        // Mark in flight BEFORE delivery so an editor that acks synchronously is not missed.
        vertInFlight = true
        vertSentAt = now()
        if (!port.sendDpad(keyCode, selectMode && anchor >= 0)) {
            vertInFlight = false
            canTrack = false
            return false
        }
        steps++
        tick()
        needsResync = true
        blocked.remove(KeyCodes.DPAD_LEFT)
        blocked.remove(KeyCodes.DPAD_RIGHT)
        log("trackpad V-step key=$keyCode from=$predIndex")
        return true
    }
}

/** Key codes as plain Ints so the pure controller does not depend on android.view.KeyEvent. */
object KeyCodes {
    const val DPAD_UP = 19
    const val DPAD_DOWN = 20
    const val DPAD_LEFT = 21
    const val DPAD_RIGHT = 22
}
