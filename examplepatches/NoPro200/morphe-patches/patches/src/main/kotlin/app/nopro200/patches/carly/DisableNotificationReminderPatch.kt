package app.nopro200.patches.carly

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.nopro200.patches.shared.COMPATIBILITY_CARLY

/**
 * The prompt that asks the user to enable notifications. The whole feature funnels through this one
 * method: the app calls it from the dashboard and after a successful scan.
 *
 * The three-argument overload is the real implementation; the two-argument one and the `$default`
 * bridge both delegate to it, so emptying it disables every reminder at once.
 */
internal object PushPermissionPromptShowIfDueFingerprint : Fingerprint(
    definingClass = "Lcom/ivini/notifications/PushPermissionPrompt;",
    name = "showIfDue",
    returnType = "Z",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/ivini/notifications/PushPermissionPrompt\$Moment;",
        "Lkotlin/jvm/functions/Function0;",
    ),
)

/**
 * Stops the app from reminding the user to turn on notifications.
 *
 * The reminders come from the in-app dialog built by `PushPermissionPrompt.showIfDue`, which is
 * called on the dashboard and after a successful scan whenever notifications are off. Returning
 * early disables the dialog; the Android permission prompt the dialog would open is skipped too
 * (the user can still enable notifications from the system settings).
 */
@Suppress("unused")
val disableNotificationReminderPatch = patch(
    name = "Disable notification reminder",
    description = "Stops the app from reminding you to enable notifications on the dashboard and after " +
        "a successful scan. Notifications themselves can still be enabled in the system settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CARLY)

    execute {
        PushPermissionPromptShowIfDueFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
