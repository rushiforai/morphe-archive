package app.ray.patches.ricoh.suppresswarning

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.ray.patches.shared.Constants.COMPATIBILITY_RICOH

@Suppress("unused")
val suppressPermissionWarningPatch = bytecodePatch(
    name = "Suppress permission warning",
    description = "Stops the \"not permitted to use all of this smart device's functions\" dialog " +
        "from appearing on the MFP screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RICOH)

    execute {
        val method = PermissionWarningFingerprint.method
        if (method.returnType != "V" || method.parameterTypes.isNotEmpty()) {
            throw PatchException(
                "Unexpected permission method ${method.name}${method.returnType}${method.parameterTypes}",
            )
        }
        val count = method.implementation?.instructions?.toList()?.size
            ?: throw PatchException("The permission method has no body")
        method.removeInstructions(0, count)
        method.addInstructions(0, "return-void")
    }
}
