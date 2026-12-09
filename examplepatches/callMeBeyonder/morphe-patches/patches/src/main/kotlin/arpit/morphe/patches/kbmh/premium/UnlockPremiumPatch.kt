package arpit.morphe.patches.kbmh.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.kbmh.shared.Constants.COMPATIBILITY_KBMH
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * Entitlement identifiers reported as active.
 *
 * KBMH+ is a Flutter app: the gate lives in the Dart AOT snapshot
 * (`lib/arm64-v8a/libapp.so`) and reads
 * `package:purchases_flutter/models/entitlement_infos_wrapper.dart`, so only the map handed
 * to Dart can be shaped from smali. The exact entitlement id configured in the app's
 * RevenueCat dashboard is not statically recoverable (the AOT snapshot stores `entitlementId`
 * and `has_active_entitlement` but not the identifier itself), so the plausible ids are
 * reported together. `"premium"` and `"pro"` are the only ones that also occur as literals in
 * `libapp.so`; the rest are included so an entitlement lookup by any of them matches.
 *
 * The Dart wrapper parses every entry of `entitlements.all` / `entitlements.active`, so extra
 * entries cannot break deserialisation — they only add active entries the app may render.
 */
private val ENTITLEMENT_IDS = listOf("premium", "pro", "plus", "vip", "full_access")

/**
 * Product identifiers appended to `activeSubscriptions`.
 *
 * The app's real Play SKUs are provisioned server-side and never appear in the APK or the
 * Dart snapshot, so they cannot be mirrored. These synthetic ids satisfy any
 * `activeSubscriptions.isNotEmpty()` check; a gate that looks up an exact Play SKU instead
 * cannot be covered from smali.
 */
private val SUBSCRIPTION_PRODUCT_IDS = listOf("kbmh_premium", "kbmh_pro")

/** Product id used for the synthetic entitlements' `productIdentifier` field. */
private const val PRODUCT_IDENTIFIER = "kbmh_premium"

/** Synthetic entitlement map builder injected into `vc.c`. */
private const val ENTITLEMENT_BUILDER = "morpheBuildEntitlement"

/** Entitlement-map injector injected into `vc.c`. */
private const val ENTITLEMENT_INJECTOR = "morpheInjectEntitlements"

/** `activeSubscriptions` injector injected into `vc.a`. */
private const val SUBSCRIPTION_INJECTOR = "morpheInjectActiveSubscriptions"

/** Epoch millis for 2024-01-01T00:00:00.000Z, the synthetic purchase date. */
private const val PURCHASE_MILLIS = 1704067200000L

/** Epoch millis for 2100-01-01T00:00:00.000Z, the non-expiring sentinel. */
private const val EXPIRATION_MILLIS = 4102444800000L

/** ISO-8601 form of [PURCHASE_MILLIS], matching `vc.f.e(Date)`'s output format. */
private const val PURCHASE_DATE = "2024-01-01T00:00:00.000Z"

/** ISO-8601 form of [EXPIRATION_MILLIS], matching `vc.f.e(Date)`'s output format. */
private const val EXPIRATION_DATE = "2100-01-01T00:00:00.000Z"

/** Formats a `Long` as a smali `const-wide` literal, e.g. `0x18CC251F400L`. */
private fun longLiteral(value: Long): String = "0x${value.toString(16).uppercase()}L"

