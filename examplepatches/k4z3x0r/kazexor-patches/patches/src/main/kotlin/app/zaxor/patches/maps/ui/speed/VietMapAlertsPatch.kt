package app.zaxor.patches.maps.ui.speed

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private val VIETMAP_ALERT_PACKAGES = listOf(
    "vn.vietmap.live",
    "com.wynauto.wyn",
    "com.chisadin.wazemod",
    "com.chisadin.linhtinh",
    "com.kaibatech.drivedeck.xadas",
)

private val vietMapAlertsQueriesPatch = resourcePatch(
    description = "Declares scoped Android 11+ <queries> visibility for VIETMAP LIVE, WYN Auto, Waze Mod, and xADAS alert providers.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val queriesList = doc.getElementsByTagName("queries")
            val queries = (0 until queriesList.length)
                .map { queriesList.item(it) as Element }
                .firstOrNull { it.parentNode == root }
                ?: doc.createElement("queries").also { root.appendChild(it) }
            val existing = mutableSetOf<String>()
            val pkgs = queries.getElementsByTagName("package")
            for (i in 0 until pkgs.length) {
                val el = pkgs.item(i) as Element
                val name = el.getAttributeNS(ANDROID_NS, "name").ifEmpty { el.getAttribute("android:name") }
                if (name.isNotEmpty()) existing += name
            }
            for (pkg in VIETMAP_ALERT_PACKAGES) {
                if (pkg !in existing) {
                    queries.appendChild(doc.createElement("package").apply {
                        setAttributeNS(ANDROID_NS, "android:name", pkg)
                    })
                }
            }
        }
    }
}

/**
 * Adds scoped package visibility and Customization Hub companion setup for VIETMAP LIVE, WYN Auto,
 * Waze Mod, and xADAS driving-alert apps (zero QUERY_ALL_PACKAGES, zero unverified Binder IPC).
 */
@Suppress("unused")
val vietMapAlertsPatch = bytecodePatch(
    name = "VietMap Live, WYN & Waze Mod companion setup",
    description = "Connects live non-root VIETMAP LIVE speed-limit & camera alerts via Android's official " +
        "AppWidgetHost (zero root, zero VietMap patching, zero QUERY_ALL_PACKAGES) and detects installed " +
        "WYN Auto, Waze Mod, and xADAS alert providers in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, vietMapAlertsQueriesPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("vietMapAlertsPatched")
    }
}
