package app.dieroboter.patches.filemanager

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.Document
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FILE_MANAGER
import org.w3c.dom.Element
import org.w3c.dom.Node

/** Ad/tracking permissions removed outright (all five present in 3.8.7). */
private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"
)

/**
 * ContentProviders whose only job is to initialize an SDK before the app's
 * own code runs: AdMob's init provider and Firebase's auto-init.
 */
private val INIT_PROVIDERS = setOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.google.firebase.provider.FirebaseInitProvider"
)

/** Firebase measurement and sessions components (services). */
private val TELEMETRY_SERVICES = setOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService"
)

/** Firebase measurement components (receivers). */
private val TELEMETRY_RECEIVERS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver"
)

private fun Element.androidName() = getAttribute("android:name")

/**
 * Collects the elements with the given tag whose android:name is in
 * [names], asserting each expected name matched exactly once: a
 * count-only check would let a duplicate mask a renamed or dropped
 * component. Nothing is removed here; the caller validates every tag
 * first, so a failed anchor cannot leave earlier tags already removed
 * when the document writes back on close. [expected] defaults to
 * [names]; the sdk-23 permission pass expects only the AD_ID subset.
 */
private fun collectNamed(
    document: Document,
    tag: String,
    names: Set<String>,
    expected: Set<String> = names
): List<Node> {
    val nodes = document.getElementsByTagName(tag)
    val dead = mutableListOf<Node>()
    val counts = names.associateWith { 0 }.toMutableMap()
    for (i in 0 until nodes.length) {
        val element = nodes.item(i) as Element
        val name = element.androidName()
        if (name in names) {
            dead += element
            counts[name] = counts.getValue(name) + 1
        }
    }
    val wrong = counts.filter { (name, count) ->
        count != if (name in expected) 1 else 0
    }
    if (wrong.isNotEmpty()) {
        throw PatchException(
            "File Manager manifest anchor failed: $tag counts $wrong " +
                "(expected each of $expected exactly once)."
        )
    }
    return dead
}

/**
 * Remove ad and tracking components (File Manager 3.8.7, manifest).
 *
 * Structural counterpart to the bytecode patches: it removes what would
 * otherwise start the ad and analytics stacks before or independently of
 * the app code.
 *
 * - Permissions: AD_ID, the three Ad Services permissions and the install
 *   referrer service permission.
 * - Providers: the AdMob and Firebase init providers, so neither SDK
 *   auto-initializes at process start (Firebase initializes lazily on
 *   first use instead; the MobileAdsInitProvider runs before any app
 *   code, so not even a premium license stops AdMob from waking up -
 *   removing the provider does).
 * - Telemetry components: the Firebase measurement service, job service
 *   and receiver, and the Firebase Sessions lifecycle service.
 *
 * The Firebase component registrars inside ComponentDiscoveryService are
 * deliberately not touched: they are inert metadata. Firebase's data flow
 * in this app is dead anyway (its event sinks are disabled by the
 * analytics patch, and the FirebaseInitProvider removal stops auto-init).
 *
 * Every removal asserts its exact name set first, so a manifest that no longer
 * matches the analyzed 3.8.7 shape fails the patch instead of silently
 * half-applying.
 */
@Suppress("unused")
val removeAdTrackingComponentsPatch = resourcePatch(
    name = "Remove ad and tracking components",
    description = "Removes from the manifest: the AdMob and Firebase auto-init providers " +
        "and Firebase's measurement and sessions components, so those SDKs do not start " +
        "at app start; and the ad-tracking permissions (AD_ID, the Ad Services permissions " +
        "and the install referrer permission).",
    default = true
) {
    compatibleWith(COMPATIBILITY_FILE_MANAGER)

    execute {
        document("AndroidManifest.xml").use { document ->
            // Validate every tag before removing anything, so a failed
            // anchor cannot leave earlier removals written back on close.
            val dead = mutableListOf<Node>()
            dead += collectNamed(document, "uses-permission", TRACKING_PERMISSIONS)
            // AD_ID is declared a second time as uses-permission-sdk-23;
            // removing only the plain element leaves it granted. It is
            // the only tracking permission with the sdk-23 form in 3.8.7.
            dead += collectNamed(
                document,
                "uses-permission-sdk-23",
                TRACKING_PERMISSIONS,
                expected = setOf("com.google.android.gms.permission.AD_ID")
            )
            dead += collectNamed(document, "provider", INIT_PROVIDERS)
            dead += collectNamed(document, "service", TELEMETRY_SERVICES)
            dead += collectNamed(document, "receiver", TELEMETRY_RECEIVERS)
            dead.forEach { it.parentNode?.removeChild(it) }
        }
    }
}
