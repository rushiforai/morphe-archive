package dev.jason.gboardpatches.patches.gboard.features.writingtools

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.isFieldReference

/*
 * Writing-tools ambiguity shims.
 *
 * The 18.0.3 shims in GboardAiWritingToolsFlagValuePatch target internals that were
 * refactored (zqk/vow/vpc/wgv/hhs/mjn/ugw). These are the same fixes against the
 * classes that exist now: the ambiguity manager, the route object and the two enums
 * it compares.
 *
 * Located by shape against the 18.6.3 build: the manager holds two gates of the same
 * shape, "a" taking the route and returning the ambiguity enum with six registers and
 * "b" doing the same with seven, and both call the same three helpers with the intent
 * enum. On 18.8.1 the route stopped exposing the intent as a field and reads it through
 * a getter instead, which is the only difference in the shape.
 */

/** The V2 disambiguation gate: route in, ambiguity type out. */
internal val autoFixAmbiguityGate1881 = GboardMethodTarget(
    classType = "Lohu;",
    name = "a",
    parameterTypes = listOf("Loig;"),
    returnType = "Logs;",
)

/** The route's intent, a field on 18.6.3 and a getter now. */
private const val ROUTE_INTENT = "Loig;->f()Lbatv;"

/** INTENT_AUTO_FIX, the constant whose name survives obfuscation in the enum's clinit. */
private const val INTENT_AUTO_FIX = "Lbatv;->c:Lbatv;"

/** COMMAND_AMBIGUITY_TYPE_UNAMBIGUOUS, likewise. */
private const val INTENT_UNAMBIGUOUS = "Logs;->e:Logs;"

internal val gboardAiWritingTools1881AutoFixAcceptancePatch = bytecodePatch(
    description = "Let a confirmed INTENT_AUTO_FIX pass V2 disambiguation.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        findMutableMethodOrThrow(autoFixAmbiguityGate1881).applyAutoFixAcceptance1881()
    }
}

/**
 * MobileBERT's confirmed INTENT_AUTO_FIX is dropped by the ambiguity manager, so the
 * "fix" action never reaches a handler. Answer UNAMBIGUOUS for that one intent and
 * leave every other route to stock.
 */
internal fun MutableMethod.applyAutoFixAcceptance1881() {
    val instructions = implementation?.instructions
        ?: error("No writing-tools ambiguity implementation")
    check(implementation!!.registerCount == 6) {
        "Writing-tools ambiguity register drift"
    }

    // Stock reads the intent itself, so that read cannot mark our adapter. Stock never
    // compares against INTENT_AUTO_FIX, which makes that constant the reliable marker.
    val existing = instructions.count { it.isFieldReference(INTENT_AUTO_FIX) }
    if (existing != 0) {
        check(existing == 1) { "Duplicate INTENT_AUTO_FIX ambiguity delegates" }
        return
    }

    val continuation = instructions.first()
    addInstructionsWithLabels(
        0,
        """
            invoke-virtual {p1}, $ROUTE_INTENT
            move-result-object v0
            sget-object v1, $INTENT_AUTO_FIX
            if-ne v0, v1, :jasondev_auto_fix_stock_ambiguity
            sget-object v0, $INTENT_UNAMBIGUOUS
            return-object v0
        """.trimIndent(),
        ExternalLabel("jasondev_auto_fix_stock_ambiguity", continuation),
    )
}
