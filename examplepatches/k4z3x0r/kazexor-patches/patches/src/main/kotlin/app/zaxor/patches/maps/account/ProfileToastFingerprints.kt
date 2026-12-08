package app.zaxor.patches.maps.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * The account sheet has two live "Your profile" row builders (confirmed live
 * via Frida: a fresh install lands on the legacy one), so both click actions
 * are replaced.
 *
 * Both builders are switch-dispatched, single-method closures shared by many
 * unrelated menu actions (the same pattern documented for Lbpfw;): `.method`
 * on a Fingerprint match is the WHOLE dispatcher, not just this row's case, so
 * every filter below is part of one contiguous span that pins the case's own
 * first and last real instruction. That span, and only that span, is what the
 * patch replaces.
 */

/** The modern builder's click case: read the row, open the profile, return the singleton. */
internal object ProfileClickModernFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lmsc;", name = "a"),
        checkCast("Loyk;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Loyk;", name = "c", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lcqvj;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/Object;", name = "getClass", location = MatchAfterImmediately()),
        checkCast("Lbbbj;", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbbio;", name = "E", parameters = listOf("Lbbbj;"), location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately()),
    ),
)

/**
 * The legacy builder's click case: trace this exact row (the string is what
 * makes it this row and not a sibling case), open the profile inside a
 * try/finally that closes the trace span, with a nested finally that
 * re-throws with suppression. Match through its first close call (14 instructions);
 * the 26.43 build shares its final return with other dispatcher cases. The
 * replacement returns before entering that original try/finally body.
 */
internal object ProfileClickLegacyFingerprint : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Loll;", name = "a"),
        opcode(Opcode.MOVE_OBJECT, MatchAfterImmediately()),
        checkCast("Lolm;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lolm;", name = "n", location = MatchAfterImmediately()),
        string("YourProfileActionSpecClicked", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbvqo;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lolm;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lolm;", name = "h", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lcqmo;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lbavg;", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbavg;", name = "b", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbvol;", name = "close", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
    ),
)

/**
 * 26.47 merged both "Your profile" dispatchers into `Look.onClick`. The case is
 * still the 14-instruction trace/open/close span (`Look.a` -> `ool` row ->
 * its `o` action spec -> the click string -> profile open -> close).
 */
internal object ProfileClickLegacyFingerprint2647 : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Look;", name = "a"),
        opcode(Opcode.MOVE_OBJECT, MatchAfterImmediately()),
        checkCast("Lool;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lool;", name = "o", location = MatchAfterImmediately()),
        string("YourProfileActionSpecClicked", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwgz;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lool;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lool;", name = "i", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lcrhl;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lbbow;", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbbow;", name = "a", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwex;", name = "close", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
    ),
)

/** 26.49 shared dispatcher `Lopi.onClick`: row holder `opj`, action trace `bwjl`, profile opener `bbur`. */
internal object ProfileClickLegacyFingerprint2649 : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lopi;", name = "a"),
        opcode(Opcode.MOVE_OBJECT, MatchAfterImmediately()),
        checkCast("Lopj;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lopj;", name = "n", location = MatchAfterImmediately()),
        string("YourProfileActionSpecClicked", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwjl;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lopj;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lopj;", name = "h", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lcrko;", name = "a", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        checkCast("Lbbur;", location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbbur;", name = "a", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwhm;", name = "close", opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
    ),
)
