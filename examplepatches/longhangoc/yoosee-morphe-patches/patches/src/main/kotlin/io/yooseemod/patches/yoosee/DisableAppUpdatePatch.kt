package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val disableAppUpdatePatch = patch(
    name = "Disable Yoosee App Updates",
    description = "Disables in-app update checks and update prompt dialogs so the patched app is not overwritten. Controlled from in-app Mod Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        val voidBlockSmali = """
            invoke-static {}, $EXTENSION_CLASS->isDisableAppUpdate()Z
            move-result v0
            if-eqz v0, :skip_morphe_update_block
            return-void
            :skip_morphe_update_block
            nop
        """.trimIndent()

        AppUpdateCheckFingerprint.method.addInstructions(0, voidBlockSmali)
        AppUpdateDialogFingerprint.method.addInstructions(0, voidBlockSmali)

        AppUpdateShouldCheckFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isDisableAppUpdate()Z
                move-result v0
                if-eqz v0, :skip_morphe_should_update
                const/4 v0, 0x0
                return v0
                :skip_morphe_should_update
                nop
            """
        )
    }
}
