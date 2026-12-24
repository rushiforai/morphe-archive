package arpit.morphe.patches.hybridcalisthenics.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.hybridcalisthenics.shared.Constants.COMPATIBILITY_HYBRIDCALISTHENICS
import arpit.morphe.util.addInstructionsAtLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** Entitlement id the app's JavaScript checks in `entitlements.active`. */
private const val ENTITLEMENT_ID = "Premium"

/** Synthetic entitlement map injector added to the converter class. */
private const val INJECT_HELPER = "morpheInjectPremium"

/** Epoch millis for 2024-01-01T00:00:00.000Z, the synthetic purchase date. */
private const val PURCHASE_MILLIS = 1704067200000L

/** Epoch millis for 2100-01-01T00:00:00.000Z, the non-expiring sentinel. */
private const val EXPIRATION_MILLIS = 4102444800000L

/** ISO-8601 form of [PURCHASE_MILLIS], matching `iq6.b(Date)`'s output format. */
private const val PURCHASE_DATE = "2024-01-01T00:00:00.000Z"

/** ISO-8601 form of [EXPIRATION_MILLIS], matching `iq6.b(Date)`'s output format. */
private const val EXPIRATION_DATE = "2100-01-01T00:00:00.000Z"

/** Synchronous synthetic product id (the real Play SKU is not present in the APK). */
private const val PRODUCT_IDENTIFIER = "Premium"

/** Formats a `Long` as a smali `const-wide` literal, e.g. `0x18CC251F400L`. */
private fun longLiteral(value: Long): String = "0x${value.toString(16).uppercase()}L"

/**
 * Builds `private static synthetic morpheInjectPremium(Map) : void` on the obfuscated
 * CustomerInfo converter class.
 *
 * Mirrors the exact key order, names and value types of `hb6.S(Lp84;)Ljava/util/Map;`
 * (`smali/classes2/hb6.smali:3263-3872`), the method `ll5.t0` calls for every
 * entitlement entry:
 *
 * | key | value |
 * |---|---|
 * | `identifier` | `Premium` |
 * | `isActive` | `TRUE` |
 * | `willRenew` | `TRUE` |
 * | `periodType` | `NORMAL` (`nw9` enum name) |
 * | `latestPurchaseDateMillis` | [PURCHASE_MILLIS] |
 * | `latestPurchaseDate` | [PURCHASE_DATE] |
 * | `originalPurchaseDateMillis` | [PURCHASE_MILLIS] |
 * | `originalPurchaseDate` | [PURCHASE_DATE] |
 * | `expirationDateMillis` | [EXPIRATION_MILLIS] |
 * | `expirationDate` | [EXPIRATION_DATE] |
 * | `store` | `PLAY_STORE` (`a6d` enum name) |
 * | `productIdentifier` | `Premium` |
 * | `productPlanIdentifier` | null |
 * | `isSandbox` | `FALSE` |
 * | `unsubscribeDetectedAt` / `...Millis` | null |
 * | `billingIssueDetectedAt` / `...Millis` | null |
 * | `ownershipType` | `PURCHASED` |
 * | `verification` | `VERIFIED` (`Live` enum name) |
 *
 * The helper then puts the entry under [ENTITLEMENT_ID] into the passed `active`
 * `LinkedHashMap` (`ll5.t0` constructs it as `new-instance v12, Ljava/util/LinkedHashMap;`
 * and fills it with `Map.put`), which is a mutable local map.
 *
 * Registers (`.registers 6`, one parameter in `p0`/`v5`):
 * - `v0` = synthetic entitlement map
 * - `v1` = current key or final entitlement id
 * - `v2`/`v3` = current value, and the register pair for the `const-wide` literals
 * - `v4` = unused
 */
private fun buildInjectPremiumHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            INJECT_HELPER,
            listOf(ImmutableMethodParameter("Ljava/util/Map;", null, "activeEntitlements")),
            "V",
            AccessFlags.PRIVATE.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(6),
        )
    )

    method.addInstructions(
        0,
        """
        new-instance v0, Ljava/util/LinkedHashMap;
        invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

        const-string v1, "identifier"
        const-string v2, "$ENTITLEMENT_ID"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "isActive"
        sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "willRenew"
        sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "periodType"
        const-string v2, "NORMAL"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "latestPurchaseDateMillis"
        const-wide v2, ${longLiteral(PURCHASE_MILLIS)}
        invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "latestPurchaseDate"
        const-string v2, "$PURCHASE_DATE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "originalPurchaseDateMillis"
        const-wide v2, ${longLiteral(PURCHASE_MILLIS)}
        invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "originalPurchaseDate"
        const-string v2, "$PURCHASE_DATE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "expirationDateMillis"
        const-wide v2, ${longLiteral(EXPIRATION_MILLIS)}
        invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "expirationDate"
        const-string v2, "$EXPIRATION_DATE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "store"
        const-string v2, "PLAY_STORE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "productIdentifier"
        const-string v2, "$PRODUCT_IDENTIFIER"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "productPlanIdentifier"
        const/4 v2, 0x0
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "isSandbox"
        sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "unsubscribeDetectedAt"
        const/4 v2, 0x0
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "unsubscribeDetectedAtMillis"
        const/4 v2, 0x0
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "billingIssueDetectedAt"
        const/4 v2, 0x0
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "billingIssueDetectedAtMillis"
        const/4 v2, 0x0
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "ownershipType"
        const-string v2, "PURCHASED"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "verification"
        const-string v2, "VERIFIED"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "$ENTITLEMENT_ID"
        invoke-interface {p0, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        return-void
        """.trimIndent(),
    )

    return method
}

