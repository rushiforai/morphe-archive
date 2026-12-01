package app.one4wall.patches.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches AccessState#toString(), which is stable across R8 obfuscation via its string literal.
 */
internal object AccessStateToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("AccessState(status="),
)

/**
 * Matches the primary AccessState constructor `(AccessStatus, String, Set, Long, Long)`
 * via its Kotlin null-check parameter names ("status", "unlocked").
 */
internal object AccessStateConstructorFingerprint : Fingerprint(
    classFingerprint = AccessStateToStringFingerprint,
    name = "<init>",
    returnType = "V",
    strings = listOf("status", "unlocked"),
)

/**
 * Matches the AccessStatus enum `<clinit>` containing the `ConfirmedPro` and `ConfirmedFree` entries.
 */
internal object AccessStatusClinitFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("ConfirmedPro", "ConfirmedFree"),
)

/**
 * com.revenuecat.purchases.EntitlementInfo#isActive(): boolean
 */
internal object EntitlementInfoIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * com.revenuecat.purchases.EntitlementInfos#getActive(): Map
 */
internal object EntitlementInfosGetActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
    name = "getActive",
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
)
