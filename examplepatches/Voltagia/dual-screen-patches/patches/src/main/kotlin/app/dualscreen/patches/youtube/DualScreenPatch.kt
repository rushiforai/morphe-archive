package app.dualscreen.patches.youtube

import app.dualscreen.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val EXTENSION_CLASS = "Lapp/dualscreen/extension/DualScreenPatch;"
private const val HOST_ACTIVITY_CLASS_NAME = "app.dualscreen.extension.VideoHostActivity"

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MoveUiOptionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "moveUiToSmallScreen",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val dualScreenPatch = patch(
    name = "Dual screen",
    description = "For dual-screen handhelds such as the AYN Thor. Plays the video full screen on the " +
        "bigger screen, while the app with comments, description and recommended videos stays on the smaller screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    val moveUiToSmallScreen by booleanOption(
        key = "moveUiToSmallScreen",
        default = true,
        title = "Open YouTube on the small screen",
        description = "When YouTube opens on the bigger screen, move it to the smaller screen " +
            "so the video can use the bigger one.",
        required = true,
    )

    execute {
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS->" +
                "onMainActivityCreate(Landroid/app/Activity;Landroid/os/Bundle;)V",
        )

        if (moveUiToSmallScreen == false) {
            MoveUiOptionFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }

        // Fallback window for the video, used if the device refuses a Presentation window.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", HOST_ACTIVITY_CLASS_NAME)
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:taskAffinity", "app.dualscreen.videohost")
                setAttribute("android:resizeableActivity", "true")
                setAttribute("android:theme", "@android:style/Theme.Black.NoTitleBar.Fullscreen")
            }
        }
    }
}
