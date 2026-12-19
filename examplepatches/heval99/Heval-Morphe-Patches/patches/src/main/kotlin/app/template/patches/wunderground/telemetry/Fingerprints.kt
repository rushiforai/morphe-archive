package app.template.patches.wunderground.telemetry

import app.morphe.patcher.Fingerprint

// Weather Underground keeps the names of its analytics wrappers (wunderground.appsflyer,
// weather.util.analytics.appsflyer, wunderground.mparticle) and of the TWC BeaconKit library.

private const val WU_APPSFLYER = "Lcom/wunderground/android/weather/appsflyer/AppsFlyerWrapper;"
private const val TWC_APPSFLYER = "Lcom/weather/util/analytics/appsflyer/AppsFlyerWrapper;"
private const val MPARTICLE_SERVICE = "Lcom/wunderground/android/weather/mparticle/MainMParticleAnalyticsService;"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"

private fun wrapper(definingClass: String, name: String, parameters: List<String>) = Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = "V",
    parameters = parameters,
)

// AppsFlyer: each wrapper is the only caller of AppsFlyerLib.init/start (the TWC one is not
// reached in 6.20.1), and trackEvent is the wrappers' only AppsFlyerLib.logEvent call.
internal val wuAppsFlyerStartTracking = wrapper(WU_APPSFLYER, "startTracking", listOf("Landroid/app/Application;"))
internal val twcAppsFlyerStartTracking = wrapper(
    TWC_APPSFLYER,
    "startTracking",
    listOf("Landroid/app/Application;", "Lcom/appsflyer/AppsFlyerConversionListener;"),
)
private val TRACK_EVENT_PARAMETERS = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;")
internal val wuAppsFlyerTrackEvent = wrapper(WU_APPSFLYER, "trackEvent", TRACK_EVENT_PARAMETERS)
internal val twcAppsFlyerTrackEvent = wrapper(TWC_APPSFLYER, "trackEvent", TRACK_EVENT_PARAMETERS)

private fun mParticleService(name: String, vararg parameters: String) = Fingerprint(
    definingClass = MPARTICLE_SERVICE,
    name = name,
    returnType = "Ljava/lang/Object;",
    parameters = parameters.toList() + CONTINUATION,
)

// The mParticle service's suspend entry points (AnalyticsProviderService). start and logout are
// the only app paths that call MParticle.start; the others feed it events, the user, attributes
// and the device location. startSession/endSession already return Unit in the stock app.
private const val DEMOGRAPHICS = "Lcom/wunderground/android/weather/mparticle/MParticleUserDemographics;"
internal val mParticleStart = mParticleService("start")
internal val mParticleStarted = mParticleService("started", "Ljava/util/Map;")
internal val mParticleLogEvent = mParticleService(
    "logEvent",
    "Ljava/lang/String;",
    "Lcom/wunderground/android/weather/mparticle/MParticleEventType;",
    "Ljava/util/Map;",
)
internal val mParticleLogin = mParticleService("login", DEMOGRAPHICS)
internal val mParticleRegister = mParticleService("register", DEMOGRAPHICS)
internal val mParticleLogout = mParticleService("logout")
internal val mParticleReset = mParticleService("reset")
internal val mParticleSetDeviceLocation = mParticleService(
    "setDeviceLocation",
    "Lcom/wunderground/android/weather/location/model/LocationInfo;",
)
internal val mParticleSetUserAttributes = mParticleService("setUserAttributes", "Ljava/util/Map;")

internal val mParticleServiceSuspendMethods = listOf(
    mParticleStart, mParticleStarted, mParticleLogEvent, mParticleLogin, mParticleRegister,
    mParticleLogout, mParticleReset, mParticleSetDeviceLocation, mParticleSetUserAttributes,
)

// TWC BeaconKit: the single BeaconService implementation, which builds every beacon and hands
// it to its endpoint (Airlytics) before returning the per-beacon results.
internal object StandardBeaconServiceSendBeaconsFingerprint : Fingerprint(
    definingClass = "Lcom/weather/beaconkit/StandardBeaconService;",
    name = "sendBeacons",
    returnType = "Lcom/weather/beaconkit/BeaconResults;",
    parameters = listOf("Lcom/weather/beaconkit/Event;"),
)
