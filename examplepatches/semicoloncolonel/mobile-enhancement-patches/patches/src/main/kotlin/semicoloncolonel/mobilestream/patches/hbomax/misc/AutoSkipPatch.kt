package semicoloncolonel.mobilestream.patches.hbomax.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// The HBO Max player shows a Skip button for each skippable marker
// (TimedVideoMarker, from the player SDK, which keeps its name). When playback
// enters a marker, the skip view model (R8-renamed, n2q in 22.1.0.340) picks
// the button label from the marker's secondary type ("intro", "recap",
// "promo", and others) and, as its last step, stores the click action: a
// Kotlin Function0 that seeks past the marker, the same code a tap runs.
//
// The method is found by its TimedVideoMarker parameter and the type strings
// it compares. The patch calls the extension right after the action is
// stored, with the action and the marker. The extension invokes the action
// once per marker for the types the user chose.

private const val AUTO_SKIP = "Lsemicoloncolonel/mobilestream/extension/hbomax/misc/HboMaxAutoSkip;"

internal object SkipMarkerEnteredFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/discovery/player/common/models/TimedVideoMarker;"),
    strings = listOf("intro", "recap", "promo"),
)

private fun stub(name: String) = Fingerprint(definingClass = AUTO_SKIP, name = name, returnType = "Z")

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = "Auto-skip intro and recap (experimental)",
    description = "Automatically presses Skip Intro, Skip Recap, and the Skip button on the promos " +
        "HBO Max plays before a title. Each can be turned off on its own. Experimental.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PHONE_COMPATIBILITY, Constants.STREAM_PHONE_COMPATIBILITY)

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

    val promos by booleanOption(
        key = "skipPromos",
        default = true,
        title = "Skip promos",
        description = "Automatically skips the promos for other HBO Max titles that play before a movie or episode.",
        required = true,
    )

    execute {
        SkipMarkerEnteredFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            val store = instructions.getOrNull(returnIndex - 1)
            if (returnIndex < 0 || store?.opcode != Opcode.IPUT_OBJECT) {
                throw PatchException("Skip action store not found before the return")
            }
            // The register that still holds the click action just stored.
            val action = (store as TwoRegisterInstruction).registerA
            addInstruction(
                returnIndex,
                "invoke-static { v$action, p1 }, $AUTO_SKIP->onSkipAction(" +
                    "Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        fun bool(name: String, on: Boolean?) = stub(name).method.returnEarly(
            """
                const/4 v0, ${if (on == true) "0x1" else "0x0"}
                return v0
            """,
        )
        bool("skipIntros", intros)
        bool("skipRecaps", recaps)
        bool("skipPromos", promos)
    }
}
