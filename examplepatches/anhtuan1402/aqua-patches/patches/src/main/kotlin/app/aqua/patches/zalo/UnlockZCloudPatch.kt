package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ZCloudFeatureEnableFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("zalo_cloud@z_cloud@enable"),
    ),
)

private object ZCloudPlanPrefFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        string("ZALO_CLOUD_SUBSCRIPTION_PLAN_"),
    ),
)

@Suppress("unused")
val unlockZCloudPatch = patch(
    name = "Unlock ZCloud",
    description = "Unlock ZCloud features. Does not increase My Documents capacity (server side checks). Turning this on may hide Google Drive backup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Enable ZCloud feature config flag.
        ZCloudFeatureEnableFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static {}, $ZCLOUD_UNLOCK->isEnabled()Z
                move-result v0
                if-eqz v0, :aqua_zcloud_default
                const/4 v0, 0x1
                return v0
                :aqua_zcloud_default
                nop
            """.trimIndent(),
        )

        // 2. Override cached ZCloud subscription plan getter and active-plan helpers.
        val planMatch = ZCloudPlanPrefFingerprint.matchOrNull()
        if (planMatch != null) {
            val planMethod = planMatch.method
            val subClass = mutableClassDefBy(planMethod.definingClass)
            planMethod.addInstructions(
                0,
                """
                    invoke-static {}, $ZCLOUD_UNLOCK->isEnabled()Z
                    move-result v0
                    if-eqz v0, :aqua_zcloud_plan_default
                    const/4 v0, 0x1
                    return v0
                    :aqua_zcloud_plan_default
                    nop
                """.trimIndent(),
            )

            for (method in subClass.methods) {
                if (method.name == planMethod.name) continue
                if (method.parameterTypes.isNotEmpty()) continue
                val insns = method.implementation?.instructions?.toList() ?: continue
                val touchesSubInfo = insns.any { insn ->
                    insn is ReferenceInstruction &&
                        (insn.reference as? MethodReference)?.definingClass?.endsWith("CloudSubscriptionInfo;") == true
                }
                if (method.returnType == "I" && touchesSubInfo) {
                    method.addInstructions(
                        0,
                        """
                            invoke-static {}, $ZCLOUD_UNLOCK->isEnabled()Z
                            move-result v0
                            if-eqz v0, :aqua_zcloud_sub_i_default
                            const/4 v0, 0x1
                            return v0
                            :aqua_zcloud_sub_i_default
                            nop
                        """.trimIndent(),
                    )
                } else if (method.returnType == "Z" && touchesSubInfo) {
                    method.addInstructions(
                        0,
                        """
                            invoke-static {}, $ZCLOUD_UNLOCK->isEnabled()Z
                            move-result v0
                            if-eqz v0, :aqua_zcloud_sub_z_default
                            const/4 v0, 0x1
                            return v0
                            :aqua_zcloud_sub_z_default
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        attachAquaSettings("attachZCloud")
    }
}
