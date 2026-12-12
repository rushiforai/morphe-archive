package semicoloncolonel.mobilestream.patches.peacock.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.peacock.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// The Peacock player has one SkipIntroRecapButton (a Compose view that keeps
// its name). Each time the player redraws its controls, it calls
// setSkipMarkerUiState with the button's state, which names the marker type
// (SkipIntro or SkipRecap) and the position to skip to, or null when no skip
// is offered. It then calls setOnClickListener with the tap action, a lambda
// that calls the player's own skip intro or skip recap callback.
//
// The patch hands both to the extension. When the state names an intro or a
// recap the user chose, the extension invokes the tap action once per window.

private const val AUTO_SKIP = "Lsemicoloncolonel/mobilestream/extension/peacock/misc/PeacockAutoSkip;"
private const val BUTTON = "Lcom/peacocktv/ui/playbackcomponents/skipintrorecapbutton/SkipIntroRecapButton;"

internal object SetSkipMarkerUiStateFingerprint : Fingerprint(
    definingClass = BUTTON,
    name = "setSkipMarkerUiState",
    returnType = "V",
)

internal object SetSkipClickListenerFingerprint : Fingerprint(
    definingClass = BUTTON,
    name = "setOnClickListener",
    returnType = "V",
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
        SetSkipMarkerUiStateFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, $AUTO_SKIP->onState(Ljava/lang/Object;)V",
        )
        SetSkipClickListenerFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, $AUTO_SKIP->onClickAction(Ljava/lang/Object;)V",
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
