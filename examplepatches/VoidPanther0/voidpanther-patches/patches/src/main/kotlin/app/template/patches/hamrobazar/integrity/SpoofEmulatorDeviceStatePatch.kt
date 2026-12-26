package app.template.patches.hamrobazar.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val spoofEmulatorDeviceStatePatch = patch(
    name = "Spoof Hamrobazar emulator device state",
    description = "Forces the client-side emulator flag to false so emulator checks do not trigger UI or telemetry gates.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        val classDef = DeviceDataEmulatorFingerprint.classDef
        val constructor = classDef.methods.first { method ->
            method.name == "<init>" &&
                method.parameterTypes.contains("Z") &&
                method.parameterTypes.contains("J")
        }
        // p7 is the boolean (isEmulator) parameter in (IIJJZI)V.
        constructor.addInstructions(0, "const/4 p7, 0x0")
    }
}