/**
 * Builds `private static synthetic morpheBuildEntitlement(String) : Map` on the obfuscated
 * `EntitlementInfos` converter class.
 *
 * Mirrors the field list, order and value types of `vc.b.a(EntitlementInfo)` exactly
 * (`smali/classes5/vc.1/b.smali:7`), so the synthetic entry is indistinguishable from a real
 * one except for its values:
 *
 * | key | value |
 * |---|---|
 * | `identifier` | the entitlement id |
 * | `isActive` | `TRUE` |
 * | `willRenew` | `TRUE` |
 * | `periodType` | `NORMAL` |
 * | `latestPurchaseDateMillis` | [PURCHASE_MILLIS] |
 * | `latestPurchaseDate` | `2024-01-01T00:00:00.000Z` |
 * | `originalPurchaseDateMillis` | [PURCHASE_MILLIS] |
 * | `originalPurchaseDate` | `2024-01-01T00:00:00.000Z` |
 * | `expirationDateMillis` | [EXPIRATION_MILLIS] |
 * | `expirationDate` | `2100-01-01T00:00:00.000Z` |
 * | `store` | `PLAY_STORE` |
 * | `productIdentifier` | `kbmh_premium` |
 * | `productPlanIdentifier` | null |
 * | `isSandbox` | `FALSE` |
 * | `unsubscribeDetectedAt` / `...Millis` | null |
 * | `billingIssueDetectedAt` / `...Millis` | null |
 * | `ownershipType` | `PURCHASED` |
 * | `verification` | `NOT_REQUESTED` |
 *
 * The enum names are the real `LGb/G;` (`NORMAL`), `LGb/s0;` (`PLAY_STORE`), `LGb/C;`
 * (`PURCHASED`) and `LGb/x0;` (`NOT_REQUESTED`) members; the `verification` value matches the
 * default top-level `entitlements.verification` so a consistency check cannot reject the
 * synthetic entry.
 *
 * Registers (`.registers 6`, one parameter in `p0`/`v5`):
 * - `v0` = entitlement map
 * - `v1` = current key
 * - `v2` = current value
 * - `v3`/`v4` = `const-wide` pair for the millis values
 */
