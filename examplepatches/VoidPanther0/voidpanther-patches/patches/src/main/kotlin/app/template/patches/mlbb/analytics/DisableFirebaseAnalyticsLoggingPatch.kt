package app.template.patches.mlbb.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val disableFirebaseAnalyticsLoggingPatch = patch(
    name = "Disable Firebase Analytics event logging",
    description = "Drops events sent to Firebase Analytics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        // Void method: return early to drop the event.
        // If the switch is off, run the original code.
        FirebaseAnalyticsLogEventFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isFirebaseLoggingBlocked(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                return-void
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
