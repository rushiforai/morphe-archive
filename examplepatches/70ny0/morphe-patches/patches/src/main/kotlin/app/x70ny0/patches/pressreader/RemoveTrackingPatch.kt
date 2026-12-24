package app.x70ny0.patches.pressreader

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.method

// All tracker SDKs in one patch: AppsFlyer, comScore, the Facebook SDK's automatic events and
// advertiser ID, Marfeel Compass and Treasure Data. Each is either a manifest flag turned off or
// the single app method that initialises the SDK made a no-op.

// Facebook SDK app-event and advertiser-ID tracking. Both flags are set true in the manifest, so
// the SDK auto-logs app events and collects the advertiser ID at launch. They are removed and
// re-added as false, which stops that tracking without removing the SDK, so any Facebook login or
// share the app offers keeps working.
private val facebookTrackingOff = manifestPatch(
    remove = setOf(
        "com.facebook.sdk.AutoLogAppEventsEnabled",
        "com.facebook.sdk.AdvertiserIDCollectionEnabled",
    ),
    addMetaData = mapOf(
        "com.facebook.sdk.AutoLogAppEventsEnabled" to false,
        "com.facebook.sdk.AdvertiserIDCollectionEnabled" to false,
    ),
)

// Marfeel (Compass) audience analytics differs between the two app lines. TSF (7.4) uses the newer
// CompassTracking SDK and its init wrapper calls CompassTracking.initialize. JN and O Jogo (7.3)
// ship the older CompassTracker SDK, obfuscated to one class with four reporting methods (set
// user id, set user type, stop page view, start page view), each of which enqueues a ping. Those
// four methods are made no-ops, so Compass still initialises but never reports or pings.
private const val MARFEEL_LEGACY = "Lli/a;"

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Stops the AppsFlyer, comScore, Marfeel and Treasure Data SDKs and the " +
        "Facebook SDK's automatic event logging and advertiser ID collection.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_PRESSREADER)

    dependsOn(facebookTrackingOff)

    execute {
        // AppsFlyer attribution. Matched by the SDK calls rather than the obfuscated app class.
        Fingerprint(
            returnType = "V",
            filters = listOf(
                methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = "init"),
                methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = "start"),
            ),
        ).method.addInstructions(0, RETURN_VOID)

        // comScore audience measurement.
        Fingerprint(
            returnType = "V",
            filters = listOf(
                methodCall(definingClass = "Lcom/comscore/Analytics;", name = "start"),
            ),
        ).method.addInstructions(0, RETURN_VOID)

        // Marfeel: the 7.4 line first, the 7.3 line when that class is present instead.
        val legacyMarfeel = runCatching {
            listOf(
                method(MARFEEL_LEGACY, "c", "V", "Ljava/lang/String;"),
                method(MARFEEL_LEGACY, "d", "V", "Lfi/e;"),
                method(MARFEEL_LEGACY, "e", "V"),
                method(MARFEEL_LEGACY, "f", "V", "Ljava/lang/String;"),
            )
        }.getOrNull()
        if (legacyMarfeel != null) {
            legacyMarfeel.forEach { it.addInstructions(0, RETURN_VOID) }
        } else {
            val currentMarfeel = runCatching {
                Fingerprint(
                    returnType = "V",
                    filters = listOf(
                        methodCall(
                            definingClass = "Lcom/marfeel/compass/tracker/CompassTracking${'$'}Companion;",
                            name = "initialize",
                        ),
                    ),
                ).method
            }.getOrNull() ?: throw PatchException("No Marfeel SDK anchor found in this build")
            currentMarfeel.addInstructions(0, RETURN_VOID)
        }

        // Treasure Data event collection.
        Fingerprint(
            returnType = "V",
            filters = listOf(
                methodCall(
                    definingClass = "Lcom/treasuredata/android/TreasureData;",
                    name = "initializeSharedInstance",
                ),
            ),
        ).method.addInstructions(0, RETURN_VOID)
    }
}
