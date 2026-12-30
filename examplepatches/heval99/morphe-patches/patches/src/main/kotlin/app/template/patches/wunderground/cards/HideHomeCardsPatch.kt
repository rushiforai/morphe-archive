package app.template.patches.wunderground.cards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_WUNDERGROUND
import app.template.patches.wunderground.news.InitialCardsFingerprint
import app.template.patches.wunderground.news.cardAdd
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Hide home cards"
private const val LIST = "Ljava/util/List;"

/** A home page card "Hide home cards" can remove, by its number. 1 (conditions, also loads the page's data), 9 and 11 always stay. */
private class HideableCard(val card: Int, key: String, title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title card from the home page.",
        required = true,
    )
}

private val HIDEABLE_CARDS = listOf(
    HideableCard(5, "hideMap", "Map"),
    HideableCard(2, "hideDailyForecast", "Daily forecast"),
    HideableCard(3, "hideHourly", "Hourly forecast"),
    HideableCard(4, "hideAirQuality", "Air quality"),
    HideableCard(7, "hideSunAndMoon", "Sun and moon"),
    HideableCard(6, "hideSmartForecast", "Smart forecast", default = true),
)

// Runs after every settings or location change. When a remote flag excludes the premium features it takes out the
// smart forecast card (6) if the list has it, but with List.remove(int): the entry at position 6.
internal object UpdateCardsFingerprint : Fingerprint(
    definingClass = "Lcom/wunderground/android/weather/app/features/MainFeedCardsController;",
    name = "updateCardsList",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "isPremiumExcluded", returnType = "Z"),
        methodCall(definingClass = LIST, name = "contains"),
        methodCall(definingClass = LIST, name = "remove", parameters = listOf("I")),
    ),
)

// 2026-12-24, 6.20.1: the chosen cards are left out where the list is first made, as "Hide news card" does (both can
// be used together). In the stock list card 6 happens to be at position 6; with an earlier card gone it is not, and
// the app would take out another card or crash. So it now removes the card itself, which it has just looked up.
@Suppress("unused")
val hideHomeCardsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the cards you choose on the home page.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WUNDERGROUND)
    HIDEABLE_CARDS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_CARDS.filter { it.option.value == true }.map { it.card }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no card is chosen; turn on at least one option or leave the patch off")
        }

        // Find everything before the first edit.
        val cards = InitialCardsFingerprint.method
        val adds = hidden.map { cardAdd(cards, it, PATCH) }
        val update = UpdateCardsFingerprint.method
        val (contains, remove) = UpdateCardsFingerprint.instructionMatches.drop(1).map { it.index }
        val code = update.implementation!!.instructions.toList()
        val card = (code[contains] as FiveRegisterInstruction).registerD
        // Between the two: the answer, the branch and the list again, none of them in the card's register.
        if (code[remove + 1].opcode == Opcode.MOVE_RESULT_OBJECT ||
            code.subList(contains + 1, remove).any { it !is OneRegisterInstruction || it.registerA == card }
        ) {
            throw PatchException("$PATCH: the smart forecast card is removed differently in ${update.definingClass}->${update.name}")
        }

        adds.sortedDescending().forEach { cards.removeInstruction(it) }
        val list = (code[remove] as FiveRegisterInstruction).registerC
        update.replaceInstruction(remove, "invoke-interface { v$list, v$card }, $LIST->remove(Ljava/lang/Object;)Z")
    }
}
