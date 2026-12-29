package app.notknownn.patches.oktransport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.oktransport.Constants.COMPATIBILITY_OKTRANSPORT

/**
 * Adds a KnownnPatches section to the remote /mas settings route with Export / Import of the web
 * app's localStorage favourites and recents. The work is done by the extension DEX:
 *
 * - `KPHook.install` registers the JS bridge and the WebViewClient after the app's own bridge;
 * - `KPHook.handleResult` completes the SAF create/open pickers from onActivityResult;
 * - the injected JS builds/validates the JSON and writes the whitelisted keys.
 *
 * Signed-in users keep Firestore as their source of truth, so an import only applies on this
 * device (it cannot write Firestore offline).
 */
@Suppress("unused")
val oktBackupPatch = patch(
    name = "KnownnPatches backup",
    description = "Adds a KnownnPatches section to back up and restore favourites and recents.",
    default = true
) {
    compatibleWith(COMPATIBILITY_OKTRANSPORT)

    // Built by the extensions/extension module (settings.gradle.kts configures it; the Gradle
    // plugin packages it at this classpath resource name). The patcher loads it with
    // classLoader.getResourceAsStream("extensions/extension.mpe") and merges the DEX before
    // execute() runs.
    extendWith("extensions/extension.mpe")

    execute {
        // Hook 1: MainActivity.onCreate, immediately after
        //   invoke-virtual {v0, v1, v2}, Landroid/webkit/WebView;->addJavascriptInterface(...)V
        // at MainActivity.smali:2746 on 1.53 (:2594 on 1.51). p0 is MainActivity (an
        // android.app.Activity); v0 still holds the WebView there (v1 LP4/J, v2 bridge name on
        // 1.53). No .locals change and no access to the package-private z field.
        val addInterfaceMethod = AddJavascriptInterfaceFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find MainActivity.onCreate(Landroid/os/Bundle;)V in OK Transporte Madrid 1.51/1.53."
            )

        val addInterfaceMatch = AddJavascriptInterfaceFingerprint.instructionMatchesOrNull?.firstOrNull()
            ?: throw PatchException(
                "Could not find the WebView.addJavascriptInterface(\"otmAndroidBridge\") call in " +
                    "MainActivity.onCreate (OK Transporte Madrid 1.51/1.53)."
            )

        addInterfaceMethod.addInstructions(
            addInterfaceMatch.index + 1,
            "invoke-static {p0, v0}, Lapp/notknownn/extension/oktransport/KPHook;->install(Landroid/app/Activity;Landroid/webkit/WebView;)V"
        )

        // Hook 2: MainActivity.onActivityResult(IILandroid/content/Intent;)V. The method has
        // .locals 0, so p0..p3 are the only registers; a void static call is safe. The app's own
        // body still runs afterwards (1.51: dead Q-map lookup; 1.53: super first, then the
        // R:LD/c map + Le4/l callback).
        val onActivityResultMethod = OnActivityResultFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find MainActivity.onActivityResult(IILandroid/content/Intent;)V in " +
                    "OK Transporte Madrid 1.51/1.53."
            )

        onActivityResultMethod.addInstructions(
            0,
            "invoke-static {p0, p1, p2, p3}, Lapp/notknownn/extension/oktransport/KPHook;->handleResult(Landroid/app/Activity;IILandroid/content/Intent;)V"
        )
    }
}
