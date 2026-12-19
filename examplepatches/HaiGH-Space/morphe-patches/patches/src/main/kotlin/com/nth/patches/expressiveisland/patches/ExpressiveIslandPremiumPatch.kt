package com.nth.patches.expressiveisland.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.expressiveisland.fingerprints.ExpressiveIslandCheckFreeIntegrationsLimitFingerprint
import com.nth.patches.expressiveisland.fingerprints.ExpressiveIslandCheckProProductFingerprint
import com.nth.patches.expressiveisland.fingerprints.ExpressiveIslandProBillingCacheSaveFingerprint
import com.nth.patches.expressiveisland.fingerprints.ExpressiveIslandProBillingStateToStringFingerprint
import com.nth.patches.expressiveisland.shared.ExpressiveIslandConstants.COMPATIBILITY_EXPRESSIVE_ISLAND
import com.nth.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val expressiveIslandPremiumPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Expressive Island Pro features, lifetime subscription status, and all premium integrations permanently.",
    default = true
) {
    compatibleWith(COMPATIBILITY_EXPRESSIVE_ISLAND)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force checkProProduct to return true for Pro products
        ExpressiveIslandCheckProProductFingerprint.method.returnEarly(true)

        // 2. Bypass free plan integration limits (allows unlimited integrations)
        ExpressiveIslandCheckFreeIntegrationsLimitFingerprint.method.returnEarly(true)

        // 3. Intercept billing cache saves (g52.q) to persist last_known_pro=true and last_known_lifetime=true
        // Smali: p0 = isPro (z) -> 1 (true), p2 = isLifetime (z3) -> 1 (true)
        ExpressiveIslandProBillingCacheSaveFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
                const/4 p2, 0x1
            """.trimIndent()
        )

        val billingStateClass = ExpressiveIslandProBillingStateToStringFingerprint.classDef

        // 4. Force ProBillingState constructor (<init>) to initialize with isPro=true (p5) and hasLifetimePurchase=true (p7)
        val constructor = billingStateClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Failed to resolve ProBillingState constructor")

        constructor.addInstructions(
            0,
            """
                const/4 p5, 0x1
                const/4 p7, 0x1
            """.trimIndent()
        )

        // 5. Intercept ProBillingState copy method to force isPro=true and hasLifetimePurchase=true
        // In copy method (e.g. n72.a(n72Var, z, z2, z3, z4, z5, z6, z7, ...)):
        // p5 = isPro (z5) -> 1 (true), p7 = hasLifetimePurchase (z7) -> 1 (true)
        // and-int/lit8 bitmaskReg, bitmaskReg, -81 clears bits 16 and 64 in copy bitmask so p5 and p7 are selected
        val stateCopyMethod = billingStateClass.methods.firstOrNull { (it.accessFlags and 0x8) != 0 && it.returnType == billingStateClass.type }
            ?: throw PatchException("Failed to resolve ProBillingState copy method")

        val bitmaskReg = "p${stateCopyMethod.parameters.size - 1}"
        stateCopyMethod.addInstructions(
            0,
            """
                const/4 p5, 0x1
                const/4 p7, 0x1
                and-int/lit8 $bitmaskReg, $bitmaskReg, -81
            """.trimIndent()
        )
    }
}


