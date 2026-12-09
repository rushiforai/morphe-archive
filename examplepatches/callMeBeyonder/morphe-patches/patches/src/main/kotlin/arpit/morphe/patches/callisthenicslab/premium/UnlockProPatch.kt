package arpit.morphe.patches.callisthenicslab.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.callisthenicslab.shared.Constants.COMPATIBILITY_CALISTHENICSLAB
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * Entitlement identifiers reported as active.
 *
 * Device-confirmed: RevenueCat's cached entitlement mapping in
 * `shared_prefs/com_revenuecat_purchases_preferences.xml` maps every product
 * (`com.musclemind.calisthenicslab.monthly` / `annual` / `annual2` / `pro2` /
 * `3months`, plus their `:calisthenics` variants) to the entitlement **`Pro`**,
 * capital P. The earlier guess of lowercase `pro` / `premium` (derived from the
 * standalone `pro` string and the `isPro` getters in `libapp.so`) never matched, so
 * the gate stayed closed even though the injected map parsed fine.
 *
 * Only `Pro` is injected. Reporting the lowercase ids as extras would add two more
 * entries to `entitlements.active` that the app would render as duplicate active
 * entitlements, and the dashboard has no entitlement with those names.
 */
private val ENTITLEMENT_IDS = listOf("Pro")

/** Synthetic entitlement map builder injected into the converter class. */
private const val BUILD_HELPER = "morpheBuildEntitlement"

/** Map injector called just before the converter returns. */
private const val INJECT_HELPER = "morpheInjectEntitlements"

/** Epoch millis for 2024-01-01T00:00:00.000Z, the synthetic purchase date. */
private const val PURCHASE_MILLIS = 1704067200000L

/** Epoch millis for 2100-01-01T00:00:00.000Z, the non-expiring sentinel. */
private const val EXPIRATION_MILLIS = 4102444800000L

/** ISO-8601 form of [PURCHASE_MILLIS], as emitted by `qc/d.N` via `Li9/f;->a`. */
private const val PURCHASE_DATE = "2024-01-01T00:00:00.000Z"

/** ISO-8601 form of [EXPIRATION_MILLIS], as emitted by `qc/d.N` via `Li9/f;->a`. */
private const val EXPIRATION_DATE = "2100-01-01T00:00:00.000Z"

/**
 * Product identifier used for the synthetic subscription.
 *
 * Taken from the device-side RevenueCat cache:
 * `com.musclemind.calisthenicslab.monthly` / `.annual` / `.annual2` / `.pro2` /
 * `.3months` (plus `:calisthenics` variants) all map to entitlement `Pro`.
 * `.pro2` is the one used here. `qc.d.N` stores `activeSubscriptions` and
 * `allPurchasedProductIdentifiers` as product identifiers, never entitlement ids,
 * so the id `Pro` must not be used for these maps.
 */
private const val SUBSCRIPTION_PRODUCT = "com.musclemind.calisthenicslab.pro2"

/** Logcat tag of the diagnostic probe. */
private const val LOG_TAG = "MorpheRC"

/** Message logged by the probe at the start of [INJECT_HELPER]. */
private const val INJECT_PROBE_MESSAGE = "qc.d.N injector ran; entitlements keys added"

/** Name of the top-level subscription-map helper injected into the converter. */
private const val SUBSCRIPTION_HELPER = "morpheInjectSubscriptionMaps"

/** Formats a `Long` as a smali `const-wide` literal, e.g. `0x18CC251F400L`. */
private fun longLiteral(value: Long): String = "0x${value.toString(16).uppercase()}L"

/**
 * Builds `private static synthetic morpheBuildEntitlement(String) : Map` on the
 * obfuscated converter class.
 *
 * Mirrors the field list, order and value types of
 * `qc.l.L(EntitlementInfo) : Map` (`smali/classes/qc/l.smali:532`) exactly, so the
 * synthetic entry is indistinguishable from a real one except for its values:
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
 * | `productIdentifier` | the entitlement id (the real SKU is not in the APK) |
 * | `productPlanIdentifier` | null |
 * | `isSandbox` | `FALSE` |
 * | `unsubscribeDetectedAt` / `...Millis` | null |
 * | `billingIssueDetectedAt` / `...Millis` | null |
 * | `ownershipType` | `PURCHASED` |
 * | `verification` | `VERIFIED` |
 *
 * The `*Millis` keys are not read by this build's Dart model (they do not occur in
 * `libapp.so`), but they are part of the native schema and cost nothing. The
 * insertion-ordered `LinkedHashMap` keeps the key order identical to the real
 * serializer.
 *
 * Registers (`.registers 6`, one parameter in `p0`/`v5`):
 * - `v0` = entitlement map
 * - `v1` = current key
 * - `v2`/`v3` = current value, and the register pair for the `const-wide` literals
 * - `v4` = unused
 */
