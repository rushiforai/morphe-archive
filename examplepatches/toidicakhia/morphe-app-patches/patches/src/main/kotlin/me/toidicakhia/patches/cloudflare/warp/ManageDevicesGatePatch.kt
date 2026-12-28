package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

private const val PATCH = "Bypass manage-devices gate"
private const val ROLE_PERMISSIONS = "Lcom/cloudflare/app/domain/warp/account/RolePermissions;"

@Suppress("unused")
val manageDevicesGatePatch = patch(
    name = PATCH,
    description = "Forces all RolePermissions flags true so parent-device management actions stay enabled.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)

    execute {
        val permissionsClass = mutableClassDefBy(ROLE_PERMISSIONS)
        val ctor = permissionsClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.returnType == "V" &&
                it.parameterTypes == listOf("Z", "Z", "Z", "Z", "Z")
        } ?: throw PatchException("$PATCH: RolePermissions constructor not found")
        ctor.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
                const/4 p3, 0x1
                const/4 p4, 0x1
                const/4 p5, 0x1
            """.trimIndent(),
        )
    }
}
