package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX

@Suppress("unused")
val selfCompilePatch = bytecodePatch(
    name = "Compile after install",
    description = "Rooted phones only: once after each install or update, the app asks Android in the background to compile it ahead of time " +
        "(a sideloaded APK otherwise runs interpreted and slower). Does nothing without su.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/pcxcompile.mpe")

    execute {
        LdAppOnCreateFingerprint.method.addInstructions(0, "invoke-static/range {p0 .. p0}, Lapp/pcx/ext/PcxCompile;->start(Landroid/app/Application;)V")
    }
}