/**
 * Shows an active `Premium` entitlement in the RevenueCat `CustomerInfo` map handed to
 * JavaScript, so RevenueCat-driven UI (Subscription screen, upsell/sale eligibility)
 * agrees with the main `isPremium` unlock.
 *
 * Hybrid Calisthenics derives its main premium status from its own tRPC backend
 * (`api.user.getUser.isPremium`), which [unlockPremiumPatch] forces to true in the
 * Hermes bundle. RevenueCat's native `CustomerInfo` is only used for sale/upsell
 * eligibility and the Subscription screen, which read `entitlements.active.Premium`.
 * The native bridge (`RNPurchasesModule` -> `ll5.u0` -> `ll5.t0`) converts `CustomerInfo`
 * to the JS map on-device; `ll5.t0` builds the `active` `LinkedHashMap` in `v12` and
 * then wraps it as `Pair("active", v12)` at `:cond_a5`. This patch injects the
 * synthetic map right at that labelled instruction.
 *
 * Structural verification (no hardcoded offsets, no obfuscated names in the
 * fingerprint):
 * - The converter fingerprint pins the exact RevenueCat schema strings in order.
 * - The second filter match (`"active"`) must be a `const-string` followed immediately
 *   by `invoke-static Kotlin/TuplesKt.to(Object, Object)Kotlin/Pair`, preceded by the
 *   loop-ending `goto` whose prior instruction is `Map.put` on the loop's active map.
 * - The map register passed to `TuplesKt.to` must come from the nearest preceding
 *   `new-instance <reg>, Ljava/util/LinkedHashMap;` followed by its
 *   `invoke-direct <reg>, LinkedHashMap.<init>`.
 * - The inserted helper call uses `addInstructionsAtLabel` so the `if-eqz ... :cond_a5`
 *   loop exit reaches the injection too.
 *
 * Limits: this patch does not touch the app's server-owned `isPremium` state or the
 * real RevenueCat backend. Play Billing/RevenueCat purchase flows are unchanged, and
 * the native paywall/Customer Center (which read the real `CustomerInfo` object) are not
 * affected.
 */
