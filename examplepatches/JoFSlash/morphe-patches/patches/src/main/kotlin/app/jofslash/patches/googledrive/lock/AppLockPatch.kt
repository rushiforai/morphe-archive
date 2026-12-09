package app.jofslash.patches.googledrive.lock

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private const val EXTENSION_PACKAGE = "app.jofslash.extension.googledrive"
private const val EXTENSION_CLASS = "Lapp/jofslash/extension/googledrive/AppLock;"

private val TIMES = mapOf(
    "Right away" to "0",
    "After 1 minute" to "60",
    "After 5 minutes" to "300",
)

internal object DriveApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/docs/drive/DriveApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

private val appLockManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            document.documentElement.insertBefore(
                document.createElement("uses-permission").apply {
                    setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                },
                application
            )
            application.appendChild(
                document.createElement("activity").apply {
                    setAttribute("android:name", "$EXTENSION_PACKAGE.LockActivity")
                    setAttribute("android:exported", "false")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                    // Turning the phone keeps the question on the screen.
                    setAttribute(
                        "android:configChanges",
                        "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|uiMode"
                    )
                }
            )
        }
    }
}

@Suppress("unused")
val appLockPatch = bytecodePatch(
    name = "App lock",
    description = "Asks for your fingerprint, face or the phone's PIN when Drive is opened, and hides it in the " +
            "recent apps' preview on Android 13 or newer. Only locks this app: the official Drive and Android's " +
            "file picker still show the files.",
    default = false
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    val lockAfter by stringOption(
        key = "lockAfter",
        default = "60",
        values = TIMES,
        title = "Lock again",
        description = "How long after you leave Drive it asks again.",
        required = true,
    ) { it in TIMES.values }

    extendWith("extensions/googledrive.mpe")
    dependsOn(appLockManifestPatch)

    execute {
        DriveApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, $lockAfter
                move-object/from16 v1, p0
                invoke-static { v1, v0 }, $EXTENSION_CLASS->install(Landroid/app/Application;I)V
            """
        )
    }
}
