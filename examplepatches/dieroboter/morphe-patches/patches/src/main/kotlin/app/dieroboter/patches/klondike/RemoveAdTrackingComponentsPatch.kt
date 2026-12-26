package app.dieroboter.patches.klondike

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.Document
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_KLONDIKE
import org.w3c.dom.Element
import org.w3c.dom.Node

/** Ad/tracking permissions removed outright (all five present in 6.0). */
private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"
)

/**
 * ContentProviders whose only job is to initialize an SDK before the app's
 * own code runs: the ad networks' init providers, Facebook's init provider
 * and Firebase's auto-init.
 */
private val INIT_PROVIDERS = setOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider2",
    "com.doodlemobile.helper.AudienceNetworkContentProvider2",
    "com.facebook.internal.FacebookInitProvider2",
    "com.google.firebase.provider.FirebaseInitProvider"
)

private fun Element.androidName() = getAttribute("android:name")

/**
 * Collects the elements with the given tag whose android:name is in
 * [names], asserting each expected name matched exactly once: a
 * count-only check would let a duplicate mask a renamed or dropped
 * component. Removal is the caller's, after every anchor in the
 * document has passed, so a failed anchor leaves it untouched.
 */
private fun collectNamed(document: Document, tag: String, names: Set<String>): List<Node> {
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
    val wrong = counts.filterValues { it != 1 }
    if (wrong.isNotEmpty()) {
        throw PatchException(
            "Klondike manifest anchor failed: $tag counts $wrong " +
                "(expected each of $names exactly once)."
        )
    }
    return dead
}

/**
 * Remove ad and tracking components (Klondike Solitaire 6.0, manifest).
 *
 * Structural counterpart to the two bytecode patches: it removes what would
 * otherwise start the ad and analytics stacks before or independently of
 * the game code.
 *
 * - Permissions: AD_ID, the three Ad Services permissions and the install
 *   referrer service permission.
 * - Providers: the AdMob, Audience Network (both the Meta and the
 *   DoodleMobile-helper copies), Facebook and Firebase init providers, so
 *   none of those SDKs auto-initialize at process start.
 *
 * The Firebase component registrars inside ComponentDiscoveryService are
 * deliberately not touched: they are inert metadata, and removing component
 * registrations is the change that crashed the MobilityWare Solitaire
 * build on device. Firebase's data flow in this app is dead anyway (its
 * only consumer, DoodleBI, is disabled by the analytics patch, and the
 * FirebaseInitProvider removal stops auto-init).
 *
 * Every removal asserts its exact name set first, so a manifest that no longer
 * matches the analyzed 6.0 shape fails the patch instead of silently
 * half-applying.
 */
@Suppress("unused")
val removeAdTrackingComponentsPatch = resourcePatch(
    name = "Remove ad and tracking components",
    description = "Removes from the manifest: the ad networks' and Facebook's auto-init " +
        "providers (AdMob, Audience Network x2, Facebook) and Firebase's init provider, so " +
        "none of those SDKs initialize at app start; and the ad-tracking permissions (AD_ID, " +
        "the Ad Services permissions and the install referrer permission).",
    default = true
) {
    compatibleWith(COMPATIBILITY_KLONDIKE)

    execute {
        document("AndroidManifest.xml").use { document ->
            // Scan both declaration forms: a tracking permission declared
            // as uses-permission-sdk-23 is still granted on modern
            // Android and must not survive the strip. Presence of the
            // sdk-23 form is not asserted; the removed name set is, so
            // an sdk-23 duplicate of a plain declaration cannot break
            // the count.
            val removedPermissionNames = mutableSetOf<String>()
            val deadPermissions = mutableListOf<Node>()
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as Element
                    if (element.androidName() in TRACKING_PERMISSIONS) {
                        deadPermissions += element
                        removedPermissionNames += element.androidName()
                    }
                }
            }
            // Assert before removing, matching the other strip patches:
            // a failed anchor leaves the document untouched.
            if (removedPermissionNames != TRACKING_PERMISSIONS) {
                throw PatchException(
                    "Klondike manifest anchor failed: expected permissions " +
                        "$TRACKING_PERMISSIONS, found $removedPermissionNames."
                )
            }
            val deadProviders = collectNamed(document, "provider", INIT_PROVIDERS)
            deadPermissions.forEach { it.parentNode?.removeChild(it) }
            deadProviders.forEach { it.parentNode?.removeChild(it) }
        }
    }
}
