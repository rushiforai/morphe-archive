package app.brokenn.patches.angrybirds.fullscreen

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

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
