package app.zaxor.patches.maps.extras

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val GO_PLUS_LISTENER = "app.danielthemaniel.patches.googlemaps.extension.GoPlusListener"
private const val GO_PLUS_OVERLAY = "Lapp/danielthemaniel/patches/googlemaps/extension/GoPlusOverlay;"

private val autoCatcherListenerManifestPatch = resourcePatch(
    description = "Declares the notification listener service for Pokémon GO auto-catcher stats.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            val queries = doc.getElementsByTagName("queries").let {
                if (it.length > 0) it.item(0) as Element else null
            } ?: doc.createElement("queries").also { doc.documentElement.insertBefore(it, application) }

            for (game in listOf("com.nianticlabs.pokemongo", "com.nianticlabs.pokemongo.ares")) {
                queries.appendChild(doc.createElement("package").apply {
                    setAttributeNS(ANDROID_NS, "android:name", game)
                })
            }
            val services = doc.getElementsByTagName("service")
            if ((0 until services.length).any {
                    (services.item(it) as Element).getAttributeNS(ANDROID_NS, "name") == GO_PLUS_LISTENER
                }
            ) throw PatchException("Pokémon GO auto-catcher listener is already declared")

            application.appendChild(doc.createElement("service").apply {
                setAttributeNS(ANDROID_NS, "android:name", GO_PLUS_LISTENER)
                setAttributeNS(ANDROID_NS, "android:exported", "true")
                setAttributeNS(ANDROID_NS, "android:label", "Pokémon GO auto-catcher stats")
                setAttributeNS(ANDROID_NS, "android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
                appendChild(doc.createElement("intent-filter").apply {
                    appendChild(doc.createElement("action").apply {
                        setAttributeNS(ANDROID_NS, "android:name", "android.service.notification.NotificationListenerService")
                    })
                })
                appendChild(doc.createElement("meta-data").apply {
                    setAttributeNS(ANDROID_NS, "android:name", "android.service.notification.default_filter_types")
                    setAttributeNS(ANDROID_NS, "android:value", "alerting|silent|ongoing")
                })
            })
        }
    }
}

/**
 * Optional fun patch: displays Pokémon GO auto-catcher catches, spins, and runaways in a draggable
 * HUD card over Maps (phone and Android Auto). Based on Dan1elTheMan1el/Morphe-Patches (GPL-3.0).
 * Opt-in (default = false).
 */
@Suppress("unused")
val pokemonGoAutoCatcherStatsPatch = bytecodePatch(
    name = "Pokémon GO auto-catcher stats",
    description = "Optional: shows your Pokémon GO auto-catcher's catches, spins, and runaways in a compact " +
        "draggable card over the map (requires standard Android notification access when Pokémon GO is installed).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, autoCatcherListenerManifestPatch)

    execute {
        findMapsActivityMethod("onResume").addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p0 }, $GO_PLUS_OVERLAY->onResume(Landroid/app/Activity;)V",
        )
    }
}
