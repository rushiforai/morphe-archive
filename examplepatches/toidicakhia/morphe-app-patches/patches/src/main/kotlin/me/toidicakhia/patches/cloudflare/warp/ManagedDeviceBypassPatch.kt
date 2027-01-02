package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.requireLocalRegisters

private const val PATCH = "Managed device posture bypass"
private const val POLICY_MANAGER = "Lcom/cloudflare/app/domain/emm/TunnelEnablePolicyManager;"
private const val DEVICE_STATE_REQUEST = "Lcom/cloudflare/app/data/warpapi/DeviceStateRequest;"

@Suppress("unused")
val managedDeviceBypassPatch = patch(
    name = PATCH,
    description = "Bypasses the terms/managed-device tunnel enable policy gate and reports always_on/switch_locked false for device state requests.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val managerClass = mutableClassDefBy(POLICY_MANAGER)
        val policyFlow = managerClass.methods.firstOrNull {
            it.name == "b" && it.returnType == "Lio/reactivex/Flowable;" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("$PATCH: TunnelEnablePolicyManager.b() not found")
        // Bypass the terms-acceptance filter, but keep the real always-on setting.
        // Returning constant TRUE here disables the launch switch whenever the
        // VPN is connected, so the user cannot turn the tunnel off.
        policyFlow.requireLocalRegisters(1, PATCH)
        policyFlow.addInstructions(
            0,
            """
                invoke-static {}, $WARP_EXTRA_RUNTIME->managedDevicePostureBypass()Z
                move-result v0
                if-eqz v0, :warp_extra_managed_policy_stock
                iget-object v0, p0, Lcom/cloudflare/app/domain/emm/TunnelEnablePolicyManager;->b:Lcom/cloudflare/app/domain/emm/AppConfigurationStore;
                iget-object v0, v0, Lcom/cloudflare/app/domain/emm/AppConfigurationStore;->b:Lio/reactivex/processors/BehaviorProcessor;
                return-object v0
                :warp_extra_managed_policy_stock
            """.trimIndent(),
        )

        val requestClass = mutableClassDefBy(DEVICE_STATE_REQUEST)
        val ctor = requestClass.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 12
        } ?: throw PatchException("$PATCH: DeviceStateRequest primary constructor not found")
        // p3=always_on, p4=switch_locked.
        ctor.addInstructions(
            0,
            """
                invoke-static {p3}, $WARP_EXTRA_RUNTIME->managedDeviceAlwaysOn(Z)Z
                move-result p3
                invoke-static {p4}, $WARP_EXTRA_RUNTIME->managedDeviceSwitchLocked(Z)Z
                move-result p4
            """.trimIndent(),
        )
    }
}
