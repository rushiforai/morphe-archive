package app.zaxor.patches.maps.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** Shared warning icons bundled for external telemetry (Waze / Flitsmeister / Blitzer / OSM cameras). */
internal val navigationWarningIcons = resourcePatch(
    description = "Bundles navigation warning icons for speed cameras and external hazard providers.",
) {
    execute {
        val names = listOf(
            "speed_trap", "poor_road", "speed_camera", "average_speed", "traffic_jam",
            "speed_trap_hotspot", "incident", "wrong_way", "bridge", "roadworks",
            "emergency", "maximum_speed_unknown", "animals", "border_nl", "speed_limit_130",
            "traffic_camera", "matrix", "level_crossing", "traffic_light",
        )
        for (name in names) {
            val destination = get("assets/morphe/navigation-warning-icons/$name.png")
            destination.parentFile.mkdirs()
            val input = object {}.javaClass.getResourceAsStream("/navigation-warning-icons/$name.png")
                ?: throw PatchException("Missing navigation warning icon: $name")
            input.use { source -> destination.outputStream().use(source::copyTo) }
        }
    }
}

/**
 * Declares explicit <queries> visibility for Google Android Auto and community Car App hosts
 * (DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AARE) without requesting QUERY_ALL_PACKAGES.
 */
internal val androidAutoHostVisibility = resourcePatch(
    description = "Declares explicit Android 11+ <queries> visibility for Android Auto and community car hosts.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val queries = (0 until doc.getElementsByTagName("queries").length)
                .map { doc.getElementsByTagName("queries").item(it) as Element }
                .firstOrNull { it.parentNode == root }
                ?: doc.createElement("queries").also { root.appendChild(it) }

            val existingPackages = (0 until queries.getElementsByTagName("package").length)
                .map { (queries.getElementsByTagName("package").item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
                .toMutableSet()

            val carHosts = listOf(
                "com.google.android.projection.gearhead",
                "nl.johninnl.drivedeck",
                "com.twinksoftware.gearslip",
                "app.vela",
                "com.waze",
                "nl.flitsmeister",
            )
            for (pkg in carHosts) {
                if (existingPackages.add(pkg)) {
                    queries.appendChild(doc.createElement("package").apply {
                        setAttributeNS(ANDROID_NS, "android:name", pkg)
                    })
                }
            }

            val existingActions = (0 until queries.getElementsByTagName("action").length)
                .map { (queries.getElementsByTagName("action").item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
                .toMutableSet()
            val hostActions = listOf(
                "androidx.car.app.CarAppService",
                "android.car.template.host.RendererService",
            )
            for (action in hostActions) {
                if (existingActions.add(action)) {
                    queries.appendChild(doc.createElement("intent").apply {
                        appendChild(doc.createElement("action").apply {
                            setAttributeNS(ANDROID_NS, "android:name", action)
                        })
                    })
                }
            }
        }
    }
}
