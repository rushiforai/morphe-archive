package app.noam.patches.bump.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.shared.Constants

/** Gives the extension the app's context. */
internal val extensionHookPatch = bytecodePatch(
    description = "Connects the Morphe extension to the app.",
) {
    extendWith(Constants.EXTENSION_FILE)

    execute {
        // LocationApplication keeps onCreate() in its obfuscated parent class.
        var type: String? = Constants.APPLICATION
        while (type != null && type != "Landroid/app/Application;") {
            val classDef = classDefBy(type)
            val onCreate = classDef.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            if (onCreate != null) {
                // First of all, because onCreate() already picks the map engine.
                mutableClassDefBy(type).methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
                    .addInstruction(0, "invoke-static/range { p0 .. p0 }, ${Constants.UTILS}->onApplicationCreate(Landroid/app/Application;)V")
                return@execute
            }
            type = classDef.superclass
        }
        throw PatchException("No onCreate() in ${Constants.APPLICATION} or its parents")
    }
}
