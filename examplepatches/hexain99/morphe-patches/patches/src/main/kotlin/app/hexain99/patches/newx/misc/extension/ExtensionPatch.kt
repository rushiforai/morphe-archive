package app.hexain99.patches.newx.misc.extension

import app.hexain99.patches.newx.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/**
 * Same hook point Piko uses for its NewX extension (`newXInitHook`): `onCreate` of the app's
 * `Application` subclass, `Lcom/x/android/XApplication;` in NewX.
 * Both bundles insert at index 0, so the hooks coexist in either patching order.
 */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    superclass = "Landroid/app/Application;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Adds this bundle's extension and gives it the application context at startup.
 * Every patch that calls extension code must depend on this patch.
 */
val extensionPatch = patch {
    extendWith("extensions/newx.mpe")

    execute {
        // NewX's onCreate uses 19 registers, so p0 is v18; plain invoke-static only reaches v0-v15.
        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_PACKAGE/Utils;->onCreate(Landroid/app/Application;)V",
        )
    }
}