private fun buildEntitlementHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            ENTITLEMENT_BUILDER,
            listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "identifier")),
            "Ljava/util/Map;",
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
        invoke-interface {v0, v1, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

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
        const-wide v3, ${longLiteral(PURCHASE_MILLIS)}
        invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "latestPurchaseDate"
        const-string v2, "$PURCHASE_DATE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "originalPurchaseDateMillis"
        const-wide v3, ${longLiteral(PURCHASE_MILLIS)}
        invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "originalPurchaseDate"
        const-string v2, "$PURCHASE_DATE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "expirationDateMillis"
        const-wide v3, ${longLiteral(EXPIRATION_MILLIS)}
        invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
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
        const-string v2, "NOT_REQUESTED"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        return-object v0
        """.trimIndent(),
    )

    return method
}

/**
 * One entitlement id's insertion block: build the entry, then add it to `active` and `all`.
 *
 * `v2` holds the synthetic map and `v3` the `instance-of` result / key scratch. The
 * `instance-of` guards make a payload shape change skip the injection instead of crashing
 * `getCustomerInfo`.
 */
private fun injectEntitlementBlock(classType: String, id: String, index: Int): String = """
    const-string v2, "$id"
    invoke-static {v2}, $classType->$ENTITLEMENT_BUILDER(Ljava/lang/String;)Ljava/util/Map;
    move-result-object v2

    instance-of v3, v1, Ljava/util/Map;
    if-eqz v3, :morphe_no_active_$index
    check-cast v1, Ljava/util/Map;
    const-string v3, "$id"
    invoke-interface {v1, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :morphe_no_active_$index
    instance-of v3, v0, Ljava/util/Map;
    if-eqz v3, :morphe_no_all_$index
    check-cast v0, Ljava/util/Map;
    const-string v3, "$id"
    invoke-interface {v0, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :morphe_no_all_$index
""".trimIndent()

/**
 * Builds `private static synthetic morpheInjectEntitlements(Map) : void` on the obfuscated
 * `EntitlementInfos` converter class.
 *
 * It reads the real `all` and `active` maps out of the converted payload, adds one entry per
 * id from [ENTITLEMENT_IDS] and leaves everything else intact — including the real
 * per-entitlement values and the top-level `verification` string. Both maps are
 * `java.util.LinkedHashMap` instances created by the converter itself, so a late `put` is
 * safe.
 *
 * Registers (`.registers 5`, one parameter in `p0`/`v4`):
 * - `v0` = `all` map
 * - `v1` = `active` map
 * - `v2` = synthetic entitlement map
 * - `v3` = `instance-of` result / key scratch
 */
private fun buildEntitlementInjector(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            ENTITLEMENT_INJECTOR,
            listOf(ImmutableMethodParameter("Ljava/util/Map;", null, "entitlementInfos")),
            "V",
            AccessFlags.PRIVATE.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(5),
        )
    )

    val body = buildList {
        add(
            """
            const-string v0, "all"
            invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0

            const-string v1, "active"
            invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1
            """.trimIndent(),
        )
        ENTITLEMENT_IDS.forEachIndexed { index, id ->
            add(injectEntitlementBlock(classType, id, index))
        }
        add("return-void")
    }.joinToString("\n")

    method.addInstructions(0, body)

    return method
}

/**
 * Builds `private static synthetic morpheInjectActiveSubscriptions(Map) : void` on the
 * obfuscated `CustomerInfo` converter class.
 *
 * `CustomerInfo.activeSubscriptions` is serialised as a **`java.util.List`** produced by
 * `Lrf/E;->W0(Iterable)Ljava/util/List;` (`kotlin.collections.toList`), which returns an
 * immutable empty or singleton list for zero/one elements. The real value must therefore
 * never be mutated: a new `ArrayList` is built, the real entries are copied in when the value
 * is a `Collection`, and the synthetic product ids are appended.
 *
 * Registers (`.registers 4`, one parameter in `p0`/`v3`):
 * - `v0` = existing value / key
 * - `v1` = new `ArrayList`
 * - `v2` = `instance-of` result / `move-result` scratch
 */
private fun buildSubscriptionInjector(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            SUBSCRIPTION_INJECTOR,
            listOf(ImmutableMethodParameter("Ljava/util/Map;", null, "customerInfo")),
            "V",
            AccessFlags.PRIVATE.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        )
    )

    val body = buildList {
        add("new-instance v1, Ljava/util/ArrayList;")
        add("invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V")
        add("")
        add("const-string v0, \"activeSubscriptions\"")
        add("invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;")
        add("move-result-object v0")
        add("")
        add("instance-of v2, v0, Ljava/util/Collection;")
        add("if-eqz v2, :morphe_no_existing_subscriptions")
        add("check-cast v0, Ljava/util/Collection;")
        add("invoke-interface {v1, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z")
        add("move-result v2")
        add("")
        add(":morphe_no_existing_subscriptions")
        SUBSCRIPTION_PRODUCT_IDS.forEach { id ->
            add("const-string v0, \"$id\"")
            add("invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z")
            add("move-result v2")
            add("")
        }
        add("const-string v0, \"activeSubscriptions\"")
        add("invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
        add("")
        add("return-void")
    }.joinToString("\n")

    method.addInstructions(0, body)

    return method
}

/**
 * Prepends an `invoke-static {mapRegister}, calleeType->callee(Map)V` before a converter's
 * single `return-object`.
 *
 * The structure is verified, not assumed: the method must contain exactly one `return-object`,
 * it must be the last instruction, and the returned register must be produced by the
 * immediately preceding `move-result-object`. A different layout fails the build instead of
 * shipping a half-patched app.
 */
private fun insertInjectorCall(
    method: MutableMethod,
    label: String,
    calleeType: String,
    callee: String,
) {
    val instructionList = method.instructions
    val returnIndices = instructionList
        .withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }

    check(returnIndices.size == 1) {
        "$label has ${returnIndices.size} return-object instructions; expected exactly one " +
            "(version-pinned 5.2.1 patch)."
    }

    val returnIndex = returnIndices.single().index
    check(returnIndex == instructionList.lastIndex) {
        "$label's return-object is at instruction $returnIndex, not at the end of the " +
            "method (version-pinned 5.2.1 patch)."
    }
    check(method.getInstruction(returnIndex - 1).opcode == Opcode.MOVE_RESULT_OBJECT) {
        "$label's returned register is not produced by a move-result-object right before " +
            "the return (version-pinned 5.2.1 patch)."
    }

    val mapRegister = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
    method.addInstructions(
        returnIndex,
        "invoke-static {v$mapRegister}, $calleeType->$callee(Ljava/util/Map;)V",
    )
}

/**
 * Unlocks KBMH+ premium.
 *
 * KBMH+ is a Flutter app: all UI and gating logic is Dart AOT inside
 * `lib/arm64-v8a/libapp.so`, and the only app-owned Java class is the `FlutterActivity`
 * wrapper (one `"kbmh_app/platform"` channel for `androidSdkInt`). The DEX boundary that
 * exists is RevenueCat's `purchases_flutter` hybrid-common bridge, whose two converters feed
 * every Dart-side customer-info result:
 *
 * 1. `vc.c.a(EntitlementInfos)` builds `entitlements.all` / `entitlements.active` /
 *    `entitlements.verification`. The patch injects one synthetic entry per id from
 *    [ENTITLEMENT_IDS] into both maps; the real maps, the real entries and the top-level
 *    verification are preserved.
 * 2. `vc.a.a(CustomerInfo)` builds the full customer-info map, including
 *    `activeSubscriptions` (`List<String>`). The patch rebuilds that list with the real
 *    entries plus the ids from [SUBSCRIPTION_PRODUCT_IDS].
 *
 * The two helper methods are added as `private static synthetic` members of the obfuscated
 * classes themselves, and the calls are inserted immediately before each converter's single
 * `return-object`, where the finished map sits in the returned register.
 *
 * Requires the `Disable PairIP license check` patch (enabled by default): a re-signed build
 * does not launch without it. The premium patch itself is independent of it, so it can be
 * tested separately.
 *
 * Limitations, by construction:
 * - the app's real RevenueCat account and the server-side entitlement are untouched; only
 *   what Dart reads is changed;
 * - the native paywall/customer-center UI (`purchases_ui_flutter`) reads the real
 *   `CustomerInfo` object, so it may still show a paywall;
 * - features authorised by the app's own backend, Firebase Remote Config or Firestore, and
 *   the Dart-side `_ProgramWorkoutEntitlementGate` when it looks up a Play SKU or an
 *   entitlement id outside [ENTITLEMENT_IDS], cannot be opened from smali;
 * - Play Billing, offerings, purchase and restore flows are untouched, so buying under a
 *   re-signed key still cannot complete.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks KBMH+ premium features that are gated on RevenueCat " +
        "entitlements by injecting active entitlement entries into the `EntitlementInfos` " +
        "and `CustomerInfo` maps the `purchases_flutter` bridge serialises for Dart, and by " +
        "appending synthetic product ids to `activeSubscriptions`. The account's real " +
        "server-side entitlement is left untouched. Requires the PairIP patch to launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KBMH)

    execute {
        val entitlementClass = EntitlementInfosToMapFingerprint.classDef
        val entitlementMapper = EntitlementInfosToMapFingerprint.method
        val customerInfoClass = CustomerInfoToMapFingerprint.classDef
        val customerInfoMapper = CustomerInfoToMapFingerprint.method

        // `vc.c` builds both maps as `new-instance Ljava/util/LinkedHashMap;`, so the
        // injector's `Map.put` is safe. `p0` at the return point holds the finished map.
        entitlementClass.methods.add(buildEntitlementHelper(entitlementClass.type))
        entitlementClass.methods.add(buildEntitlementInjector(entitlementClass.type))
        insertInjectorCall(
            method = entitlementMapper,
            label = "EntitlementInfos -> Map converter (vc.c.a)",
            calleeType = entitlementClass.type,
            callee = ENTITLEMENT_INJECTOR,
        )

        // `activeSubscriptions` is a Kotlin `toList()` result (immutable empty/singleton for
        // zero/one entries), so the injector rebuilds the list instead of mutating it.
        customerInfoClass.methods.add(buildSubscriptionInjector(customerInfoClass.type))
        insertInjectorCall(
            method = customerInfoMapper,
            label = "CustomerInfo -> Map converter (vc.a.a)",
            calleeType = customerInfoClass.type,
            callee = SUBSCRIPTION_INJECTOR,
        )
    }
}
