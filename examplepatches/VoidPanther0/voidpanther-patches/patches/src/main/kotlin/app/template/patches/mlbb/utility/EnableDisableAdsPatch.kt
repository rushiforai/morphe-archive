package app.template.patches.mlbb.utility

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.mlbb.settings.MlbbActivityResumeFingerprint
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val enableDisableAdsPatch = patch(
    name = "Disable ads and promos",
    description = "Disables ad/promo SDK surfaces by default where supported..",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        val insertIndex = MlbbActivityResumeFingerprint.instructionMatches.first().index + 1
        MlbbActivityResumeFingerprint.method.addInstructions(
            insertIndex,
            """
                const-string v0, "disable_ads"
                const/4 v1, 0x1
                invoke-static { p0, v0, v1 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->setEnabled(Landroid/content/Context;Ljava/lang/String;Z)V
            """,
        )
    }
}
