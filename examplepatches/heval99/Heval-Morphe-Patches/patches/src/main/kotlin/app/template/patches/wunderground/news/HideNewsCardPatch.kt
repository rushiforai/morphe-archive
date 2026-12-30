package app.template.patches.wunderground.news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_WUNDERGROUND
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Hide news card"
internal const val NEWS_CARD = 8

// The home page's cards by number, in order: 1 conditions, 5 map, 2 forecast, 3, 4 air quality, 7 sun and moon,
// 6 smart forecast, 8 news, 9 copyright.
internal object InitialCardsFingerprint : Fingerprint(
    definingClass = "Lcom/wunderground/android/weather/app/features/MainFeedCardsController;",
    name = "createInitialCardsList",
    returnType = "V",
    parameters = listOf(),
)

/** The `add` that puts [card] in the list: `const card`, `Integer.valueOf`, `move-result-object`, `List.add` with its answer unused. */
internal fun cardAdd(cards: MutableMethod, card: Int, patch: String): Int {
    val code = cards.implementation!!.instructions.toList()
    fun called(index: Int) = (code.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
    val at = code.indices.singleOrNull { (code[it] as? NarrowLiteralInstruction)?.narrowLiteral == card }
    if (at == null || called(at + 1)?.name != "valueOf" || code[at + 2].opcode != Opcode.MOVE_RESULT_OBJECT || called(at + 3)?.name != "add" ||
        code[at + 4].opcode == Opcode.MOVE_RESULT) {
        throw PatchException("$patch: card $card is not added as expected in ${cards.definingClass}->${cards.name}")
    }
    return at + 3
}

// 2026-12-23, 6.20.1: the card is left out where the list is first made; the app places its other cards by that list.
@Suppress("unused")
val hideNewsCardPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the news card on the home page.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WUNDERGROUND)

    execute {
        InitialCardsFingerprint.method.apply { removeInstruction(cardAdd(this, NEWS_CARD, PATCH)) }
    }
}
