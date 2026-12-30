package app.quetta.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import app.quetta.patches.shared.Constants.PACKAGE_NAME
import java.util.logging.Logger

private val logger = Logger.getLogger("QuettaPatches")

// DevToolsServer.a() calls into native code (N.VJZZ) to start the DevTools remote debugging
// server (USB / chrome://inspect). Making it a no-op keeps remote debugging off for good.
private val EnableDevToolsServerFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/DevToolsServer;",
    name = "a",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(string("devtools.remote_debugging.allowed")),
)

// DevToolsServer.checkDebugPermission(int, int) checks the custom ".permission.DEBUG".
private val CheckDebugPermissionFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/DevToolsServer;",
    name = "checkDebugPermission",
    parameters = listOf("I", "I"),
    returnType = "Z",
)

// DevToolsActivity.launchDevToolsActivity(WebContents) opens the in-app DevTools screen.
private val LaunchDevToolsActivityFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/devtools/DevToolsActivity;",
    name = "launchDevToolsActivity",
    parameters = listOf("Lorg/chromium/content_public/browser/WebContents;"),
    returnType = "V",
)

// Hidden developer preference screen, opened by a secret settings entry.
// Its setup hook (o2) is called from hb4.m2() during creation.
private val HiddenDevActivitySetupFingerprint = Fingerprint(
    definingClass = "Lcom/safebrowser/cloak/dev/DevActivity;",
    name = "o2",
    parameters = emptyList(),
    returnType = "V",
)

@Suppress("unused")
val removeDebugInfoPatch = patch(
    name = "Remove debug info",
    description = "Disables remote page debugging (DevTools server and DevTools screen), " +
        "the hidden developer preference screen and removes the 'Debug web pages' permission."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    execute {
        // 1. Remote debugging (DevTools server) is never enabled.
        EnableDevToolsServerFingerprint.method.returnEarly()

        // 2. Any debug permission check is denied.
        CheckDebugPermissionFingerprint.method.returnEarly(false)

        // 3. The in-app DevTools screen cannot be opened.
        LaunchDevToolsActivityFingerprint.method.returnEarly()

        // 4. The hidden DevActivity closes itself before building any UI.
        HiddenDevActivitySetupFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """
        )

        // 5. Remove the custom "Debug web pages" permission from the manifest.
        // Matches both the original and a package-renamed ("cloned") variant of the permission name.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permission = manifest.root.children("permission").firstOrNull {
                val name = it.attribute("android:name") ?: return@firstOrNull false
                name == "$PACKAGE_NAME.permission.DEBUG" || name.endsWith(".permission.DEBUG")
            }
            if (permission != null) {
                val permissionName = permission.attribute("android:name")
                permission.remove()
                logger.info("Removed $permissionName from the manifest.")
            } else {
                logger.warning("Permission $PACKAGE_NAME.permission.DEBUG not found (skipped).")
            }
        }
    }
}