@Suppress("unused")
val unlockRevenueCatPremiumPatch = bytecodePatch(
    name = "Show Premium in RevenueCat",
    description = "Injects an active `Premium` entitlement into the RevenueCat " +
        "`CustomerInfo` map handed to JavaScript, so the Subscription screen and " +
        "sale/upsell checks match the main Premium unlock. Server-side account state " +
        "and the real RevenueCat backend are untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HYBRIDCALISTHENICS)

    execute {
        val converterClass = CustomerInfoToJsMapFingerprint.classDef
        val converter = CustomerInfoToJsMapFingerprint.method
        val instructions = converter.instructions

        // Filter matches: 0 = "all", 1 = "active", 2 = "verification", ...
        val matches = CustomerInfoToJsMapFingerprint.instructionMatches
        if (matches.size != 6) {
            throw PatchException(
                "CustomerInfo converter fingerprint returned ${matches.size} filter matches; " +
                    "expected 6 (version-pinned 3.49.0 patch)."
            )
        }
        val activeIndex = matches[1].index
        if (activeIndex < 2 || activeIndex + 1 >= instructions.size) {
            throw PatchException(
                "CustomerInfo converter 'active' string is at unexpected instruction index " +
                    "$activeIndex (version-pinned 3.49.0 patch)."
            )
        }

        val activeInstruction = instructions[activeIndex]
        val activeString = (activeInstruction as? ReferenceInstruction)
            ?.reference
            .let { it as? StringReference }
            ?.string
        if (activeInstruction.opcode != Opcode.CONST_STRING || activeString != "active") {
            throw PatchException(
                "Expected const-string \"active\" at instruction $activeIndex in the " +
                    "CustomerInfo converter, found ${activeInstruction.opcode} " +
                    "(version-pinned 3.49.0 patch)."
            )
        }
        val keyRegister = (activeInstruction as OneRegisterInstruction).registerA

        // The active map is built in a loop terminated by `goto` immediately before the
        // labelled const-string; the instruction before that goto stores the last entry.
        val loopEnd = instructions[activeIndex - 1]
        if (loopEnd.opcode != Opcode.GOTO) {
            throw PatchException(
                "Expected the CustomerInfo converter's active-map loop to end with goto " +
                    "right before \"active\", found ${loopEnd.opcode} " +
                    "(version-pinned 3.49.0 patch)."
            )
        }
        val lastPut = instructions[activeIndex - 2]
        val lastPutRef = (lastPut as? ReferenceInstruction)?.reference as? MethodReference
        if (lastPut.opcode != Opcode.INVOKE_INTERFACE ||
            lastPutRef?.definingClass != "Ljava/util/Map;" ||
            lastPutRef.name != "put"
        ) {
            throw PatchException(
                "Expected Map.put before the active-map loop goto in the CustomerInfo " +
                    "converter, found ${lastPut.opcode} " +
                    "(version-pinned 3.49.0 patch)."
            )
        }

        val pairInvokeIndex = activeIndex + 1
        val pairInvoke = instructions[pairInvokeIndex]
        val pairRef = (pairInvoke as? ReferenceInstruction)?.reference as? MethodReference
        if (pairInvoke.opcode != Opcode.INVOKE_STATIC ||
            pairRef?.definingClass != "Lkotlin/TuplesKt;" ||
            pairRef.name != "to" ||
            pairRef.parameterTypes != listOf("Ljava/lang/Object;", "Ljava/lang/Object;") ||
            pairRef.returnType != "Lkotlin/Pair;"
        ) {
            throw PatchException(
                "Expected Kotlin/TuplesKt.to(Object, Object) right after \"active\" in the " +
                    "CustomerInfo converter, found ${pairInvoke.opcode} " +
                    "(version-pinned 3.49.0 patch)."
            )
        }
        val pairRegisters = pairInvoke as FiveRegisterInstruction
        if (pairRegisters.getRegisterCount() != 2 ||
            pairRegisters.getRegisterC() != keyRegister
        ) {
            throw PatchException(
                "The CustomerInfo converter's active-map tuple does not use the \"active\" " +
                    "key register and the active map register as its two arguments " +
                    "(version-pinned 3.49.0 patch)."
            )
        }
        val activeMapRegister = pairRegisters.getRegisterD()

        // Require the map argument to be the freshly constructed LinkedHashMap. The nearest
        // preceding new-instance writing this register is the active map (the "all" map
        // was constructed earlier in the same method).
        var mapNewInstanceIndex = -1
        for (index in activeIndex - 1 downTo 0) {
            val instruction = instructions[index]
            if (instruction.opcode == Opcode.NEW_INSTANCE &&
                (instruction as OneRegisterInstruction).registerA == activeMapRegister
            ) {
                mapNewInstanceIndex = index
                break
            }
        }
        if (mapNewInstanceIndex < 0) {
            throw PatchException(
                "Could not find the new-instance that creates the active map register " +
                    "v$activeMapRegister in the CustomerInfo converter " +
                    "(version-pinned 3.49.0 patch)."
            )
        }
        val newInstance = instructions[mapNewInstanceIndex]
        val newType = ((newInstance as ReferenceInstruction).reference as? TypeReference)?.type
        val constructorIndex = mapNewInstanceIndex + 1
        val constructor = instructions.getOrNull(constructorIndex)
        val constructorRef =
            (constructor as? ReferenceInstruction)?.reference as? MethodReference
        val constructorRegisters = constructor as? FiveRegisterInstruction
        if (newType != "Ljava/util/LinkedHashMap;" ||
            constructor?.opcode != Opcode.INVOKE_DIRECT ||
            constructorRef?.definingClass != "Ljava/util/LinkedHashMap;" ||
            constructorRef.name != "<init>" ||
            constructorRegisters == null ||
            constructorRegisters.getRegisterCount() < 1 ||
            constructorRegisters.getRegisterC() != activeMapRegister
        ) {
            throw PatchException(
                "The CustomerInfo converter's active map is not a freshly constructed " +
                    "LinkedHashMap (version-pinned 3.49.0 patch)."
            )
        }

        converterClass.methods.add(buildInjectPremiumHelper(converterClass.type))

        // :cond_a5 is attached to the const-string instruction (the loop's if-eqz targets
        // it), so the injection must replace the labelled location instead of being
        // inserted in front of it.
        converter.addInstructionsAtLabel(
            activeIndex,
            "invoke-static {v$activeMapRegister}, ${converterClass.type}->" +
                "$INJECT_HELPER(Ljava/util/Map;)V",
        )
    }
}
