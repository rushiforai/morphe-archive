package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/HoldSpeed;"

/** The long press of the player view, which opens the settings sheet. */
private object PlayerViewOnLongPressFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/CinemanaPlayerView;",
    name = "onLongPress",
)

/** Every touch of the player view, used to know when the finger is lifted. */
private object PlayerViewOnTouchEventFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/CinemanaPlayerView;",
    name = "onTouchEvent",
)

@Suppress("unused")
val holdSpeedPatch = patch(
    name = "Hold for speed",
    description = "Press and hold on the player to play at 2x, and release to go back. " +
        "The long press no longer opens the player settings, use the settings button instead.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    extendWith("extensions/extension.mpe")

    execute {
        PlayerViewOnLongPressFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $EXTENSION_CLASS->onLongPress(Landroid/view/View;Landroid/view/MotionEvent;)V
                return-void
            """
        )

        PlayerViewOnTouchEventFingerprint.method.addInstructions(
            0,
            "invoke-static {p0, p1}, $EXTENSION_CLASS->onTouch(Landroid/view/View;Landroid/view/MotionEvent;)V"
        )
    }
}