private fun buildEntitlementHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            BUILD_HELPER,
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
        const-string v2, "2024-01-01T00:00:00.000Z"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "originalPurchaseDateMillis"
        const-wide v2, ${longLiteral(PURCHASE_MILLIS)}
        invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "originalPurchaseDate"
        const-string v2, "2024-01-01T00:00:00.000Z"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "expirationDateMillis"
        const-wide v2, ${longLiteral(EXPIRATION_MILLIS)}
        invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v2
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "expirationDate"
        const-string v2, "2100-01-01T00:00:00.000Z"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "store"
        const-string v2, "PLAY_STORE"
        invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v1, "productIdentifier"
        invoke-interface {v0, v1, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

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

        return-object v0
        """.trimIndent(),
    )

    return method
}

/**
 * One id's insertion block: build the entry, then add it to `active` and `all`.
 *
 * `v3` holds the synthetic map, `v4` is the `instance-of` result and key scratch,
 * `v1`/`v2` are the real `active`/`all` maps. The `instance-of` guards make a
 * payload shape change skip the injection instead of crashing `getCustomerInfo`.
 */
private fun injectBlock(classType: String, id: String, index: Int): String = """
    const-string v3, "$id"
    invoke-static {v3}, $classType->$BUILD_HELPER(Ljava/lang/String;)Ljava/util/Map;
    move-result-object v3

    instance-of v4, v1, Ljava/util/Map;
    if-eqz v4, :no_active_$index
    check-cast v1, Ljava/util/Map;
    const-string v4, "$id"
    invoke-interface {v1, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :no_active_$index
    instance-of v4, v2, Ljava/util/Map;
    if-eqz v4, :no_all_$index
    check-cast v2, Ljava/util/Map;
    const-string v4, "$id"
    invoke-interface {v2, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :no_all_$index
""".trimIndent()

/**
 * Builds `private static synthetic morpheInjectEntitlements(Map) : void` on the
 * obfuscated converter class.
 *
 * It reads `entitlements.active` / `entitlements.all` out of the real payload,
 * adds one entry per id from [ENTITLEMENT_IDS] and leaves everything else intact.
 * Both maps are `java.util.LinkedHashMap` instances built by the converter itself
 * (`new-instance Ljava/util/LinkedHashMap;` for both `all` and `active`), so a late
 * `put` is safe.
 *
 * Registers (`.registers 6`, one parameter in `p0`/`v5`):
 * - `v0` = `entitlements` object
 * - `v1` = `active` object
 * - `v2` = `all` object
 * - `v3` = synthetic entitlement map
 * - `v4` = `instance-of` result / key scratch
 *
 * The first instruction group is a diagnostic probe
 * (`Log.d("MorpheRC", "qc.d.N injector ran; …")`) used to prove whether `qc.d.N`
 * runs in the flows under test. It only writes `v0`/`v1`/`v2`, all of which the
 * real body overwrites before reading, so it cannot disturb the injection.
 */
private fun buildInjectHelper(classType: String): MutableMethod {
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
            MutableMethodImplementation(6),
        )
    )

    val probe = """
        const-string v0, "$LOG_TAG"
        const-string v1, "$INJECT_PROBE_MESSAGE"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        move-result v2
    """.trimIndent()

    val header = """
        const-string v0, "entitlements"
        invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v0

        instance-of v1, v0, Ljava/util/Map;
        if-eqz v1, :done

        check-cast v0, Ljava/util/Map;

        const-string v1, "active"
        invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v1

        const-string v2, "all"
        invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v2
    """.trimIndent()

    val body = buildList {
        add(probe)
        add(header)
        ENTITLEMENT_IDS.forEachIndexed { index, id -> add(injectBlock(classType, id, index)) }
        add(":done\nreturn-void")
    }.joinToString("\n")

    method.addInstructions(0, body)

    return method
}

/**
 * Builds the `activeSubscriptions` replacement.
 *
 * The converter serialises `CustomerInfo.activeSubscriptions` as a **`java.util.List`**
 * (`qc/d.N` line 585-597: `v8/u;->n` set -> `Lqb/m;->F0(Iterable)Ljava/util/List;`),
 * not a `Set`. `qb/m.F0` returns an immutable singleton for zero or one element, so
 * the real list must never be mutated: a new `ArrayList` is built, the real entries
 * are copied in when the value is a `Collection`, and the product id is appended.
 */
private fun activeSubscriptionsBlock(): String = buildList {
    add("const-string v1, \"activeSubscriptions\"")
    add("invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;")
    add("move-result-object v1")
    add("")
    add("new-instance v0, Ljava/util/ArrayList;")
    add("invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V")
    add("")
    add("instance-of v2, v1, Ljava/util/Collection;")
    add("if-eqz v2, :subs_no_existing")
    add("check-cast v1, Ljava/util/Collection;")
    add("invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z")
    add("move-result v2")
    add("")
    add(":subs_no_existing")
    add("const-string v1, \"$SUBSCRIPTION_PRODUCT\"")
    add("invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z")
    add("move-result v2")
    add("")
    add("const-string v1, \"activeSubscriptions\"")
    add("invoke-interface {p0, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
}.joinToString("\n")

/**
 * Builds one top-level date map (`allExpirationDates` / `allPurchaseDates` and
 * their `*Millis` twins), preserving any real entries.
 *
 * The converter emits these as `java.util.LinkedHashMap` (see `qc/d.N` lines
 * 731-815 and 889-961): the plain key holds ISO-8601 `String` values produced by
 * `Li9/f;->a(Date)`, the `*Millis` key holds `Long` values from `Date.getTime()`.
 * Both can legitimately contain `null` values for entries without a date, so only
 * the synthetic product's own entry is added. A fresh map is built and `putAll`ed
 * so the real SDK-built map is never mutated.
 *
 * @param key top-level map key.
 * @param label unique jump label for the "existing value is not a Map" branch.
 * @param isoValue ISO-8601 value to store, for the non-`Millis` maps.
 * @param longValue epoch-millis value to store, for the `Millis` maps.
 */
private fun subscriptionDateMapBlock(
    key: String,
    label: String,
    isoValue: String? = null,
    longValue: Long? = null,
): String = buildList {
    require((isoValue == null) != (longValue == null)) {
        "Exactly one of isoValue / longValue must be set for $key."
    }

    add("new-instance v0, Ljava/util/LinkedHashMap;")
    add("invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V")
    add("")
    add("const-string v1, \"$key\"")
    add("invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;")
    add("move-result-object v1")
    add("")
    add("instance-of v2, v1, Ljava/util/Map;")
    add("if-eqz v2, :$label")
    add("check-cast v1, Ljava/util/Map;")
    add("invoke-interface {v0, v1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V")
    add("")
    add(":$label")
    add("const-string v1, \"$SUBSCRIPTION_PRODUCT\"")
    if (longValue != null) {
        add("const-wide v3, ${longLiteral(longValue)}")
        add("invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;")
        add("move-result-object v2")
    } else {
        add("const-string v2, \"$isoValue\"")
    }
    add("invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    add("")
    add("const-string v1, \"$key\"")
    add("invoke-interface {p0, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
}.joinToString("\n")

/**
 * Builds the `latestExpirationDate` / `latestExpirationDateMillis` fixes.
 *
 * `qc/d.N` serialises them as `String?` (ISO-8601) and `Long?` (lines 619-671).
 * They are set unconditionally: they are derived from the longest expiration the
 * SDK knows about, and the injected `Pro` entitlement expires in 2100, so a real
 * older value would contradict the fabricated state. Both stay type-exact.
 */
private fun latestExpirationBlock(): String = """
    const-string v0, "latestExpirationDate"
    const-string v1, "$EXPIRATION_DATE"
    invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "latestExpirationDateMillis"
    const-wide v1, ${longLiteral(EXPIRATION_MILLIS)}
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
    move-result-object v1
    invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
""".trimIndent()

/**
 * Builds `private static synthetic morpheInjectSubscriptionMaps(Map) : void` on the
 * obfuscated converter class.
 *
 * Adds the top-level `CustomerInfo` fields a real active subscription would carry,
 * using the exact types `qc/d.N` itself serialises (verified in the smali, not
 * assumed):
 *
 * | key | type | source in `qc/d.N` |
 * |---|---|---|
 * | `activeSubscriptions` | `java.util.List` | `qb/m;->F0(Iterable)Ljava/util/List;` (585-597) |
 * | `allExpirationDates` | `Map<String, String?>` (ISO) | 731-815 |
 * | `allExpirationDatesMillis` | `Map<String, Long?>` | 817-887 |
 * | `allPurchaseDates` | `Map<String, String?>` (ISO) | 889-961 |
 * | `allPurchaseDatesMillis` | `Map<String, Long?>` | 963-… |
 * | `latestExpirationDate` | `String?` (ISO) | 619-641 |
 * | `latestExpirationDateMillis` | `Long?` | 643-671 |
 *
 * Every addition is defensive: collections and maps are rebuilt and the real
 * entries copied in, so the SDK-built objects are never mutated and `null` values
 * survive. `allPurchasedProductIdentifiers` is deliberately left alone.
 *
 * Registers (`.registers 6`, one parameter in `p0`/`v5`):
 * - `v0` = map/list being built
 * - `v1` = current key, or the existing value
 * - `v2` = value / `instance-of` / `move-result` scratch
 * - `v3`/`v4` = `const-wide` pair for the millis maps
 */
private fun buildSubscriptionMapsHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            SUBSCRIPTION_HELPER,
            listOf(ImmutableMethodParameter("Ljava/util/Map;", null, "customerInfo")),
            "V",
            AccessFlags.PRIVATE.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(6),
        )
    )

    val body = buildList {
        add(activeSubscriptionsBlock())
        add(subscriptionDateMapBlock("allExpirationDates", "exp_no_existing", isoValue = EXPIRATION_DATE))
        add(subscriptionDateMapBlock("allExpirationDatesMillis", "exp_ms_no_existing", longValue = EXPIRATION_MILLIS))
        add(subscriptionDateMapBlock("allPurchaseDates", "pur_no_existing", isoValue = PURCHASE_DATE))
        add(subscriptionDateMapBlock("allPurchaseDatesMillis", "pur_ms_no_existing", longValue = PURCHASE_MILLIS))
        add(latestExpirationBlock())
        add("return-void")
    }.joinToString("\n")

    method.addInstructions(0, body)

    return method
}

/**
 * Unlocks Calisthenics Lab Pro.
 *
 * Calisthenics Lab is a Flutter app: all UI and gating logic is Dart AOT inside
 * `lib/arm64-v8a/libapp.so`, and the DEX has no app-owned entitlement code. The
 * DEX boundary that does exist is RevenueCat's `purchases_flutter` bridge, whose
 * only `CustomerInfo -> Map` converter (`qc.d.N`) feeds every Dart-side result:
 * `getCustomerInfo`, `purchasePackage`, `restorePurchases`, `logIn`, the
 * cached-or-fetched fetch path and the `Purchases-CustomerInfoUpdated` event.
 *
 * The patch adds three synthetic helper methods to that converter's class and calls
 * two injectors immediately before its single `return-object`:
 *
 * 1. `morpheBuildEntitlement` builds one entitlement entry using the exact schema
 *    of `qc.l.L(EntitlementInfo)` (all twenty keys, same order, same types).
 * 2. `morpheInjectEntitlements` adds those entries to the real
 *    `entitlements.active` and `entitlements.all` maps. The real map, its other
 *    keys and every other top-level `CustomerInfo` field (including the real
 *    `activeSubscriptions`, `allPurchasedProductIdentifiers`,
 *    `nonSubscriptionTransactions` and `entitlements.verification`) are preserved.
 *    Its first instruction group is a `Log.d("MorpheRC", …)` probe that proves
 *    whether this serializer runs at all in the flow under test.
 * 3. `morpheInjectSubscriptionMaps` adds the top-level fields a real subscription
 *    carries (`activeSubscriptions`, `allExpirationDates`(+Millis),
 *    `allPurchaseDates`(+Millis), `latestExpirationDate`(+Millis)) with the exact
 *    types `qc/d.N` serialises, merging the real entries instead of replacing maps.
 *
 * The id reported is `Pro` — see [ENTITLEMENT_IDS] for the device evidence. The
 * per-entitlement `verification` is `VERIFIED` so a trusted-entitlements check on
 * the injected entry passes; the real top-level `entitlements.verification` is left
 * untouched, so an app that gates on that aggregate value instead is not covered.
 *
 * Requires the `Disable PairIP license check` patch (enabled by default): a
 * re-signed build does not launch without it.
 *
 * The structure is verified, not assumed: the converter must have exactly one
 * `return-object`, it must be the last instruction, it must return `v0`, and `v0`
 * must be the freshly built map produced by the immediately preceding
 * `move-result-object`. A different layout fails the build instead of shipping a
 * half-patched app.
 *
 * Deliberately left alone:
 * - RevenueCat still talks to its API with the real account and the real
 *   server-side entitlement; only what the app's Dart code trusts is changed.
 * - `purchases_ui_flutter`'s native paywall and customer center read the real
 *   `CustomerInfo` object, so `presentPaywallIfNeeded` may still show a paywall.
 *   The app's own Dart paywall path (`checkAccessAndShowPaywall`) is covered.
 * - Play Billing, offerings, purchase and restore flows are untouched, so buying
 *   under a re-signed key still cannot complete.
 * - The backend profile flags (`is_premium`, `is_vip`, `vipGrantedAt`), the
 *   `/subscription/sync` endpoint and the freemium limits are not touched. Any
 *   feature gated on those, or authorised server-side, stays closed.
 *
 * The documented `wa/c.g` fallback is not used: it has no stable strings, its
 * enclosing class and the `F1`/`r7`/`h9` types are all R8-renamed, and
 * short-circuiting `getCustomerInfo` would bypass the serializer that every other
 * plugin path uses.
 *
 * Open question: if the app reads the backend profile instead of `CustomerInfo`
 * (the cached user data has `isVip:false`, a server-side flag) or the feature is
 * authorised server-side, this patch cannot open the gate. Confirm with
 * `adb logcat -d | Select-String "\[RevenueCat\]|SubscriptionVM|isPro"` after the
 * first patched install (clear app data first so a cached `isPremium=false` is not
 * reused).
 */
@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Calisthenics Lab Pro",
    description = "Unlocks Calisthenics Lab Pro by injecting an active `Pro` " +
        "RevenueCat entitlement into the `CustomerInfo` map the `purchases_flutter` " +
        "bridge already serialises for every Dart-side call. The real customer info, " +
        "RevenueCat's native paywall UI and the account's server-side entitlement are " +
        "left untouched. Requires the PairIP patch to launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CALISTHENICSLAB)

    execute {
        val converterClass = CustomerInfoToMapFingerprint.classDef
        val mapBuilder = CustomerInfoToMapFingerprint.method
        val builderInstructions = mapBuilder.instructions

        // `N` must end with `return-object v0`, where `v0` is the finished
        // `java.util.Map` from `Lqb/y;->E([Lpb/k;)Ljava/util/Map;`. Require the exact
        // shape instead of trusting an index that shifts between builds.
        val returnIndices = builderInstructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        check(returnIndices.size == 1) {
            "CustomerInfo map converter has ${returnIndices.size} return-object " +
                "instructions; expected exactly one (version-pinned 2026.11.9 patch)."
        }
        val returnIndex = returnIndices.single().index
        check(returnIndex == builderInstructions.lastIndex) {
            "CustomerInfo map converter's return-object is at instruction $returnIndex, " +
                "not at the end of the method (version-pinned 2026.11.9 patch)."
        }
        val returnRegister =
            mapBuilder.getInstruction<OneRegisterInstruction>(returnIndex).registerA
        check(returnRegister == 0) {
            "CustomerInfo map converter returns v$returnRegister; expected v0 " +
                "(version-pinned 2026.11.9 patch)."
        }
        check(mapBuilder.getInstruction(returnIndex - 1).opcode == Opcode.MOVE_RESULT_OBJECT) {
            "CustomerInfo map converter's returned register is not produced by a " +
                "move-result-object right before the return " +
                "(version-pinned 2026.11.9 patch)."
        }

        converterClass.methods.add(buildEntitlementHelper(converterClass.type))
        converterClass.methods.add(buildInjectHelper(converterClass.type))
        converterClass.methods.add(buildSubscriptionMapsHelper(converterClass.type))

        mapBuilder.addInstructions(
            returnIndex,
            buildString {
                appendLine(
                    "invoke-static {v0}, ${converterClass.type}->" +
                        "$INJECT_HELPER(Ljava/util/Map;)V",
                )
                append(
                    "invoke-static {v0}, ${converterClass.type}->" +
                        "$SUBSCRIPTION_HELPER(Ljava/util/Map;)V",
                )
            },
        )
    }
}
