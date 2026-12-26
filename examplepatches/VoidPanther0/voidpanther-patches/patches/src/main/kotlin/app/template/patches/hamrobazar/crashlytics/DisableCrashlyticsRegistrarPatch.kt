package app.template.patches.hamrobazar.crashlytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val disableCrashlyticsRegistrarPatch = patch(
    name = "Disable Hamrobazar Crashlytics registrar",
    description = "Returns an empty component list from the Crashlytics registrar so Crashlytics services are not registered.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        CrashlyticsRegistrarGetComponentsFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object t0
                return-object t0
            """.trimIndent(),
        )
    }
}
