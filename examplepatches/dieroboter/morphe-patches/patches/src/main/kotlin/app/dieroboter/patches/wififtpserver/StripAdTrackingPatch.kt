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
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"
)

private const val ADS_APPLICATION_ID_META = "com.google.android.gms.ads.APPLICATION_ID"
private const val MOBILE_ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"
private const val FAN_ACTIVITY = "com.facebook.ads.AudienceNetworkActivity"
private const val FAN_PROVIDER = "com.facebook.ads.AudienceNetworkContentProvider"
private const val FAN_QUERIES_PACKAGE = "com.facebook.katana"

/**
 * Patch 3 (analysis list): strip the ad tracking surface from the manifest.
 *
 * Removes the ad identifier permissions, the AdMob application ID meta-data,
 * the MobileAds initialization provider, and the Facebook Audience Network
 * activity, content provider and package-visibility query. (The Amazon
 * Privacy Pass permission and library the InMobi stack added in 2.4.3 are
 * gone in 2.4.4, which swapped InMobi mediation for Facebook Audience
 * Network. Its content provider instantiates at startup whether mediation
 * loads or not, so it goes too.)
 * Depends on "Remove banner ads": without the
 * application ID the ads SDK throws if anything ever initializes it, so this must
 * never be applied while ads are still active.
 */
@Suppress("unused")
val stripAdTrackingPatch = resourcePatch(
    name = "Strip ad tracking permissions and app ID",
    description = "Removes the AdMob application ID, the MobileAds initialization provider, " +
        "the Facebook Audience Network components, and the ad identifier permissions " +
        "(AD_ID and Ad Services) from the manifest. Requires 'Remove banner ads'.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WIFI_FTP_SERVER)
    dependsOn(removeBannerAdsPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            // Both declaration forms: a tracking permission declared as
            // uses-permission-sdk-23 is still granted, so it must go too.
            // None use the sdk-23 form in 2.4.4, so only the plain form is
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
            val expectedChildren = listOf(
                "meta-data" to ADS_APPLICATION_ID_META,
                "provider" to MOBILE_ADS_INIT_PROVIDER,
                "activity" to FAN_ACTIVITY,
                "provider" to FAN_PROVIDER
            )
            val deadChildren = mutableListOf<Node>()
            val matchedCounts = expectedChildren.associateWith { 0 }.toMutableMap()
            val children = application.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node !is Element) continue
                val key = node.tagName to node.getAttribute("android:name")
                if (key in matchedCounts) {
                    deadChildren += node
                    matchedCounts[key] = matchedCounts.getValue(key) + 1
                }
            }
            // Each expected child is present exactly once in 2.4.4; a
            // missing or duplicated one means the manifest shape changed
            // and the strip is incomplete. Assert per element, not just a
            // total count a duplicate could satisfy while another is
            // missing.
            for ((tag, name) in expectedChildren) {
                val count = matchedCounts.getValue(tag to name)
                if (count != 1) {
                    throw PatchException(
                        "Strip ad tracking anchor failed: expected exactly " +
                            "one $tag $name, found $count."
                    )
                }
            }
            // The Audience Network package-visibility query: a package
            // element under queries. The com.android.vending entry beside
            // it stays.
            val deadQueries = mutableListOf<Node>()
            val queriesBlocks = document.getElementsByTagName("queries")
            for (i in 0 until queriesBlocks.length) {
                val block = queriesBlocks.item(i) as Element
                val entries = block.childNodes
                for (j in 0 until entries.length) {
                    val node = entries.item(j)
                    if (node !is Element) continue
                    if (node.tagName == "package" &&
                        node.getAttribute("android:name") == FAN_QUERIES_PACKAGE
                    ) {
                        deadQueries += node
                    }
                }
            }
            if (deadQueries.size != 1) {
                throw PatchException(
                    "Strip ad tracking anchor failed: expected exactly one " +
                        "queries package $FAN_QUERIES_PACKAGE, " +
                        "found ${deadQueries.size}."
                )
            }
            deadPermissions.forEach { it.parentNode?.removeChild(it) }
            deadChildren.forEach { application.removeChild(it) }
            deadQueries.forEach { it.parentNode?.removeChild(it) }
        }
    }
}
