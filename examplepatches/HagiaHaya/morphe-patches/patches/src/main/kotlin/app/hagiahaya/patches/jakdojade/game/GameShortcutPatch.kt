package app.hagiahaya.patches.jakdojade.game

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_JAKDOJADE
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/jakdojade/GameShortcut;"

@Suppress("unused")
val gameShortcutPatch = patch(
    name = "Add mini-game shortcut",
    description = "Adds the built-in mini-game to the menu shown when you long-press " +
        "the Jakdojade icon. Open Jakdojade once to add the shortcut.",
    default = false
) {
    compatibleWith(COMPATIBILITY_JAKDOJADE)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "publish")

        SplashScreenOnCreateFingerprint.let {
            it.method.addInstruction(
                it.instructionMatches.first().index + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->publish(Landroid/content/Context;)V"
            )
        }
    }
}
