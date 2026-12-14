package app.morphe.patches.xphero

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.xphero.shared.Constants

@Suppress("unused")
val xpHeroDisablePairipPatch = bytecodePatch(
    name = "XP Hero | Disable PairIP license check",
    description = "Bypasses Java PairIP LicenseClient.checkLicense() to prevent 'Get this app from Play' on sideloaded builds.",
) {
    compatibleWith(Constants.XP_HERO)

    execute {
        val licenseClient = mutableClassDefBy("Lcom/pairip/licensecheck/LicenseClient;")
        licenseClient.methods
            .filter { it.name == "checkLicense" || it.name == "processResponse" }
            .forEach { method ->
                method.addInstruction(0, "return-void")
            }
    }
}
