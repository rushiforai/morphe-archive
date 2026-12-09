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

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

@Suppress("unused")
val useStandardApiEndpointsPatch = patch(
    name = "Use standard API endpoints",
    description = "Routes OTP verification and profile calls through standard v1 endpoints instead of v2 cryptogram endpoints.",
) {
    compatibleWith(airtelCompatibility)

    execute {
        val endpointConfigClass = mutableClassDefBy("LNc/f;")
        val method = endpointConfigClass.methods.firstOrNull {
            it.name == "d" && it.returnType == "Z" && it.parameters.isEmpty()
        } ?: throw PatchException("Could not find method: LNc/f;->d()Z")

        method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
