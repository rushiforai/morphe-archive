package app.jofslash.patches.youtubekids.parent

import app.jofslash.patches.youtubekids.shared.Constants.COMPATIBILITY_YOUTUBE_KIDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "Lapp/jofslash/extension/youtubekids"

// The launcher activity: the keyword filter starts with the app.
internal object SplashScreenCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/kids/splash/SplashScreenActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// The player screen finds its "Watch next" header; the row of suggested videos is next to it.
internal object WatchNextHeaderFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "watch_next_header"),
        methodCall(name = "findViewById"),
    ),
)

// Fills in a category chip of the home screen (Explore, Music, Shows, ...).
internal object ChipBindFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("%s_chip_icon_%s", "CHIP_CLOUD_CHIP_ON_CLICK_LISTENER"),
)

// androidx MediaRouteButton, the Cast button.
internal object MediaRouteButtonFingerprint : Fingerprint(
    strings = listOf("showDialog(): Route chooser dialog already showing!"),
)

/** Makes the extension's option() return [value]. */
private fun BytecodePatchContext.setOption(extensionClass: String, value: String) {
    val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
    mutableClassDefBy(extensionClass).methods.single { it.name == "option" }.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            return-object v0
        """
    )
}

@Suppress("unused")
val filterKeywordsPatch = bytecodePatch(
    name = "Filter keywords",
    description = "Hides the videos whose title has one of the words set in the patch's options, on the home " +
            "screen, in search, on channels and under the player. Blocking a single video or channel is in " +
            "the app already: More options > Block.",
    default = true
) {
    category("Parents")
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    extendWith("extensions/youtubekids.mpe")

    val keywords by stringOption(
        key = "keywords",
        default = "",
        title = "Words",
        description = "Words or parts of titles to hide, separated by commas, for example: prank, challenge. " +
                "Upper and lower case don't matter. Empty: nothing is hidden.",
        required = false,
    )

    execute {
        setOption("$EXTENSION/KeywordFilter;", keywords ?: "")
        SplashScreenCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION/KeywordFilter;->start(Landroid/app/Activity;)V"
        )
    }
}

private val CATEGORIES = mapOf(
    "Explore" to "Explore",
    "Music" to "Music",
    "Shows" to "Shows",
    "Explore, Music and Shows" to "Explore, Music, Shows",
)

@Suppress("unused")
val hideCategoriesPatch = bytecodePatch(
    name = "Hide categories",
    description = "Hides categories at the top of the home screen, such as Explore, Music and Shows. Which ones " +
            "is set in the patch's options, by the names the app shows.",
    default = false
) {
    category("Parents")
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    extendWith("extensions/youtubekids.mpe")

    val categories by stringOption(
        key = "categories",
        default = "Explore, Music, Shows",
        values = CATEGORIES,
        title = "Categories",
        description = "Names of the categories to hide, as the app shows them, separated by commas. " +
                "In another language, use the names in that language.",
        required = true,
    )

    execute {
        setOption("$EXTENSION/Chips;", categories ?: "")
        ChipBindFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val setText = instructions.indices.lastOrNull { i ->
                val insn = instructions[i]
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let {
                            it.name == "setText" && it.definingClass == "Landroid/widget/TextView;"
                        }
            } ?: throw PatchException("Couldn't find where the chip gets its name")
            val text = getInstruction<FiveRegisterInstruction>(setText).registerC
            addInstruction(
                setText + 1,
                "invoke-static/range { v$text .. v$text }, $EXTENSION/Chips;->bind(Landroid/widget/TextView;)V"
            )
        }
    }
}

@Suppress("unused")
val hideSuggestedVideosPatch = bytecodePatch(
    name = "Hide suggested videos",
    description = "Hides \"Watch next\" and the row of suggested videos under the player, so a video doesn't " +
            "lead to the next one. The parental controls button stays.",
    default = false
) {
    category("Parents")
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    extendWith("extensions/youtubekids.mpe")

    execute {
        WatchNextHeaderFingerprint.let {
            val find = it.instructionMatches.last().index
            val result = it.method.getInstruction(find + 1)
            if (result.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Unexpected instruction after findViewById(watch_next_header)")
            }
            val header = (result as OneRegisterInstruction).registerA
            it.method.addInstruction(
                find + 2,
                "invoke-static/range { v$header .. v$header }, $EXTENSION/WatchNext;->hide(Landroid/view/View;)V"
            )
        }
    }
}

@Suppress("unused")
val hideCastButtonPatch = bytecodePatch(
    name = "Hide Cast button",
    description = "Hides the Cast button on the home screen, the player and in search.",
    default = false
) {
    category("Parents")
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    extendWith("extensions/youtubekids.mpe")

    execute {
        val button = MediaRouteButtonFingerprint.classDef
        mutableClassDefBy(button.type).methods.singleOrNull {
            it.name == "setVisibility" && it.parameterTypes.map { p -> p.toString() } == listOf("I")
        }?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION/CastButton;->visibility(I)I
                move-result p1
            """
        ) ?: throw PatchException("Couldn't find the Cast button's setVisibility")
    }
}
