package app.template.patches.shazam.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SHAZAM
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Disable nags"
internal const val REVIEW_SHOWN_KEY = "pk_has_shown_review_prompt"

// Home screen cards that ask for something, by the text of their toString().
internal const val SURVEY_CARD = "NpsAnnouncement(href="
internal const val QUICK_TILE_CARD = "QuickTileAnnouncement(exclusivityGroupId="
internal const val POPUP_CARD = "PopupAnnouncement(exclusivityGroupId="

// Decides whether the rating prompt is due (17.3.0: one case of the merged lambda a5b).
internal object ReviewDueFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(REVIEW_SHOWN_KEY),
)

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** Sets the register of the if-eqz at [index] to false in front of it, also for jumps to the test. */
private fun MutableMethod.forceFalse(index: Int) {
    val register = (implementation!!.instructions[index] as OneRegisterInstruction).registerA
    if (register > 15) throw PatchException("$PATCH: the test in $definingClass uses v$register")
    addInstructionsAtControlFlowLabelChecked(index, "const/4 v$register, 0x0")
}

/**
 * Hides the card whose toString() starts with [text]. The source of each card builds it once, behind an
 * if-eqz whose other way returns no card.
 */
private fun BytecodePatchContext.hideCard(text: String, maxDistance: Int) {
    val type = Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        parameters = emptyList(),
        strings = listOf(text),
    ).classDef.type
    val source = Fingerprint(
        name = "invoke",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("Ljava/lang/Object;"),
        filters = listOf(newInstance(type)),
    ).method
    val insns = source.implementation!!.instructions.toList()
    val create = insns.indices.filter {
        insns[it].opcode == Opcode.NEW_INSTANCE && ((insns[it] as ReferenceInstruction).reference as TypeReference).type == type
    }.singleOrNull() ?: throw PatchException("$PATCH: $text is not built once")
    // The result of a call: "there is a tile to offer", or "this card may be shown".
    val test = (create - 1 downTo maxOf(2, create - maxDistance)).firstOrNull { i ->
        insns[i].opcode == Opcode.IF_EQZ && insns[i - 1].opcode in setOf(Opcode.CHECK_CAST, Opcode.MOVE_RESULT)
    } ?: throw PatchException("$PATCH: no check in front of $text")
    source.forceFalse(test)
}

// 2026-12-23, 17.3.0: every edit takes the way the app already has for "nothing to show". The "last Shazam",
// "no match" and offline result cards are results, not nags, and stay.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the rating prompt, the survey card and the cards that suggest Shazam's shortcuts.",
) {
    compatibleWith(COMPATIBILITY_SHAZAM)

    execute {
        // `if (!shown.contains(key)) { if (this.enabled) due = true }`: enabled reads false.
        val review = ReviewDueFingerprint.method
        val insns = review.implementation!!.instructions.toList()
        val key = insns.indices.filter { insns[it].string() == REVIEW_SHOWN_KEY }.singleOrNull()
            ?: throw PatchException("$PATCH: $REVIEW_SHOWN_KEY is not read once")
        val test = (key + 1..minOf(key + 8, insns.size - 1)).firstOrNull {
            insns[it].opcode == Opcode.IF_EQZ && insns[it - 1].opcode == Opcode.IGET_BOOLEAN
        } ?: throw PatchException("$PATCH: the rating prompt has no switch after $REVIEW_SHOWN_KEY")
        review.forceFalse(test)

        hideCard(SURVEY_CARD, maxDistance = 6)
        hideCard(QUICK_TILE_CARD, maxDistance = 2)
        hideCard(POPUP_CARD, maxDistance = 2)
    }
}
