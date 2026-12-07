package app.geotrivia.patches.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * RevenueCat's React Native bridge maps CustomerInfo.entitlements to a plain
 * Map before it crosses into JavaScript. The app reads
 * customerInfo.entitlements.active["Geotrivia Pro"] in its subscription store.
 */
object EntitlementInfosMapperFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;"),
    filters = listOf(string("active")),
)
