package app.zaxor.patches.maps.account.trim

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * The account sheet has two live builders for the same rows (confirmed live
 * via Frida: a fresh install lands on the legacy one), so both are trimmed.
 *
 * Every span here is bounded by a "kept" row's OWN, uniquely-named call --
 * never by the generic `move-object vN, v6 / check-cast vN, Lolm;` setup
 * that precedes EVERY row identically, which cannot tell one row's setup
 * from another's. A filter with no explicit location defaults to searching
 * forward from the previous match without a fixed window (confirmed from the
 * patcher's own bytecode: the omitted location parameter decompiles to
 * `MatchAfterAnywhere`, and -- read from the same bytecode -- when a
 * DOWNSTREAM filter with a NON-anywhere location fails to match, the engine
 * restarts the WHOLE chain from just past filter 0's match rather than
 * retrying the failing step's next candidate; since filter 0 below is
 * unique, that restart would make the whole fingerprint fail outright rather
 * than mismatch silently). A generic, repeated-shape filter as anything but
 * the very first or very last step is therefore never safe to use here --
 * only a step unique to the specific row is.
 */

/** Group 1 bounds: custom-actions list construction (kept, start) .. Offline maps' own call (kept, end). */
internal object CustomActionsListFingerprint : Fingerprint(
    name = "t",
    parameters = listOf("Lagdp;"),
    returnType = "Lbqye;",
    filters = listOf(
        methodCall(definingClass = "Lbwpw;", name = "<init>", opcode = Opcode.INVOKE_DIRECT, parameters = listOf("I")),
        methodCall(definingClass = "Lomf;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

/**
 * Group 2 bounds: common-actions list construction (kept, start) .. Settings'
 * own field read (kept, end). `Lbwix;-><init>(I)V` is called TWICE in this
 * method (once for the custom-actions list, once for this one) and a
 * methodCall filter cannot distinguish them by register, so this anchors on
 * Offline maps' own call first -- unique, and guaranteed to sit between the
 * two constructor calls -- and only then looks for the NEXT constructor
 * call, which forward-only scanning can resolve to nothing but this one.
 */
internal object CommonActionsListFingerprint : Fingerprint(
    name = "t",
    parameters = listOf("Lagdp;"),
    returnType = "Lbqye;",
    filters = listOf(
        methodCall(definingClass = "Lomf;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
        methodCall(definingClass = "Lbwpw;", name = "<init>", opcode = Opcode.INVOKE_DIRECT, parameters = listOf("I")),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lomf;", name = "q"),
    ),
)

/** Group 3 bounds: Settings' own row-add (kept, start) .. the common-actions list finalize (kept, end). */
internal object SettingsRowAddFingerprint : Fingerprint(
    name = "t",
    parameters = listOf("Lagdp;"),
    returnType = "Lbqye;",
    filters = listOf(
        methodCall(definingClass = "Lbsgx;", name = "aP", opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbwpw;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwpw;", name = "h", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

/**
 * Legacy builder (Lolp;): unlike the modern builder, `Lbwix;-><init>(I)V` is
 * ambiguous here too (called twice, same register name reused for both
 * lists), so neither span below references it -- each anchors directly on a
 * marker unique to the row it targets instead.
 */

/** Legacy: Settings' own row-add (kept, start) .. the common-actions list finalize (kept, end). */
internal object LegacySettingsRowAddFingerprint : Fingerprint(
    name = "a",
    parameters = listOf("Z"),
    returnType = "Lbqvz;",
    filters = listOf(
        methodCall(definingClass = "Lbsgx;", name = "aP", opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbwpw;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwpw;", name = "h", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

/** Legacy: Your profile's own row-add (kept, start) .. Offline maps' own call (kept, end). */
internal object LegacyYourProfileFingerprint : Fingerprint(
    name = "a",
    parameters = listOf("Z"),
    returnType = "Lbqvz;",
    filters = listOf(
        methodCall(definingClass = "Lbrdw;", name = "a", returnType = "Lbrdx;", opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbwpw;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lomf;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

/** 26.47: row holder ool, list bwzs, row brlr/brmc, builders oim (O) and ooo (a). */
internal object CustomActionsListFingerprint2647 : Fingerprint(
    name = "O",
    parameters = listOf("Lagnt;"),
    returnType = "Lbrgh;",
    filters = listOf(
        methodCall(definingClass = "Lbwzs;", name = "<init>", opcode = Opcode.INVOKE_DIRECT, parameters = listOf("I")),
        methodCall(definingClass = "Lool;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

internal object CommonActionsListFingerprint2647 : Fingerprint(
    name = "O",
    parameters = listOf("Lagnt;"),
    returnType = "Lbrgh;",
    filters = listOf(
        methodCall(definingClass = "Lool;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
        methodCall(definingClass = "Lbwzs;", name = "<init>", opcode = Opcode.INVOKE_DIRECT, parameters = listOf("I")),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lool;", name = "r"),
    ),
)

internal object SettingsRowAddFingerprint2647 : Fingerprint(
    name = "O",
    parameters = listOf("Lagnt;"),
    returnType = "Lbrgh;",
    filters = listOf(
        methodCall(definingClass = "Lbucr;", name = "bg", opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbwzs;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwzs;", name = "h", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

internal object LegacySettingsRowAddFingerprint2647 : Fingerprint(
    name = "a",
    parameters = listOf("Z"),
    returnType = "Lbrel;",
    filters = listOf(
        methodCall(definingClass = "Lbucr;", name = "bg", opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbwzs;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbwzs;", name = "h", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

/** Legacy: Your profile's own row-add (kept, start) .. Offline maps' own call (kept, end). */
internal object LegacyYourProfileFingerprint2647 : Fingerprint(
    name = "a",
    parameters = listOf("Z"),
    returnType = "Lbrel;",
    filters = listOf(
        methodCall(definingClass = "Lbrmb;", name = "a", returnType = "Lbrmc;", opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbwzs;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lool;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

/** 26.49: row holder opj, list bxcc (constructed via superclass bxbv), builders ojk (Q) and opm (a). */
internal object CustomActionsListFingerprint2649 : Fingerprint(
    name = "Q",
    parameters = listOf("Laguj;"),
    returnType = "Lbrim;",
    filters = listOf(
        methodCall(definingClass = "Lbxbv;", name = "<init>", opcode = Opcode.INVOKE_DIRECT, parameters = listOf("I")),
        methodCall(definingClass = "Lopj;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

internal object CommonActionsListFingerprint2649 : Fingerprint(
    name = "Q",
    parameters = listOf("Laguj;"),
    returnType = "Lbrim;",
    filters = listOf(
        methodCall(definingClass = "Lopj;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
        methodCall(definingClass = "Lbxbv;", name = "<init>", opcode = Opcode.INVOKE_DIRECT, parameters = listOf("I")),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lopj;", name = "q"),
    ),
)

internal object SettingsRowAddFingerprint2649 : Fingerprint(
    name = "Q",
    parameters = listOf("Laguj;"),
    returnType = "Lbrim;",
    filters = listOf(
        methodCall(definingClass = "Lbqxe;", name = "aG", opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbxcc;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbxcc;", name = "h", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

internal object LegacySettingsRowAddFingerprint2649 : Fingerprint(
    name = "a",
    parameters = listOf("Z"),
    returnType = "Lbrgr;",
    filters = listOf(
        methodCall(definingClass = "Lbqxe;", name = "aG", opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbxcc;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lbxcc;", name = "h", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)

internal object LegacyYourProfileFingerprint2649 : Fingerprint(
    name = "a",
    parameters = listOf("Z"),
    returnType = "Lbrgr;",
    filters = listOf(
        methodCall(definingClass = "Lbroh;", name = "a", returnType = "Lbroi;", opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lbxcc;", name = "i", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lopj;", name = "e", opcode = Opcode.INVOKE_VIRTUAL),
    ),
)
