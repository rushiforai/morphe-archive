package semicoloncolonel.mobilestream.patches.disney.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.disney.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// The Disney+ phone player has one skip button, a
// DisneyTertiaryButtonComposeView. When playback enters an intro, recap, or
// credits window, the skip-button presenter gives it the matching id
// (R.id.skipIntro, R.id.skipRecap, R.id.skipCredits), fades it in, and sets
// its click listener, which seeks past the window as a tap does.
//
// The view class keeps its name. The patch calls the extension at the top of
// its public setOnClickListener(View.OnClickListener), and the extension runs
// the listener for the view once it is on screen when the id is the intro or
// recap one the user chose.

private const val AUTO_SKIP = "Lsemicoloncolonel/mobilestream/extension/disney/misc/DisneyAutoSkip;"

internal object SkipButtonSetOnClickListenerFingerprint : Fingerprint(
    definingClass = "Lcom/bamtechmedia/dominguez/core/composedesigncomponents/button/tertiary/DisneyTertiaryButtonComposeView;",
    name = "setOnClickListener",
    returnType = "V",
    parameters = listOf("Landroid/view/View\$OnClickListener;"),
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
        SkipButtonSetOnClickListenerFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $AUTO_SKIP->onClickListener(" +
                "Landroid/view/View;Landroid/view/View\$OnClickListener;)V",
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
