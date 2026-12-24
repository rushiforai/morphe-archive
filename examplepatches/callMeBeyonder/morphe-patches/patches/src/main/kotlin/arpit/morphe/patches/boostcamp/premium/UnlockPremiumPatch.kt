package arpit.morphe.patches.boostcamp.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.boostcamp.shared.Constants.COMPATIBILITY_BOOSTCAMP
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** Entitlement identifier configured in the app's RevenueCat dashboard. */
private const val PREMIUM_ENTITLEMENT = "premium_entitlement"

/** Product identifier of a real Pro purchase, used only as metadata for the JS SDK. */
private const val PREMIUM_PRODUCT = "boostcamp.pro.annual.dec.2023"

/** Name of the helper inserted into the obfuscated CustomerInfo converter (273+). */
private const val INJECT_HELPER = "morpheInjectEntitlements"

/**
 * Builds `private static synthetic morpheInjectEntitlements(Map) : void` on the
 * obfuscated `CustomerInfo -> Map` converter used by Boostcamp 273.
 *
 * The converter builds a `LinkedHashMap` (via Kotlin `mapOf`) with a top-level
 * `entitlements` entry, so replacing that entry with the synthetic map is enough for every
 * `customerInfo.entitlements.active[...]` check in the JavaScript bundle.
 *
 * Registers (`.registers 8`, one parameter in `p0`/`v7`):
 * - `v0` = entitlement info map
 * - `v1` = key scratch
 * - `v2` = value scratch
 * - `v3` = null scratch
 * - `v4` = entitlement-id map
 * - `v5` = entitlements map (active/all/verification)
 * - `v6` = second key scratch
 */
private fun buildInjectEntitlementsHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            INJECT_HELPER,
            listOf(ImmutableMethodParameter("Ljava/util/Map;", null, "customerInfo")),
            "V",
            AccessFlags.PRIVATE.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(8),
        )
    )

    method.addInstructions(
        0,
        """
            new-instance v0, Ljava/util/HashMap;
            invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

            const-string v1, "identifier"
            const-string v2, "$PREMIUM_ENTITLEMENT"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "isActive"
            sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "willRenew"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "periodType"
            const-string v2, "NORMAL"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "latestPurchaseDate"
            const-string v2, "2026-07-09T00:00:00.000Z"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "originalPurchaseDate"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "store"
            const-string v2, "PLAY_STORE"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "productIdentifier"
            const-string v2, "$PREMIUM_PRODUCT"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "ownershipType"
            const-string v2, "PURCHASED"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "verification"
            const-string v2, "VERIFIED"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "expirationDate"
            const-string v6, "productPlanIdentifier"
            const/4 v3, 0x0
            invoke-interface {v0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            invoke-interface {v0, v6, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "isSandbox"
            sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "unsubscribeDetectedAt"
            const-string v6, "billingIssueDetectedAt"
            invoke-interface {v0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            invoke-interface {v0, v6, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            new-instance v4, Ljava/util/HashMap;
            invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

            const-string v1, "$PREMIUM_ENTITLEMENT"
            invoke-interface {v4, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            new-instance v5, Ljava/util/HashMap;
            invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

            const-string v1, "active"
            invoke-interface {v5, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "all"
            invoke-interface {v5, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "verification"
            const-string v2, "VERIFIED"
            invoke-interface {v5, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "entitlements"
            invoke-interface {p0, v1, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            return-void
        """,
    )

    return method
}

