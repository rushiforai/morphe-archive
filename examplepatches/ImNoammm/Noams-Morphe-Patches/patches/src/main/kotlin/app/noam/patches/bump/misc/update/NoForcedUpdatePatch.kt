package app.noam.patches.bump.misc.update

import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.wrapStreamDecoder

private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"

@Suppress("unused")
val noForcedUpdatePatch = bytecodePatch(
    name = "No forced update",
    description = "The app never locks you out to make you update. It keeps working until amo's server stops " +
        "accepting this version.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        // Bump asks the core "should we force an update?" through a stream; the answer it reads is always no.
        wrapStreamDecoder(
            "mobile_api_app_update", "CoreAppUpdateInternal_should_force_update",
            "${Constants.CORE_ANSWERS}->never($FUNCTION1)$FUNCTION1",
        )
    }
}
