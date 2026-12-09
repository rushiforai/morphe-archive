package semicoloncolonel.mobilestream.patches.primevideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import semicoloncolonel.mobilestream.patches.primevideo.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Prime Video has two player interfaces, and the patch presses the Skip button
// in both, through the app's own click handler.
//
// The newer interface (UIPlayerV2) describes each contextual button with a
// ContextualButtonModel: its type (SKIP_INTRO, SKIP_RECAP, SKIP for ads,
// NEXT_UP, and others), the playhead it skips to, and its onClick lambda. For
// Skip Intro and Skip Recap, SkipScenePlaybackFeature builds the model when
// playback enters the intro or recap, and the lambda launches the same seek a
// tap does. The patch calls the extension from the end of the model's
// constructor with the type, the target playhead, and the lambda. The
// extension invokes the lambda once per window for the types the user chose.
//
// The older interface shows a SkipSceneButton view with show(ElementType),
// where the type is INTRO or RECAP. The patch calls the extension at the start
// of show(), and the extension clicks the button once it is on screen.
//
// Prime Video keeps these class and member names in its builds.

private const val AUTO_SKIP = "Lsemicoloncolonel/mobilestream/extension/primevideo/misc/PrimeVideoAutoSkip;"

private const val BUTTON_TYPE =
    "Lcom/amazon/video/sdk/chrome/playbackfeature/v2/context/controllers/contexualbuttons/model/ContextualButtonType;"

internal object ContextualButtonModelInitFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/video/sdk/chrome/playbackfeature/v2/context/controllers/contexualbuttons/model/ContextualButtonModel;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        BUTTON_TYPE,
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/Long;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Integer;",
        "Lkotlin/jvm/functions/Function0;",
    ),
)

internal object LegacySkipSceneButtonShowFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/playbackclient/skipscene/SkipSceneButton;",
    name = "show",
    returnType = "V",
    parameters = listOf("Lcom/amazon/atvtransitiontimecodeservice/types/ElementType;"),
)

private fun stub(name: String) = Fingerprint(definingClass = AUTO_SKIP, name = name, returnType = "Z")

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = "Auto-skip intro and recap (experimental)",
    description = "Automatically presses Skip Intro and Skip Recap. Each can be turned off on its " +
        "own. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(renameSharedPermissionsPatch)
    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Automatically presses Skip Intro.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Automatically presses Skip Recap.",
        required = true,
    )

    execute {
        // The model's constructor only stores its arguments, so p1 (type),
        // p5 (target playhead) and p9 (onClick) still hold them at the return.
        ContextualButtonModelInitFingerprint.method.apply {
            val returnIndex = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex < 0) throw PatchException("ContextualButtonModel constructor has no return")
            addInstruction(
                returnIndex,
                "invoke-static { p1, p5, p9 }, $AUTO_SKIP->onButtonModel(" +
                    "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        LegacySkipSceneButtonShowFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $AUTO_SKIP->onLegacyShow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        fun bool(name: String, on: Boolean?) = stub(name).method.returnEarly(
            """
                const/4 v0, ${if (on == true) "0x1" else "0x0"}
                return v0
            """,
        )
        bool("skipIntros", intros)
        bool("skipRecaps", recaps)
    }
}
