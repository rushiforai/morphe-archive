package app.brokenn.patches.angrybirds.fullscreen

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * The Rovio Fusion engine keeps the surface at 16:9 and lets the system letterbox it, which on
 * a 20:9 phone leaves an 87 px black strip next to the camera cutout. Opting the game window
 * into `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` lets it draw into that area instead, so the
 * frame becomes [0,0][2400,1080] and nothing is clipped away.
 *
 * The call is injected at the very top of `App.onCreate`, before the engine creates its
 * surface, and only uses v0..v2, which the method already declares.
 */
internal object AppCreateFingerprint : Fingerprint(
    definingClass = "Lcom/rovio/fusion/App;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

@Suppress("unused")
val enableDisplayCutoutPatch = bytecodePatch(
    name = "Enable display cutout",
    description = "Allows the game to render into the display cutout area, removing black bars " +
        "on tall aspect ratio screens.",
) {
    compatibleWith(COMPATIBILITY_ANGRY_BIRDS)

    execute {
        AppCreateFingerprint.method.addInstructions(0, """
            invoke-virtual {p0}, Lcom/rovio/fusion/App;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
            move-result-object v1
            const/4 v2, 0x1
            iput v2, v1, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
            invoke-virtual {v0, v1}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
        """)
    }
}
