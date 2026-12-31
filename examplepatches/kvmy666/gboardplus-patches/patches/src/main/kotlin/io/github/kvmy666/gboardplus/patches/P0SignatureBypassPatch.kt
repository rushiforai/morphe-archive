package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.GboardTarget
import java.util.logging.Logger

private val logger = Logger.getLogger("GboardPlus.P0SignatureBypass")

/**
 * Makes the resolved signature gate accept the patched APK by returning true before it compares the
 * signing certificate digests.
 */
val p0SignatureBypassPatch: Patch = patch(
    name = null,
    description = "Forces the Gboard signature gate method to return true, so the repackaged APK passes " +
        "the certificate check.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        val target = GboardTarget.resolveSignatureGate()
        val mutableClass = mutableClassDefBy(target.classDef)

        val gateMethod = mutableClass.methods.firstOrNull { method ->
            method.name == target.method.name &&
                method.parameterTypes.map { it.toString() } ==
                target.method.parameterTypes.map { it.toString() } &&
                method.returnType == target.method.returnType
        } ?: throw PatchException(
            "Could not find the resolved gate method in ${target.classDef.type} after making it mutable"
        )

        gateMethod.returnEarly(true)

        logger.info(
            "signature bypass: forced ${target.classDef.type}->${target.method.name} to return true"
        )
    }
}
