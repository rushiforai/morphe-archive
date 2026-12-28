package app.template.patches.mlbb.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable Firebase Analytics collection",
    description = "Forces Firebase Analytics collection off when the app turns it on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        // p1 is the boolean parameter of this instance method.
        // If the switch is on, force it to false. If off, run the original code.
        FirebaseAnalyticsCollectionEnabledFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isFirebaseCollectionDisabled(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                const/4 p1, 0x0
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
