package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * The blue "Car info" pill above the car map's "Where to?" bar.
 *
 * `com.waze.main_screen.g.c` is the pill view. Its synthetic `(Context, byte[])` constructor
 * builds the car instance and immediately calls `e()`, which raises the flag `d(String)` checks
 * before showing the view. The only caller of `e()` is the Compose factory for this pill, so
 * making `e()` hide the view leaves that flag false and the pill stays GONE when its label is
 * set. The street-name pill is a subclass that never calls `e()`, so it is left alone.
 */
private val CarInfoReadyFingerprint = Fingerprint(
    definingClass = "Lcom/waze/main_screen/g/c;",
    name = "e",
    parameters = emptyList(),
    returnType = "V",
)

@Suppress("unused")
val hideCarInfoPatch = bytecodePatch(
    name = "Hide car info button",
    description = "Hides the blue Car info button on the car map.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Android Auto")

    execute {
        markPresent("hide-car-info")
        val method = CarInfoReadyFingerprint.method
        val body = method.implementation
            ?: throw PatchException("hideCarInfoPatch: e() has no implementation")
        if (body.registerCount < 2) {
            throw PatchException("hideCarInfoPatch: e() has no register for the hide call")
        }
        method.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Lcom/waze/main_screen/g/c;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )
        patchLog("hideCarInfoPatch: car info pill hidden at ${method.definingClass}->${method.name}")
    }
}
