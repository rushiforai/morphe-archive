/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.audible.startup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val ACTION_SWITCH_WINDOW = 8

// Router that picks the first activity/tab after launch.
internal object NextActivityRouterFingerprint : Fingerprint(
    strings = listOf(
        "Launching next activity given intent action {}, {} data",
        "Bottom nav enabled, launching Main Nav Activity",
    ),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "toLowerCase"),
        opcode(Opcode.SPARSE_SWITCH, InstructionLocation.MatchAfterWithin(ACTION_SWITCH_WINDOW)),
        opcode(Opcode.MOVE, InstructionLocation.MatchAfterImmediately()),
        string("my_library"),
        opcode(Opcode.PACKED_SWITCH),
    ),
)
