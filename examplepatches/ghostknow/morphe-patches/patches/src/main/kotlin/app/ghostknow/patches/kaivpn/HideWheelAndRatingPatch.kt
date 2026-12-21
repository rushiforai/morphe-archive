package app.ghostknow.patches.kaivpn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_KAIVPN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Hide the redundant UI left over from the time/ads system.
 *
 * 1. **Lucky-wheel card** — the connection-status screen carries a card that
 *    holds the banner-ad slot, the "Enjoying Kai VPN?" rating prompt and the
 *    lucky wheel ("Need more time? Spin the wheel" + GO + the result label).
 *    With unlimited time and no ads the whole card is dead weight, so it is
 *    set to GONE. The card is identified structurally: the view-binding class
 *    whose constructor takes a `LuckyWheelView` parameter; within that
 *    constructor the first `MaterialCardView` field store is the wheel card.
 *
 * 2. **Rating dialog** — a separate "rate us" dialog pops up every third run
 *    until the user rates (or ignores it forever). The `RUN_COUNT % 3 == 0`
 *    remainder check is forced to a non-zero value so the dialog never shows.
 *
 * Both targets are located by stable type/string anchors rather than R8 names.
 */
@Suppress("unused")
val hideWheelAndRatingPatch = patch(
    name = "Hide lucky wheel and rating prompts",
    description = "Hides the lucky-wheel card (banner slot, rating prompt, wheel + GO button) on the connection-status screen and disables the \"rate us\" dialog that pops up every third run.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KAIVPN)
    execute {
        hideLuckyWheelCard()
        disableRatingDialog()
    }
}

private fun hideLuckyWheelCard() {
    // The view-binding class for the connection-status layout: the only
    // constructor in the app that takes a LuckyWheelView.
    val bindingClass = classDefBy { classDef ->
        classDef.methods.any { method ->
            method.name == "<init>" &&
                method.parameterTypes.contains("Lrubikstudio/library/LuckyWheelView;")
        }
    }
    val mutableBinding = mutableClassDefBy(bindingClass)
    val constructor = mutableBinding.methods.first { method ->
        method.name == "<init>" &&
            method.parameterTypes.contains("Lrubikstudio/library/LuckyWheelView;")
    }
    val instructions = constructor.instructions

    // The first MaterialCardView field store is the lucky-wheel card (the
    // binding stores its constructor parameters in field order; the wheel card
    // is stored before the update card).
    val cardStoreIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.IPUT_OBJECT &&
            (instruction.reference as? FieldReference)?.type ==
            "Lcom/google/android/material/card/MaterialCardView;"
    }
    if (cardStoreIndex < 0) {
        throw PatchException("Could not locate the lucky-wheel card field in the binding constructor.")
    }
    val cardField = (instructions[cardStoreIndex] as ReferenceInstruction).reference as FieldReference

    // Append `card.setVisibility(View.GONE)` right before the constructor's
    // return. v0/v1 (the `this` and first-parameter registers) are dead by
    // then — every parameter has been stored into a field — so they are
    // reused as scratch registers.
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) {
        throw PatchException("Could not locate the binding constructor's return.")
    }
    constructor.addInstructions(
        returnIndex,
        """
        iget-object v0, v0, ${cardField.definingClass}->${cardField.name}:${cardField.type}
        const/16 v1, 0x8
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        """.trimIndent(),
    )
}

private fun disableRatingDialog() {
    // The method that checks "RUN_COUNT % 3 == 0 && !RATED" to decide whether
    // to inflate the rating dialog.
    val (classDef, method) = findRatingDialogMethod()
        ?: throw PatchException("Could not locate the rating dialog method.")
    val mutableClass = mutableClassDefBy(classDef)
    val mutableMethod = mutableClass.methods.firstOrNull {
        it.name == method.name &&
            it.parameterTypes == method.parameterTypes &&
            it.returnType == method.returnType
    } ?: throw PatchException("Could not re-find the rating dialog method.")
    val instructions = mutableMethod.instructions

    // Force the remainder to a non-zero value so the "show dialog" branch is
    // never taken: rem-int/lit8 vX, vY, 0x3 -> const vX, 0x1.
    val remIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.REM_INT_LIT8 ||
            instruction.opcode == Opcode.REM_INT ||
            instruction.opcode == Opcode.REM_LONG
    }
    if (remIndex < 0) {
        throw PatchException("Could not locate the RUN_COUNT remainder check.")
    }
    val destinationRegister = (instructions[remIndex] as TwoRegisterInstruction).registerA
    mutableMethod.replaceInstruction(
        remIndex,
        if (destinationRegister <= 15) {
            "const/4 v$destinationRegister, 0x1"
        } else {
            "const v$destinationRegister, 0x1"
        },
    )
}

private fun findRatingDialogMethod(): Pair<
    com.android.tools.smali.dexlib2.iface.ClassDef,
    com.android.tools.smali.dexlib2.iface.Method,
>? {
    for (classDef in classDefByStrings("RUN_COUNT")) {
        for (method in classDef.methods) {
            val strings = method.instructionsOrNull
                ?.mapNotNull { instruction ->
                    (instruction as? ReferenceInstruction)?.reference as? StringReference
                }
                ?.map { it.getString() }
                ?: continue
            if ("RUN_COUNT" in strings && "RATED" in strings) {
                return classDef to method
            }
        }
    }
    return null
}
