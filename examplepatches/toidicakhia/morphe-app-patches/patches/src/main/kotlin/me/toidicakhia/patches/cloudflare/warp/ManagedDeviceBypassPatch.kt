package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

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

    execute {
        val managerClass = mutableClassDefBy(POLICY_MANAGER)
        val policyFlow = managerClass.methods.firstOrNull {
            it.name == "b" && it.returnType == "Lio/reactivex/Flowable;" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("$PATCH: TunnelEnablePolicyManager.b() not found")
        // Emit a constant TRUE Flowable so the policy gate always allows enabling the tunnel.
        policyFlow.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static {v0}, Lio/reactivex/Flowable;->q(Ljava/lang/Object;)Lio/reactivex/internal/operators/flowable/FlowableJust;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        val requestClass = mutableClassDefBy(DEVICE_STATE_REQUEST)
        val ctor = requestClass.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 12
        } ?: throw PatchException("$PATCH: DeviceStateRequest primary constructor not found")
        // p3=always_on, p4=switch_locked.
        ctor.addInstructions(0, "const/4 p3, 0x0\nconst/4 p4, 0x0")
    }
}
