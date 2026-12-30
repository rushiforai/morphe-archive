package app.template.patches.mlbb.protection

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val bypassVerificationPatch = patch(
    name = "Bypass native library verification",
    description = "Forces dynamic library verification checks to succeed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        DynamicSOLoaderVerifyFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isVerificationBypassEnabled(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                sget-object v0, Lcom/moba/unityplugin/DynamicSOLoader${'$'}VerifyResult;->kSucceeded:Lcom/moba/unityplugin/DynamicSOLoader${'$'}VerifyResult;
                return-object v0
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
