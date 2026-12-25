package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"

// ChromeTabbedActivity steht im Manifest und behält ihren Namen; dispatchKeyEvent überschreibt
// eine Framework-Methode und heißt deshalb ebenfalls unverändert.
private object DispatchKeyEventFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
    name = "dispatchKeyEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
)

@Suppress("unused")
val pageKeysPatch = patch(
    name = "E-Ink: Page with the volume keys",
    description = "Volume up = one page up, volume down = one page down (instead of volume).",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("keys"))

    extendWith("extensions/extension.mpe")

    execute {
        DispatchKeyEventFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION->pageKeys(Landroid/view/KeyEvent;)Landroid/view/KeyEvent;
                move-result-object p1
            """
        )
    }
}
