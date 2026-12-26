package app.dieroboter.patches.wififtpserver

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_WIFI_FTP_SERVER
import org.w3c.dom.Element
import org.w3c.dom.Node

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "com.amazon.privacypass.ATTEST"
)

private const val ADS_APPLICATION_ID_META = "com.google.android.gms.ads.APPLICATION_ID"
private const val MOBILE_ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"
private const val PRIVACY_PASS_LIBRARY = "com.amazon.privacypass"

/**
 * Patch 3 (analysis list): strip the ad tracking surface from the manifest.
 *
 * Removes the ad identifier permissions, the Amazon Privacy Pass attestation
 * permission and library (added by the InMobi ad stack in 2.4.3), the AdMob
 * application ID meta-data and the MobileAds initialization provider.
 * Depends on "Remove banner ads": without the
 * application ID the ads SDK throws if anything ever initializes it, so this must
 * never be applied while ads are still active.
 */
@Suppress("unused")
val stripAdTrackingPatch = resourcePatch(
    name = "Strip ad tracking permissions and app ID",
    description = "Removes the AdMob application ID, the MobileAds initialization provider, " +
        "the ad identifier permissions (AD_ID and Ad Services) and the Amazon Privacy Pass " +
        "attestation permission and library from the manifest. " +
        "Requires 'Remove banner ads'.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WIFI_FTP_SERVER)
    dependsOn(removeBannerAdsPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            // Both declaration forms: a tracking permission declared as
            // uses-permission-sdk-23 is still granted, so it must go too.
            // None use the sdk-23 form in 2.4.3, so only the plain form is
            // asserted below.
            val deadPermissions = mutableListOf<Node>()
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val permissions = document.getElementsByTagName(tag)
                for (i in 0 until permissions.length) {
                    val element = permissions.item(i) as Element
                    if (element.getAttribute("android:name") in AD_PERMISSIONS) {
                        deadPermissions += element
                    }
                }
            }
            val removedNames = deadPermissions
                .map { (it as Element).getAttribute("android:name") }
                .toSet()
            if (removedNames != AD_PERMISSIONS) {
                throw PatchException(
                    "Strip ad tracking anchor failed: expected permissions " +
                        "$AD_PERMISSIONS, found $removedNames."
                )
            }
            val application = document
                .getElementsByTagName("application")
                .item(0) as? Element
                ?: throw PatchException(
                    "WiFi FTP Server anchor failed: no application element " +
                        "in AndroidManifest.xml."
                )
            val expectedChildren = mapOf(
                "meta-data" to ADS_APPLICATION_ID_META,
                "provider" to MOBILE_ADS_INIT_PROVIDER,
                "uses-library" to PRIVACY_PASS_LIBRARY
            )
            val deadChildren = mutableListOf<Node>()
            val matchedCounts = expectedChildren.keys.associateWith { 0 }.toMutableMap()
            val children = application.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node !is Element) continue
                val name = node.getAttribute("android:name")
                if (expectedChildren[node.tagName] == name) {
                    deadChildren += node
                    matchedCounts[node.tagName] =
                        matchedCounts.getValue(node.tagName) + 1
                }
            }
            // The application ID meta-data, init provider and Privacy Pass
            // library are each present exactly once in 2.4.3; a missing
            // or duplicated one means the manifest shape changed and the
            // strip is incomplete. Assert per element, not just a total
            // count a duplicate could satisfy while another is missing.
            for ((tag, name) in expectedChildren) {
                if (matchedCounts.getValue(tag) != 1) {
                    throw PatchException(
                        "Strip ad tracking anchor failed: expected exactly " +
                            "one $tag $name, found ${matchedCounts.getValue(tag)}."
                    )
                }
            }
            deadPermissions.forEach { it.parentNode?.removeChild(it) }
            deadChildren.forEach { application.removeChild(it) }
        }
    }
}
