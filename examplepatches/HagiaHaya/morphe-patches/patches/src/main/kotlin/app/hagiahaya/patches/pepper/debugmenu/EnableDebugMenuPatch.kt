package app.hagiahaya.patches.pepper.debugmenu

import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/EnableDebugMenuPatch;"

@Suppress("unused")
val enableDebugMenuPatch = patch(
    name = "Enable debug menu",
    description = "Adds a setting to show the hidden debug menu of the developers of Pepper " +
        "at the top right of the home screen. Some of its actions can break the app.",
    default = false
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "addDebugMenu")

        addPatchedFeature("enableDebugMenu")

        MainActivityOnCreateOptionsMenuFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->addDebugMenu(Landroid/app/Activity;Landroid/view/Menu;)V"
        )
    }
}
