package app.template.patches.mlbb.detection

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val bypassDetectionPatch = patch(
    name = "Bypass emulator and root detection",
    description = "Forces root and emulator detection checks to return false when enabled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        UtilsIsRootFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isDetectionBypassEnabled(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )

        AndroidUtileCheckEmulatorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isDetectionBypassEnabled(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )

        AndroidUtileIsVpnConnectedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isVpnDetectionBypassed(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
