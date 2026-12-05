package app.hagiahaya.patches.jakdojade.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * create(Context) of the startup initializer that starts the Google Mobile Ads SDK. Its name is
 * kept, as androidx.startup creates it by the name in the manifest. The bridge method of the same
 * name returns Object.
 */
internal object AdsInitializerCreateFingerprint : Fingerprint(
    definingClass = "Lcom/citynav/jakdojade/pl/android/appstartup/AdsInitializer;",
    name = "create",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * onCreate() of the content provider of the Google Mobile Ads SDK, which starts the SDK when the
 * app starts. Its name is kept, as Android creates it by the name in the manifest.
 */
internal object MobileAdsInitProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * Starts or stops the tracking libraries that Remote Config turns on, from the list of them it gets:
 * Koala Metrics, which collects location data, Proxi.cloud, which tracks geofences and beacons, and
 * Piano. It also stores the list, which decides if Gemius measures the audience of the screens.
 */
internal object SetUpExternalLibrariesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        string("enabledExternalLibraries"),
        string("https://reports.koalametrics.com"),
    ),
)

/**
 * Whether the user consented to a vendor of the consent form, by its IAB index, read from the IAB TCF
 * vendor consents the form stores. After each change of the consents, the app turns Gemius,
 * Koala Metrics, Proxi.cloud and Piano on or off with it.
 */
internal object VendorConsentFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        string("IABTCF_VendorConsents"),
    ),
)

/**
 * areVendorConsentsGiven() of the consent SDK of Ring Publishing, which is not obfuscated. While it
 * returns true, the app asks for personalized ads, loads the ad segments of Piano and grants
 * Google Analytics consent.
 */
internal object VendorConsentsGivenFingerprint : Fingerprint(
    definingClass = "Lcom/ringpublishing/gdpr/RingPublishingGDPR;",
    name = "areVendorConsentsGiven",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * Builds the client of the Onet ad server, which the app sends the device ID, the city and the start
 * and destination of route searches, to get sponsored routes and audience segments.
 */
internal object OnetAdServerClientFingerprint : Fingerprint(
    filters = listOf(
        string("https://csr.onet.pl"),
    ),
)
