package app.template.patches.wunderground.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WUNDERGROUND
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and tracking."
) {
    compatibleWith(COMPATIBILITY_WUNDERGROUND)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions, as the values the SDKs read from the
        // manifest. Messaging (weather alert push) is left alone; there is no Firebase Performance.
        forceFirebaseManifestSwitches(
            app = "Weather Underground",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. AppsFlyer is never initialised or started and gets no events. The conversion
        // listener the app registers just stays unused.
        listOf(wuAppsFlyerStartTracking, twcAppsFlyerStartTracking, wuAppsFlyerTrackEvent, twcAppsFlyerTrackEvent)
            .forEach { it.method.returnEarly() }

        // 3. mParticle never starts: the service's entry points return Unit at once. The service
        // is the only app code that reads MParticle.getInstance() and checks it for null every
        // time; the SDK's own components already handle the not-started state.
        mParticleServiceSuspendMethods.forEach {
            it.method.addInstructionsChecked(
                0,
                """
                    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                    return-object v0
                """,
            )
        }

        // 4. TWC beacons are not sent: sendBeacons returns the result it builds when an event
        // has no beacons (the event name with an empty result map). Its one caller ignores it.
        StandardBeaconServiceSendBeaconsFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-virtual {p1}, Lcom/weather/beaconkit/Event;->getEventName()Ljava/lang/String;
                move-result-object v0
                new-instance v1, Ljava/util/LinkedHashMap;
                invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V
                new-instance p1, Lcom/weather/beaconkit/BeaconResults;
                invoke-direct {p1, v0, v1}, Lcom/weather/beaconkit/BeaconResults;-><init>(Ljava/lang/String;Ljava/util/Map;)V
                return-object p1
            """,
        )
    }
}
