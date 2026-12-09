package app.fblite.patches.font

import app.fblite.patches.settings.morpheSettingsPatch
import app.fblite.patches.shared.Constants.COMPATIBILITY_FACEBOOK_LITE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/fblite/extension/UseSystemFontPatch;"

@Suppress("unused")
val useSystemFontPatch = bytecodePatch(
    name = "Use system font",
    description = "Blocks the downloaded Meta fonts (Optimistic, Instagram Sans, emoji, ...) so the app falls back to the system font.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)

    dependsOn(morpheSettingsPatch)

    extendWith("extensions/fblite.mpe")

    execute {
        AttachBaseContextFingerprint.method.addInstructions(
            0,
            // attachBaseContext has 31 locals, so p1 is above v15 and needs the range form.
            """
                const-string v0, "use_system_font"
                invoke-static { v0 }, Lapp/fblite/extension/settings/PatchedFeatures;->mark(Ljava/lang/String;)V
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->blockDownloadedFonts(Landroid/content/Context;)V
            """
        )
    }
}
