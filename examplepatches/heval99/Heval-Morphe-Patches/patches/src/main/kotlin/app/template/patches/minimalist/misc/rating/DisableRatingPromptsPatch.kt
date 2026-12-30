package app.template.patches.minimalist.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_MINIMALIST
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Disable rating prompts"

// Each prompt has its own Remote Config value, read in one place. The keys are also in the map of default
// values, but there no such call follows. Match indices: 0 = the key, 1 = the read, 2 = its result.
internal open class PromptDayFingerprint(key: String) : Fingerprint(
    filters = listOf(
        string(key),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "J", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
    ),
)

internal object ReviewDayFingerprint : PromptDayFingerprint("ASK_FOR_REVIEW_AT_DAY_X")
internal object SecondReviewDayFingerprint : PromptDayFingerprint("ASK_FOR_REVIEW_AT_DAY_X_2ND_TIME")
internal object RecommendDayFingerprint : PromptDayFingerprint("ASK_RECOMMEND_TO_FRIEND_AT_DAY_X")
internal object SurveyDayFingerprint : PromptDayFingerprint("ASK_FOR_SURVEY_AT_DAY_X")

// Match indices: 2 = the result, 3 = the jump over the value for a missing config (which is: ask).
internal open class PromptSwitchFingerprint(key: String) : Fingerprint(
    filters = listOf(
        string(key),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.GOTO, location = MatchAfterImmediately()),
    ),
)

internal object ReviewAfterFavoriteFingerprint : PromptSwitchFingerprint("ASK_FOR_REVIEW_AFTER_ADDING_FAVORITE")
internal object ReviewAfterBlockingFingerprint : PromptSwitchFingerprint("ASK_FOR_REVIEW_AFTER_BLOCKING_APP")

/** A million days: never passes, and leaves room for the app to add to it. */
internal const val NEVER = "0xf4240"

/**
 * The prompts that come after a number of days are due on a day that never comes. The two review prompts
 * after adding a favorite and after blocking an app are switched off with the app's own switch, whether or
 * not a config was fetched. The review and feedback entries in the settings are untouched.
 */
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = PATCH,
    description = "Disables the review, recommend and survey prompts.",
) {
    compatibleWith(COMPATIBILITY_MINIMALIST)

    execute {
        // Several prompts share a method, so every place is found first and the last one is changed first.
        val days = listOf(ReviewDayFingerprint, SecondReviewDayFingerprint, RecommendDayFingerprint, SurveyDayFingerprint).map {
            val result = it.instructionMatches[2].index
            it.method.requireNoBranchTargetAt(result + 1, PATCH)
            val register = it.method.getInstruction<OneRegisterInstruction>(result).registerA
            Insert(it.method, result + 1, "const-wide/32 v$register, $NEVER")
        }
        val switches = listOf(ReviewAfterFavoriteFingerprint, ReviewAfterBlockingFingerprint).map {
            val result = it.instructionMatches[2].index
            val register = it.method.getInstruction<OneRegisterInstruction>(result).registerA
            val answered = it.method.getInstruction<BuilderOffsetInstruction>(result + 1).target.location.index
            Insert(it.method, answered, "const/16 v$register, 0x0")
        }
        (days + switches).sortedByDescending { it.index }.forEach {
            it.method.addInstructionsAtControlFlowLabelChecked(it.index, it.smali)
        }
    }
}

private class Insert(val method: MutableMethod, val index: Int, val smali: String)
