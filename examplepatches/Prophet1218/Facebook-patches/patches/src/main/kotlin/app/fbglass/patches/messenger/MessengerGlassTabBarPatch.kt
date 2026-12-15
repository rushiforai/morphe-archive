@file:Suppress("DEPRECATION")

package app.fbglass.patches.messenger

import app.fbglass.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.fbglass.patches.shared.declaredInHierarchy
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodeContext
import app.morphe.patcher.patch.patch
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lapp/fbglass/extension/MsgGlass;"

/** Messenger's home screen. A manifest component, so its name is never obfuscated. */
private const val MAIN_ACTIVITY = "Lcom/facebook/messenger/neue/MainActivity;"

@Suppress("unused")
val messengerGlassTabBarPatch = patch(
    name = "Liquid glass tab bar",
    description = "Replaces the bottom tab bar with the floating liquid glass bar of the Lucent and Iris apps " +
        "(refraction, colour-adapting edge light, spring capsule, magnifying drop on press). " +
        "Use it together with HushMessenger, with its Floating tab bar turned on.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MESSENGER)

    extendWith("extensions/extension.mpe")

    execute {
        // The start of the home screen's onCreate. The extension only watches the screen from
        // here (it touches no view yet), and does nothing on any other screen sharing that method.
        val onCreate = bytecodeContext.declaredInHierarchy(MAIN_ACTIVITY, "onCreate", "Landroid/os/Bundle;")
        if (onCreate == null) {
            // A future app version without this screen: the bar stays the app's own, patching goes on.
            Logger.getLogger("LiquidGlassTabBar").warning(
                "Liquid glass tab bar: the main screen's onCreate was not found in this version, skipped"
            )
            return@execute
        }
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onCreate(Landroid/app/Activity;)V",
        )
    }
}
