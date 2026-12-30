package app.pepper.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private val COMPATIBILITY_PEPPER = Compatibility(
    name = "Pepper.com",
    packageName = "com.tippingcanoe.peppernl",
    targets = listOf(AppTarget(version = "7.09.02")),
)

/**
 * The coroutine that MainActivity starts on launch. It asks Google Play for update info and,
 * if an update has been available for 5 days or more, opens the "update available" dialog.
 *
 * All names in the app are obfuscated, but these two Kotlin null-check strings are not.
 */
private object CheckForUpdateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("getAppUpdateInfo(...)", "appUpdateManager"),
)

@Suppress("unused")
val disableUpdatePromptPatch = patch(
    name = "Disable update prompt",
    description = "Stops the app from asking to update every time it is opened.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PEPPER)

    execute {
        // Finish the coroutine before it contacts Google Play. Its result is never used.
        CheckForUpdateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
