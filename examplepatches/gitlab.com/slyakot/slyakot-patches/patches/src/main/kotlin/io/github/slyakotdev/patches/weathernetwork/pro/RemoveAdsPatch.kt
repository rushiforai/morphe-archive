package io.github.slyakotdev.patches.weathernetwork.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.slyakotdev.patches.weathernetwork.misc.pairIpStripPatch
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads in The Weather Network 7.18.1.11215 and 8.0.0.12544: " +
        "the home-screen banner, \"Test Ad\" and \"Ad-Free\" upsell, by reporting the " +
        "RevenueCat \"ad-free\" entitlement as active. Also removes the PairIP packaging " +
        "protection that otherwise stops a re-signed build from starting, and restores " +
        "the app's hidden strings and native libraries.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(pairIpStripPatch)

    execute {
        if (mutableClassDefByOrNull("Lcom/pelmorex/gap/MainApplication;") != null) {
            patchAdFreeEntitlementMapper()
        } else {
            val adFreeMethod = AdFreeEntitlementFingerprint.matchOrNull()?.method
                ?: error("Could not locate the ad-free entitlement check (Lvm/a;->e)")

            adFreeMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
    }
}

/**
 * In 8.0 (React Native) the RevenueCat CustomerInfo JS shape is built by
 * EntitlementInfosMapperKt.map. Its `entitlements.active` map decides the
 * app's `isAdFree` state (`useIsAdFree` / `resolvePremiumSettings`). Insert a
 * synthetic active entitlement before the map is assembled.
 */
private fun patchAdFreeEntitlementMapper() {
    val mapper = mutableClassDefBy(
        "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    )
    val mapMethod = mapper.methods.single { method ->
        method.name == "map" &&
            method.parameterTypes.map { it.toString() } ==
            listOf("Lcom/revenuecat/purchases/EntitlementInfos;")
    }
    val instructions = mapMethod.implementation!!.instructions
    val activeIndex = instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "active"
    }
    check(activeIndex >= 0) { "Could not find the active entitlements map in EntitlementInfosMapperKt.map" }
    // Insert after the branch-target `const-string v1, "active"` so both the
    // empty and non-empty loop-exit paths run it. Keep v1 ("active") and
    // v3 (the active map) intact; v2/v4/v5 are scratch here.
    mapMethod.addInstructions(
        activeIndex + 1,
        """
            new-instance v4, Ljava/util/LinkedHashMap;
            invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V
            const-string v5, "identifier"
            const-string v2, "ad-free"
            invoke-interface {v4, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v5, "isActive"
            const/4 v2, 0x1
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            invoke-interface {v4, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v5, "expirationDateMillis"
            const/4 v2, 0x0
            invoke-interface {v4, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v5, "ad-free"
            invoke-interface {v3, v5, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        """.trimIndent(),
    )
}
