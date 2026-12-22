package app.crack.patches.palace

import app.crack.patches.pairip.pairipLicensePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.crack.patches.telemetry.disableTelemetryPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

internal const val EXTENSION_CLASS = "Lapp/crack/extension/ScriptLoader;"
private const val REACT_INSTANCE_CLASS = "Lcom/facebook/react/runtime/ReactInstance;"
private const val CALL_INVOKER_HOLDER_CLASS = "Lcom/facebook/react/turbomodule/core/CallInvokerHolderImpl;"

/**
 * Declares the extension's `BackgroundService`, which keeps the app running while a plugin's task
 * does (`holdBackground`). Crack already asks for `FOREGROUND_SERVICE` and `WAKE_LOCK`;
 * Android 14 and later also want the permission of the service's type. Android's dialog that exempts
 * the app from battery optimization (`requestIgnoreBatteryOptimizations`) wants its own permission.
 */
private fun declareBackgroundService() = document("AndroidManifest.xml").use { document ->
    val manifest = document.documentElement
    val application = document.getElementsByTagName("application").item(0) as Element
    listOf("FOREGROUND_SERVICE", "FOREGROUND_SERVICE_DATA_SYNC", "WAKE_LOCK", "REQUEST_IGNORE_BATTERY_OPTIMIZATIONS").forEach { name ->
        val permission = "android.permission.$name"
        val permissions = document.getElementsByTagName("uses-permission")
        if ((0 until permissions.length).any { (permissions.item(it) as Element).getAttribute("android:name") == permission }) return@forEach
        manifest.insertBefore(document.createElement("uses-permission").apply { setAttribute("android:name", permission) }, application)
    }
    application.appendChild(
        document.createElement("service").apply {
            setAttribute("android:name", "app.crack.extension.BackgroundService")
            setAttribute("android:exported", "false")
            setAttribute("android:foregroundServiceType", "dataSync")
        },
    )
}

/**
 * Embeds the Palace runtime and the extension that runs it, its plugins, and the Inject JavaScript
 * patch's scripts before Crack's bundle. It has no name, so it is never offered on its own: the
 * patcher applies it exactly when a patch that depends on it is applied. Every patch depends on it,
 * so the license check and telemetry patches it depends on are in every build.
 */
val palacePatch = patch {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(pairipLicensePatch, disableTelemetryPatch)

    extendWith("extensions/inject.mpe")

    execute {
        embedPalace()
        // The extension's native libraries: palace.native's Nitro module (Bridge.kt) and the
        // SQLite of the plugins' databases (DatabaseMethods.kt).
        embedNativeLibraries()
        // "Palace 정보" in the app's settings: the plugins of the build and the open-source licenses.
        embedPalacePlugin("about")

        // The extension needs a context to find its files and start the download early.
        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->onApplicationCreate(Landroid/content/Context;)V",
        )

        // Run the scripts through the delegate itself, before it loads Crack's bundle.
        // The delegate is an anonymous class of ReactInstance, which it holds in a field. The
        // extension takes that instance's JavaScript call invoker to install palace.native with.
        val delegateClass = LoadScriptFromFileFingerprint.classDef
        val instanceField = delegateClass.fields.singleOrNull { it.type == REACT_INSTANCE_CLASS }
            ?: throw PatchException("${delegateClass.type} does not hold exactly one ReactInstance")
        listOf(LoadScriptFromFileFingerprint, LoadScriptFromAssetsFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    iget-object t0, p0, ${delegateClass.type}->${instanceField.name}:$REACT_INSTANCE_CLASS
                    invoke-virtual { t0 }, $REACT_INSTANCE_CLASS->getJSCallInvokerHolder()$CALL_INVOKER_HOLDER_CLASS
                    move-result-object t0
                    invoke-static { p0, t0 }, $EXTENSION_CLASS->beforeBundle(Lcom/facebook/react/bridge/JSBundleLoaderDelegate;$CALL_INVOKER_HOLDER_CLASS)V
                """,
            )
        }

        declareBackgroundService()
    }
}
