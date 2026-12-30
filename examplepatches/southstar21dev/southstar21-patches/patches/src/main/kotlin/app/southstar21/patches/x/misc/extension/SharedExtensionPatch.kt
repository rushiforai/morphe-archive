package app.southstar21.patches.x.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.x.shared.takes
import app.southstar21.patches.x.shared.theOnly

private const val X_HOOKS = "Lapp/southstar21/extension/x/XHooks;"
private const val MAIN_ACTIVITY = "Lcom/x/android/main/MainActivity;"

/**
 * Bundles the X extension (extensions/x) into the app and tells it about the main activity. Every
 * X patch depends on this.
 */
val xSharedExtensionPatch = bytecodePatch {
    extendWith("extensions/x.mpe")

    execute {
        mutableClassDefBy(MAIN_ACTIVITY).methods
            .filter { it.name == "onCreate" && it.takes("Landroid/os/Bundle;") }
            .theOnly("onCreate in the main activity")
            .addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $X_HOOKS->onMainActivityCreate(Landroid/app/Activity;)V",
            )
    }
}
