package app.template.patches.mlbb.utility

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.privacy.NativeLoginAndroidIdFingerprint
import app.template.patches.mlbb.privacy.NativeLoginMacAddressFingerprint
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val spoofDeviceIdsPatch = patch(
    name = "Spoof device identifiers",
    description = "Returns mock values for Android ID, MAC address and device identifiers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        NativeLoginAndroidIdFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                const-string v1, "android_id"
                invoke-static { t0, v1 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->spoofDeviceId(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                if-eqz v2, :mlbb_settings_off
                return-object v2
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )

        NativeLoginMacAddressFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                const-string v1, "mac"
                invoke-static { t0, v1 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->spoofDeviceId(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                if-eqz v2, :mlbb_settings_off
                return-object v2
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
