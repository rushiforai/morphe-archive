package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import hooman.morphe.patches.swiftkey.mods.modsSettingsScreenPatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

private const val LAYOUT_STUDIO_SCREEN =
    "Lapp/morphe/extension/swiftkey/mods/layout/LayoutStudioScreen;"

@Suppress("unused")
val layoutStudioPatch = bytecodePatch(
    name = "Layout Studio (visual layout editor)",
    description = "Author: ElectroUndead · source: https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice\n\nAdds the built-in visual Layout Studio inside Mod settings to edit keys, rows, widths, popups, and hints live without rebuilding the APK, with import/export support.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsSettingsScreenPatch, customLayoutsPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        mutableClassDefBy(LAYOUT_STUDIO_SCREEN)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find LayoutStudioScreen.isPatchEnabled()")
    }
}
