package app.template.patches.joplin.fontswap

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.joplin.joplinCompatibility

@Suppress("unused")
val joplinCustomFontPatch = bytecodePatch(
    name = "Joplin zero-flash custom font",
    description = "Flash-free custom font for all Joplin text. Hold the app icon and tap Font to choose one.",
    default = true,
) {
    compatibleWith(joplinCompatibility())
    dependsOn(joplinFontSettingsResourcesPatch, joplinNativeFontHooks)
}