/**
 * Unlocks Boostcamp Pro.
 *
 * Boostcamp is React Native and gates its paid surfaces on RevenueCat entitlements.
 * The bundle reads them from `customerInfo.entitlements`, which is produced by
 * RevenueCat's `hybridcommon` bridge — not by Boostcamp's own code. Replacing
 * `EntitlementInfosMapperKt.map()` with a synthetic result makes the JS layer see an
 * active `premium_entitlement`, so Strength Score, the per-muscle volume heatmap,
 * auto-progression and the analytics screens unlock.
 *
 * Everything happens on-device: RevenueCat caches entitlement data locally and the
 * bridge is fed from that cache, so no request to the RevenueCat API is involved.
 * Coach-authored programs that the backend only ships to paid accounts remain
 * server-gated — only the locally computed Pro surfaces are unlocked.
 *
 * Deliberately not patched: `CustomerInfo.getActiveSubscriptions()`. Boostcamp's
 * subscription *management* screen reads it; spoofing it would misreport the account
 * and can break the "restore purchases" flow without unlocking anything extra.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks the Pro surfaces that are computed on-device (Strength Score, " +
        "per-muscle volume heatmap, auto-progression and the analytics screens) by " +
        "reporting an active RevenueCat entitlement to the app's JavaScript layer. " +
        "Server-delivered coach programs still require a real subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BOOSTCAMP)

    execute {
        // 267: RevenueCat's mapper class is intact, so early-return the synthetic map
        // from `EntitlementInfosMapperKt.map`. 273+: R8 obfuscated and inlined that mapper,
        // so replace the `entitlements` entry of the CustomerInfo map the bridge builds.
        val mapper = EntitlementsMapperFingerprint.methodOrNull
        if (mapper == null) {
            val customerInfoMapper = CustomerInfoMapperFingerprint.method
            val converterClass = CustomerInfoMapperFingerprint.classDef
            val converterInstructions = customerInfoMapper.instructions
            val returnIndices = converterInstructions
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            check(returnIndices.size == 1) {
                "CustomerInfo converter has ${returnIndices.size} return-object instructions; " +
                    "expected exactly one (version-pinned 273 patch)."
            }
            val returnIndex = returnIndices.single().index
            check(returnIndex == converterInstructions.lastIndex) {
                "CustomerInfo converter's return-object is at instruction $returnIndex, " +
                    "not at the end of the method (version-pinned 273 patch)."
            }
            val returnRegister =
                customerInfoMapper.getInstruction<OneRegisterInstruction>(returnIndex).registerA

            converterClass.methods.add(buildInjectEntitlementsHelper(converterClass.type))
            customerInfoMapper.addInstructions(
                returnIndex,
                "invoke-static {v$returnRegister}, ${converterClass.type}->" +
                    "$INJECT_HELPER(Ljava/util/Map;)V",
            )
            return@execute
        }

        // The injected body reuses the parameter register (`p0`) as scratch space and
        // needs three locals (`v0`–`v2`), so four registers total. A one-parameter
        // mapper built by R8 always has at least that; fail loudly instead of emitting
        // invalid smali if a future build ever shrinks it.
        val registerCount = mapper.implementation?.registerCount ?: 0
        check(registerCount >= 4) {
            "EntitlementInfosMapperKt.map() has $registerCount registers; the patch " +
                "needs at least 4 to build the entitlement map."
        }

        mapper.addInstructions(
            0,
            """
                new-instance p0, Ljava/util/HashMap;
                invoke-direct {p0}, Ljava/util/HashMap;-><init>()V

                const-string v0, "identifier"
                const-string v1, "$PREMIUM_ENTITLEMENT"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "isActive"
                const/4 v1, 0x1
                invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v1
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "willRenew"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "periodType"
                const-string v1, "NORMAL"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "latestPurchaseDate"
                const-string v1, "2026-07-09T00:00:00.000Z"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "originalPurchaseDate"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "store"
                const-string v1, "PLAY_STORE"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "productIdentifier"
                const-string v1, "$PREMIUM_PRODUCT"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "ownershipType"
                const-string v1, "PURCHASED"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "verification"
                const-string v1, "VERIFIED"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "expirationDate"
                const-string v1, "productPlanIdentifier"
                const/4 v2, 0x0
                invoke-interface {p0, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "isSandbox"
                invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v1
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v0, "unsubscribeDetectedAt"
                const-string v1, "billingIssueDetectedAt"
                invoke-interface {p0, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v1, Ljava/util/HashMap;
                invoke-direct {v1}, Ljava/util/HashMap;-><init>()V
                const-string v0, "$PREMIUM_ENTITLEMENT"
                invoke-interface {v1, v0, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance p0, Ljava/util/HashMap;
                invoke-direct {p0}, Ljava/util/HashMap;-><init>()V
                const-string v0, "active"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v0, "all"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v0, "verification"
                const-string v1, "VERIFIED"
                invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                return-object p0
            """,
        )
    }
}
