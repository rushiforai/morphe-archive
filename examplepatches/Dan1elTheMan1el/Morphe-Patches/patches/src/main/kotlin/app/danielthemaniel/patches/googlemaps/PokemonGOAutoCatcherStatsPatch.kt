package app.danielthemaniel.patches.googlemaps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val LISTENER = "app.danielthemaniel.patches.googlemaps.extension.GoPlusListener"
private const val OVERLAY = "Lapp/danielthemaniel/patches/googlemaps/extension/GoPlusOverlay;"

/** Declares the notification listener that reads Pokémon GO's auto-catcher notification. */
private val autoCatcherListenerManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            // Android 11+ hides other apps unless they are declared: the listener reads the game's strings
            // and the first-launch prompt checks that the game is installed.
            val queries = doc.getElementsByTagName("queries").let { if (it.length > 0) it.item(0) as Element else null }
                ?: doc.createElement("queries").also { doc.documentElement.insertBefore(it, application) }
            for (game in listOf("com.nianticlabs.pokemongo", "com.nianticlabs.pokemongo.ares")) {
                queries.appendChild(doc.createElement("package").apply { setAttributeNS(ANDROID_NS, "android:name", game) })
            }
            val services = doc.getElementsByTagName("service")
            if ((0 until services.length).any { (services.item(it) as Element).getAttributeNS(ANDROID_NS, "name") == LISTENER })
                throw PatchException("the auto-catcher listener is already declared")
            application.appendChild(doc.createElement("service").apply {
                setAttributeNS(ANDROID_NS, "android:name", LISTENER)
                setAttributeNS(ANDROID_NS, "android:exported", "true")
                setAttributeNS(ANDROID_NS, "android:label", "Pokémon GO auto-catcher stats")
                setAttributeNS(ANDROID_NS, "android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
                appendChild(doc.createElement("intent-filter").apply {
                    appendChild(doc.createElement("action").apply {
                        setAttributeNS(ANDROID_NS, "android:name", "android.service.notification.NotificationListenerService")
                    })
                })
                // The auto-catcher's notification is an ongoing one: ask for every type.
                appendChild(doc.createElement("meta-data").apply {
                    setAttributeNS(ANDROID_NS, "android:name", "android.service.notification.default_filter_types")
                    setAttributeNS(ANDROID_NS, "android:value", "alerting|silent|ongoing")
                })
            })
        }
    }
}

/**
 * Reads Pokémon GO's auto-catcher notification (Go Plus, Go Plus +, or a companion device) the way
 * PoGo+LE does, and shows a small card like the speedometer with a connection dot and the session's
 * catches, spins and runaways: over the phone's map (bottom left, draggable) and on the Android Auto
 * screen drawn by "Native navigation for Android Auto".
 *
 *  - Manifest: a NotificationListenerService (extension GoPlusListener). On first launch with
 *    Pokémon GO installed, Maps offers its notification-access setting.
 *  - MapsActivity.onResume(): adds the card to the window (extension GoPlusOverlay).
 *  - Android Auto: the native car renderer passes Maps' car screen to GoPlusOverlay.carSurface.
 */
@Suppress("unused")
val pokemonGoAutoCatcherStatsPatch = patch(
    name = "Pokémon GO auto-catcher stats",
    description = "Shows your Pokémon GO auto-catcher's catches, spins and runaways in a small box like the " +
        "speedometer, with a connection dot, on the phone and on Android Auto. Needs notification access, " +
        "which Maps asks for on first launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE_MAPS)
    dependsOn(googleMapsExtensionPatch, autoCatcherListenerManifestPatch)

    execute {
        var activity: String? = "Lcom/google/android/maps/MapsActivity;"
        var onResume: MutableMethod? = null
        while (activity != null && activity.startsWith("L") && !activity.startsWith("Landroid/")) {
            val c = classDefByOrNull(activity) ?: break
            if (c.methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() && it.implementation != null }) {
                onResume = mutableClassDefBy(activity).methods.first { it.name == "onResume" && it.parameterTypes.isEmpty() }
                break
            }
            activity = c.superclass
        }
        (onResume ?: throw PatchException("MapsActivity has no onResume()")).addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $OVERLAY->onResume(Landroid/app/Activity;)V",
        )
    }
}
