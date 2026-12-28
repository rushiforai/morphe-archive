package app.template.patches.mlbb.update

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val disableInAppUpdatePromptPatch = patch(
    name = "Disable in-app update prompt",
    description = "Stops the in-app update check from reporting an available update.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        InAppUpdateCheckFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isUpdatePromptBlocked(Landroid/content/Context;)Z
                move-result t0
                if-eqz t0, :mlbb_settings_off
                return-void
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )

        InAppUpdateIsAvailableFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isUpdatePromptBlocked(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                const/4 t0, 0x0
                return t0
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
