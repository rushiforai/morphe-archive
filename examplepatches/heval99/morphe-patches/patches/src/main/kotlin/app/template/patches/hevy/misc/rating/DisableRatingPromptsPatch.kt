package app.template.patches.hevy.misc.rating

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.hevy.pro.HermesBytecode
import app.template.patches.hevy.pro.editHevyBundle
import app.template.patches.hevy.pro.find
import app.template.patches.hevy.pro.functionNamed
import app.template.patches.hevy.pro.namesRead
import app.template.patches.hevy.pro.operand
import app.template.patches.hevy.pro.requireVersion99
import app.template.patches.hevy.pro.returnTrue
import app.template.patches.shared.Constants.COMPATIBILITY_HEVY

/** Decides after a workout: nothing, Play's rating sheet, or Hevy's own rating screen. */
internal const val RATING_AFTER_WORKOUT = "nthWorkoutRatingPromptBehaviour"
internal val RATING_ANSWERS = listOf("do-nothing", "show-native-prompt-immediately", "navigate-to-rating-screen")

/** "Don't ask again" of the review card in the feed. Only the card's own condition reads it. */
internal const val REVIEW_CARD_OFF = "get hasDisabledReviewRequests"

/** The new bytes by file offset. */
internal fun HermesBytecode.ratingPromptEdits(): Map<Int, ByteArray> {
    requireVersion99()
    val afterWorkout = functionNamed(RATING_AFTER_WORKOUT)
    // LoadConstString r, id (0x91 with a u32 id, 0x90 with u16) then Ret r (0x76): the function's own ways out.
    val answers = RATING_ANSWERS.map { answer ->
        val id = operand(answer, 4)
        val ways = find(afterWorkout, "91 ?? $id 76 ??").map { it to 8 } +
            if (id.endsWith("00 00")) find(afterWorkout, "90 ?? ${operand(answer, 2)} 76 ??").map { it to 6 } else emptyList()
        val (at, size) = ways.singleOrNull() ?: throw PatchException("$RATING_AFTER_WORKOUT returns \"$answer\" in ${ways.size} places, expected one")
        bytes.copyOfRange(afterWorkout.offset + at, afterWorkout.offset + at + size).also { code ->
            if (code[1] != code.last()) throw PatchException("$RATING_AFTER_WORKOUT does not return \"$answer\" as it is")
        }
    }
    val cardOff = functionNamed(REVIEW_CARD_OFF)
    if ("disabled_review_request" !in namesRead(cardOff)) throw PatchException("$REVIEW_CARD_OFF no longer reads disabled_review_request")
    // The stock answer for "not now" and for "don't ask again", in front of the questions.
    return mapOf(afterWorkout.offset to answers.first(), cardOff.offset to returnTrue())
}

// 2026-12-26, 3.6.2: read in the Hermes bundle. "Rate" entries the user taps are not touched.
@Suppress("unused")
val disableRatingPromptsPatch = rawResourcePatch(
    name = "Disable rating prompts",
    description = "Disables the prompts to rate the app after a workout and in the feed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEVY)

    execute { editHevyBundle { it.ratingPromptEdits() } }
}
