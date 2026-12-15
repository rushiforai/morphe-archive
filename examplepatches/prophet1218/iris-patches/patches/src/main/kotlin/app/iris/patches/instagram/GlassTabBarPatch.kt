package app.iris.patches.instagram

import app.iris.patches.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/iris/extension/IrisGlass;"

/**
 * Instagram's main screen. Its class name and the Android method name are not obfuscated, so
 * this keeps matching across Instagram updates.
 */
object MainActivityWindowFocusFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/mainactivity/InstagramMainActivity;",
    name = "onWindowFocusChanged",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val glassTabBarPatch = patch(
    name = "Liquid glass tab bar",
    description = "Replaces the bottom tab bar with the floating liquid glass bar of the Iris app " +
        "(refraction, colour-adapting edge light, spring capsule, magnifying drop on press) that " +
        "collapses while scrolling, and gives Home a fixed full-width glass header and status bar. " +
        "Profile, search and messages stay as Instagram made them.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    extendWith("extensions/extension.mpe")

    execute {
        MainActivityWindowFocusFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION_CLASS->onFocus(Landroid/app/Activity;)V
            """
        )
    }
}
