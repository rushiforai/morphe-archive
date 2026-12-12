package semicoloncolonel.mobilestream.patches.mgm.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import semicoloncolonel.mobilestream.patches.mgm.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_DESCRIPTION
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_TITLE
import semicoloncolonel.mobilestream.patches.shared.misc.setAutoSkipOptions

// MGM+ 243 plays titles in the Amazon player (AmazonPlayerActivity). Its
// state, AmazonPlayerContract.AmazonPlayerState, carries the title's skip
// intro and skip recap windows (AmazonSkipIntro and AmazonSkipRecap, parsed
// from the timeline's skip elements). The screen shows each Skip button while
// the feature is playing inside its window, and a tap sends the SkipIntro or
// SkipRecap action to AmazonPlayerViewModel.handleViewAction, which seeks to
// the end of the window.
//
// The patch gives MgmAutoSkip each new view model and each new player state.
// MgmAutoSkip applies the screen's own test and sends the same action.
// MGM+ keeps these class, field, and method names, and the patch checks that
// each one is still there.

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/mgm/misc/MgmAutoSkip;"
private const val PLAYER = "Lcom/epix/presentation/amazonPlayer/"
private const val VIEW_MODEL = "${PLAYER}AmazonPlayerViewModel;"
private const val STATE = "${PLAYER}AmazonPlayerContract\$AmazonPlayerState;"
private const val ACTION = "${PLAYER}AmazonPlayerContract\$AmazonPlayerAction\$"
private const val SKIP_INTRO = "Lcom/epix/terraform/timeline/AmazonSkipIntro;"
private const val SKIP_RECAP = "Lcom/epix/terraform/timeline/AmazonSkipRecap;"

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = AUTO_SKIP_TITLE,
    description = AUTO_SKIP_DESCRIPTION,
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Presses Skip Intro.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Presses Skip Recap.",
        required = true,
    )

    execute {
        // The names MgmAutoSkip reads by reflection.
        fun requireFields(type: String, vararg names: String) {
            val fields = classDefBy(type).fields.map { it.name }.toSet()
            names.filterNot { it in fields }.takeIf { it.isNotEmpty() }?.let {
                throw PatchException("$type is missing $it")
            }
        }
        fun requireMethods(type: String, vararg names: String) {
            val methods = classDefBy(type).methods.map { it.name }.toSet()
            names.filterNot { it in methods }.takeIf { it.isNotEmpty() }?.let {
                throw PatchException("$type is missing $it")
            }
        }
        requireFields(STATE, "skipIntro", "skipRecap", "contentPosition")
        requireMethods(STATE, "isFeaturePlaying", "getHidesFullScreenUi")
        requireFields(SKIP_INTRO, "startTimeMs", "eventTimerMs", "endTimeMs")
        requireFields(SKIP_RECAP, "startTimeMs", "eventTimerMs", "endTimeMs")
        requireMethods(VIEW_MODEL, "handleViewAction")
        requireFields("${ACTION}SkipIntro;", "INSTANCE")
        requireFields("${ACTION}SkipRecap;", "INSTANCE")

        setAutoSkipOptions(intros, recaps)

        fun callBeforeReturns(type: String, filter: (List<String>) -> Boolean, call: String) {
            val constructors = mutableClassDefBy(type).methods.filter { method ->
                method.name == "<init>" && filter(method.parameterTypes.map { it.toString() })
            }
            if (constructors.isEmpty()) throw PatchException("$type constructor not found")
            constructors.forEach { constructor ->
                constructor.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                    .asReversed()
                    .forEach { constructor.addInstruction(it, call) }
            }
        }

        callBeforeReturns(VIEW_MODEL, { true }, "invoke-static/range { p0 .. p0 }, $EXTENSION->setViewModel(Ljava/lang/Object;)V")
        callBeforeReturns(STATE, { SKIP_INTRO in it }, "invoke-static/range { p0 .. p0 }, $EXTENSION->onState(Ljava/lang/Object;)V")
    }
}
