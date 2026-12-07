package app.zaxor.patches.maps.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

private const val EXTERNAL_LINKS = "Lapp/zaxor/extension/maps/MapsExternalLinks;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MAPS_ACTIVITY_NAME = "com.google.android.maps.MapsActivity"

private val externalMapLinksManifestPatch = resourcePatch(
    description = "Registers scoped intent-filters on MapsActivity for Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes links.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            val mapsAct = (0 until activities.length)
                .map { activities.item(it) as Element }
                .firstOrNull {
                    val name = it.getAttributeNS(ANDROID_NS, "name").ifEmpty { it.getAttribute("android:name") }
                    name == MAPS_ACTIVITY_NAME
                } ?: throw PatchException("Open external map links: $MAPS_ACTIVITY_NAME not found in AndroidManifest.xml")

            fun addHostFilter(
                hosts: List<String>,
                schemes: List<String> = listOf("https"),
                paths: List<String> = emptyList(),
                pathPrefixes: List<String> = emptyList(),
                pathPatterns: List<String> = emptyList(),
            ) {
                val filter = doc.createElement("intent-filter")
                filter.appendChild(doc.createElement("action").apply {
                    setAttributeNS(ANDROID_NS, "android:name", "android.intent.action.VIEW")
                })
                filter.appendChild(doc.createElement("category").apply {
                    setAttributeNS(ANDROID_NS, "android:name", "android.intent.category.DEFAULT")
                })
                filter.appendChild(doc.createElement("category").apply {
                    setAttributeNS(ANDROID_NS, "android:name", "android.intent.category.BROWSABLE")
                })
                for (scheme in schemes) {
                    filter.appendChild(doc.createElement("data").apply {
                        setAttributeNS(ANDROID_NS, "android:scheme", scheme)
                    })
                }
                for (h in hosts) {
                    filter.appendChild(doc.createElement("data").apply {
                        setAttributeNS(ANDROID_NS, "android:host", h)
                    })
                }
                for (exact in paths) {
                    filter.appendChild(doc.createElement("data").apply {
                        setAttributeNS(ANDROID_NS, "android:path", exact)
                    })
                }
                for (prefix in pathPrefixes) {
                    filter.appendChild(doc.createElement("data").apply {
                        setAttributeNS(ANDROID_NS, "android:pathPrefix", prefix)
                    })
                }
                for (pattern in pathPatterns) {
                    filter.appendChild(doc.createElement("data").apply {
                        setAttributeNS(ANDROID_NS, "android:pathPattern", pattern)
                    })
                }
                mapsAct.appendChild(filter)
            }

            addHostFilter(listOf("maps.apple.com", "beta.maps.apple.com"), schemes = listOf("https", "http"))
            addHostFilter(
                listOf("openstreetmap.org", "www.openstreetmap.org", "m.openstreetmap.org"),
                paths = listOf("/"),
                pathPrefixes = listOf("/directions", "/search", "/node/", "/way/", "/relation/"),
            )
            addHostFilter(
                listOf("waze.com", "www.waze.com", "ul.waze.com"),
                paths = listOf("/ul", "/live-map"),
                pathPrefixes = listOf("/ul/", "/live-map/"),
            )
            addHostFilter(
                listOf("bing.com", "www.bing.com"),
                paths = listOf("/maps"),
                pathPrefixes = listOf("/maps/"),
            )
            addHostFilter(
                listOf("plus.codes", "www.plus.codes"),
                pathPatterns = listOf("/.*+.*"),
            )
        }
    }
}

/**
 * Enables Google Maps to open Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes links
 * directly by translating them offline into validated `geo:` URIs on MapsActivity launch/newIntent.
 */
@Suppress("unused")
val externalMapLinksPatch = bytecodePatch(
    name = "Open external map links",
    description = "Lets Google Maps open Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes links " +
        "directly by translating them offline into geo: URIs (zero network calls; respects Master Pause).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, externalMapLinksManifestPatch)

    execute {
        val onCreate = findMapsActivityMethod("onCreate", listOf("Landroid/os/Bundle;"))
        onCreate.addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTERNAL_LINKS->rewriteActivityIntent(Landroid/app/Activity;)V",
        )
        val onNewIntent = findMapsActivityMethod("onNewIntent", listOf("Landroid/content/Intent;"))
        onNewIntent.addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTERNAL_LINKS->rewriteNewIntent(Landroid/app/Activity;Landroid/content/Intent;)Landroid/content/Intent;",
        )
        markZaxorPatched("externalLinksPatched")
    }
}
