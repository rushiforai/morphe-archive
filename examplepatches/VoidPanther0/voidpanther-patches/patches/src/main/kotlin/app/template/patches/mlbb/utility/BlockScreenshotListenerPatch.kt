package app.template.patches.mlbb.utility

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mlbb.protection.ScreenshotListenerStartListenFingerprint
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_MOBILE_LEGENDS

@Suppress("unused")
val blockScreenshotListenerPatch = patch(
    name = "Block screenshot listener",
    description = "Prevents ScreenshotListener from registering screenshot callbacks.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MOBILE_LEGENDS)
    dependsOn(mlbbPatchSettingsPatch)

    execute {
        ScreenshotListenerStartListenFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/moba/unityplugin/Utile;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0 }, Lapp/morphe/extension/mlbb/MlbbPatchSettings;->isScreenshotListenerBlocked(Landroid/content/Context;)Z
                move-result t1
                if-eqz t1, :mlbb_settings_off
                return-void
            """,
            ExternalLabel("mlbb_settings_off", 0),
        )
    }
}
