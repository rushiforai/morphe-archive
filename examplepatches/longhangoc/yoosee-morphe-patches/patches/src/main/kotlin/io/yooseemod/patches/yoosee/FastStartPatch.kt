package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val fastStartPatch = patch(
    name = "Yoosee Fast Start",
    description = "Skips initializing third-party ad SDKs (AdMob, AppLovin, Pangle, TopOn) on launch when ad blocking is enabled, reducing startup delay, RAM, and battery usage.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        GwAdSdkInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->shouldSkipAdSdkInit()Z
                move-result v0
                if-eqz v0, :skip_morphe_fast_start
                return-void
                :skip_morphe_fast_start
                nop
            """
        )
    }
}
