package app.template.patches.ninjavpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.requireExactlyOneMatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * Ninja VPN 1.4.8 anchors.
 *
 * The app is R8-obfuscated but keeps a readable skeleton:
 *  - Lm11;  ad availability predicate (reward timestamps)
 *  - Ld3;   ad preload manager + Dashboard-side ad plumbing
 *  - Ld03;  Firebase Analytics measurement enable/disable task
 *  - Lvj;   app event logger (local queue + upload to the Ninja edge)
 *  - Lml0;  "manifest" response parser: datacenter list from the edge
 *  - Lapp/ninjavpn/android/NinjaVPN;  Application
 *  - Lapp/ninjavpn/android/app/Dashboard;  main activity
 *  - Lkh0;  UI runnable that opens the rating sheet
 *
 * Every fingerprint pins class + method name + return type + parameters, and the
 * instruction helpers below fail closed when an anchor moves.
 */

internal val NinjaAdRewardGate = Fingerprint(
    definingClass = "Lm11;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

internal val NinjaAdPreload = Fingerprint(
    definingClass = "Ld3;",
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaAnalyticsMeasurementTask = Fingerprint(
    definingClass = "Ld03;",
    name = "a",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaEventUpload = Fingerprint(
    definingClass = "Lvj;",
    name = "e",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/HashMap;",
    ),
)

internal val NinjaDashboardResume = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/app/Dashboard;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaDashboardStart = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/app/Dashboard;",
    name = "y",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaRatingGate = Fingerprint(
    definingClass = "Lkh0;",
    name = "run",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaApplicationCreate = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/NinjaVPN;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaManifestParser = Fingerprint(
    definingClass = "Lml0;",
    name = "b",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
)

internal val NinjaCountryRowBind = Fingerprint(
    definingClass = "Ldt0;",
    name = "b",
    returnType = "V",
    parameters = listOf("I"),
)

internal val NinjaHomeListBuild = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/app/h;",
    name = "e",
    returnType = "V",
    parameters = emptyList(),
)

internal val NinjaSettingsSheetCreate = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/app/popups/sheets/SheetSettings;",
    name = "D",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/** Fail-closed fingerprint resolution used by the Ninja patches. */
internal fun Fingerprint.requireUniqueMethod(what: String): MutableMethod =
    requireExactlyOneMatch(matchAllOrNull(), what).method

/** Matches an invoke instruction that calls exactly [definingClass]→[name]. */
internal fun callsMethod(
    definingClass: String,
    name: String,
    returnType: String? = null,
): (com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean = { instruction ->
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
    reference != null &&
        reference.definingClass == definingClass &&
        reference.name == name &&
        (returnType == null || reference.returnType == returnType)
}

private fun MutableMethod.callIndices(
    what: String,
    anchor: (com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean,
): List<Int> {
    val matches = instructions.withIndex()
        .filter { (_, instruction) -> anchor(instruction) }
        .map { (index, _) -> index }
        .toList()
    if (matches.size != 1) {
        throw PatchException(
            "$what: expected exactly one anchored call, found ${matches.size} in $this. Re-audit.",
        )
    }
    return matches
}

/**
 * Replaces the `move-result` that consumes [anchor]'s return value with a constant.
 *
 * Used for boolean gates where the app's own code immediately branches on the
 * result: forcing the consumed value is safer than deleting the call (the call
 * may have side effects, and deleting instructions shifts every label).
 */
internal fun MutableMethod.forceMoveResultAfter(
    what: String,
    anchor: (com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean,
    value: Int,
) {
    require(value in -8..7) { "forceMoveResultAfter only encodes const/4 values, got $value" }
    val callIndex = callIndices(what, anchor).single()
    val list = instructions.toList()
    var moveIndex = -1
    for (index in callIndex + 1..minOf(callIndex + 4, list.lastIndex)) {
        when (list[index].opcode) {
            Opcode.MOVE_RESULT -> {
                moveIndex = index
                break
            }
            Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE -> break
            else -> continue
        }
    }
    if (moveIndex == -1) {
        throw PatchException("$what: no move-result follows the anchored call in $this. Re-audit.")
    }
    val register = (list[moveIndex] as OneRegisterInstruction).registerA
    // const/16 encodes any 8-bit register; const/4 only v0-v15.
    replaceInstruction(moveIndex, "const/16 v$register, 0x${value.toString(16)}")
}

/** Injects [smali] immediately before the single anchored call. */
internal fun MutableMethod.injectBeforeCall(
    what: String,
    anchor: (com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean,
    smali: String,
) {
    val callIndex = callIndices(what, anchor).single()
    addInstructions(callIndex, smali)
}

/**
 * Injects [smali] immediately before the single get/put-field instruction that
 * references [owner]→[name]. Used when a later instruction overwrites a parameter
 * register (e.g. `dt0.b(I)V` reuses `p0` for `Ldt0;->t:Lcs0;` at its tail).
 */
internal fun MutableMethod.injectBeforeFieldAccess(
    what: String,
    owner: String,
    name: String,
    smali: String,
) {
    val matches = instructions.withIndex().filter { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        reference != null && reference.definingClass == owner && reference.name == name
    }.toList()
    if (matches.size != 1) {
        throw PatchException(
            "$what: expected exactly one field access $owner->$name, found ${matches.size} in $this. Re-audit.",
        )
    }
    addInstructions(matches.single().index, smali)
}

/** Injects [smali] immediately before the method's last {@code return-void}. */
internal fun MutableMethod.injectBeforeLastReturn(what: String, smali: String) {
    val index = instructions.toList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (index < 0) {
        throw PatchException("$what: no return-void in $this. Re-audit.")
    }
    addInstructions(index, smali)
}
