package app.template.patches.firefox

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY

@Suppress("unused")
val landscapePatch = patch(
    name = "Landscape navigation bar",
    description = "Keeps the navigation bar filled in landscape, with three layouts.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)
    extendWith("extensions/extension.mpe")

    execute {
        // Firefox empties its navigation bar unless the window is tall and not wide.
        val methods = mutableClassDefBy("Lorg/mozilla/fenix/ext/ContextKt;").methods
        mapOf("isTallWindow" to "0x1", "isWideWindow" to "0x0").forEach { (name, answer) ->
            val method = methods.firstOrNull { it.name == name }
                ?: throw PatchException("$name not found.")
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, Lapp/template/extension/Landscape;->force(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :usual
                    const/4 v0, $answer
                    return v0
                """,
                ExternalLabel("usual", method.getInstruction(0)),
            )
        }
    }
}
