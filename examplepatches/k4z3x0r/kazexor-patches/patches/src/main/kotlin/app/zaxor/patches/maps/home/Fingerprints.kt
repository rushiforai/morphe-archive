package app.zaxor.patches.maps.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * The home fragment's sheet-state resolver, at the point every path (saved
 * state, tab type, server config, or the EXPANDED fallback) has converged on
 * one value before it is handed to the fragment transition. Overwriting the
 * register here, regardless of which path set it, is simpler and more robust
 * than gating every individual path.
 */
internal object ExploreSheetStateFingerprint : Fingerprint(
    name = "bb",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Laggg;", name = "a", type = "Lpfx;"),
        opcode(Opcode.NEW_INSTANCE, MatchAfterImmediately()),
    ),
)

/** 26.47: the same resolver, as `aghs.bb()`, reading the sheet state from `agqi.a`. */
internal object ExploreSheetStateFingerprint2647 : Fingerprint(
    name = "bb",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lagqi;", name = "a", type = "Lpic;"),
        opcode(Opcode.NEW_INSTANCE, MatchAfterImmediately()),
    ),
)

/** 26.49: the same resolver, renamed to `agol.bc()`, reading the sheet state from `agwx.a`. */
internal object ExploreSheetStateFingerprint2649 : Fingerprint(
    name = "bc",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lagwx;", name = "a", type = "Lpjb;"),
        opcode(Opcode.NEW_INSTANCE, MatchAfterImmediately()),
    ),
)

/** 26.47: the same bind, from `agqf.u(ViewGroup)` into `aghs.de`. */
internal object BottomTabStripBindFingerprint2647 : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lagqf;", name = "u", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "Laghs;", name = "de", location = MatchAfterImmediately()),
    ),
)

/** 26.49: the same bind, from `agwu.u(ViewGroup)` into `agol.de`. */
internal object BottomTabStripBindFingerprint2649 : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lagwu;", name = "u", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "Lagol;", name = "de", location = MatchAfterImmediately()),
    ),
)

/** Where the home fragment binds the bottom tab strip's view holder, once. */
internal object BottomTabStripBindFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Laggd;", name = "u", opcode = Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "Lafxp;", name = "dc", location = MatchAfterImmediately()),
    ),
)
