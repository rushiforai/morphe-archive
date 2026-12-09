/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

private data class LicenseTarget(
    val classType: String,
    val signatureLabel: String,
    val predicate: (MutableMethod) -> Boolean,
)

@Suppress("unused")
val disableLicenseCheckPatch = patch(
    name = "Disable license check",
    description = "Disables PairIP license verification and its termination runnable.",
) {
    compatibleWith(airtelCompatibility)

    execute {
        val targets = listOf(
            LicenseTarget(
                classType = "Lcom/pairip/licensecheck/LicenseClient;",
                signatureLabel = "checkLicense",
                predicate = { it.name == "checkLicense" },
            ),
            LicenseTarget(
                classType = "Lcom/pairip/licensecheck/LicenseClient\$1;",
                signatureLabel = "run()V",
                predicate = { it.name == "run" && it.returnType == "V" && it.parameters.isEmpty() },
            ),
        )

        targets.forEach { target ->
            val method = mutableClassDefBy(target.classType).methods.firstOrNull(target.predicate)
                ?: throw PatchException("Could not find method: ${target.classType}->${target.signatureLabel}")
            method.addInstructions(0, "return-void")
        }
    }
}
