package app.template.patches.hamrobazar.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val spoofRootedDeviceStatePatch = patch(
    name = "Spoof Hamrobazar rooted device state",
    description = "Forces the client-side rooted-device flag to false so root checks do not trigger UI or telemetry gates.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        val classDef = OsDataRootedFingerprint.classDef
        val constructor = classDef.methods.first { method ->
            method.name == "<init>" &&
                method.parameters.size == 1 &&
                method.parameterTypes.first() == "Z"
        }
        constructor.addInstructions(0, "const/4 p1, 0x0")
    }
}
