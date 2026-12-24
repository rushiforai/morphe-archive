package com.nth.patches.nodemotion.membership

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.nodemotion.shared.NodeMotionConstants.COMPATIBILITY_NODEMOTION
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val nodeMotionMembershipPatch = patch(
    name = "Unlock NodeMotion Membership",
    description = "Unlocks full membership and yearly subscription features in NodeMotion.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NODEMOTION)
    dependsOn(removePairipProtectionPatch)

    execute {
        // NodeMotion GDScript checks specifically for the "yearly_member" product ID in purchases report
        NodeMotionPurchasesJsonFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "{\"ok\":true,\"code\":0,\"message\":\"\",\"purchases\":[{\"products\":[\"yearly_member\"],\"state\":1,\"acknowledged\":true,\"auto_renewing\":true,\"time\":1700000000000,\"order_id\":\"\"}]}"
                return-object v0
            """.trimIndent()
        )
    }
}
