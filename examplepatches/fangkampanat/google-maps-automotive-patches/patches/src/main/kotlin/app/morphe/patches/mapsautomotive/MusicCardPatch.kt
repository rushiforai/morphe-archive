package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.logging.Logger

// The song that plays, on the map, a separate patch: MusicCard draws the card and MusicPlayer reads Android's media sessions
// and starts the chosen music app or the last one. Off until turned on in a Settings row, which also gets Android's access for it.
//
// - The hook: MusicCard.install at the start of MapsActivity's onCreate (Battery icon's hook point), which follows Maps'
//   screens from then on.
// - Manifest: MusicAccess, the notification listener that holds the access. It is declared switched off, so Android never
//   starts it and Maps gets no notification. And, for Android 11 and newer, that Maps may see the apps with a receiver for
//   media buttons, a media browser service or a launcher entry: a music app's name, icon, screen and receiver.
// Required: no other notification listener in Maps' manifest (Android would start that one with the access), else the patch
// fails.

private const val MUSIC_CARD = "Lapp/morphe/extension/mapsautomotive/patches/MusicCard;"
private const val MUSIC_ACCESS = "app.morphe.extension.mapsautomotive.patches.MusicAccess"
private const val LISTENER_ACTION = "android.service.notification.NotificationListenerService"
private const val LISTENER_PERMISSION = "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
private val musicAppActions = listOf("android.intent.action.MEDIA_BUTTON", "android.media.browse.MediaBrowserService")
private val musicCardLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.MusicCardPatch")

private val musicCardManifestPatch = resourcePatch {
    dependsOn(manifestPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.directChildren("application").single()
            val listeners = application.directChildren("service").filter { service ->
                service.getAttribute("android:permission") == LISTENER_PERMISSION ||
                    service.directChildren("intent-filter").any { it.names("action").contains(LISTENER_ACTION) }
            }
            if (listeners.isNotEmpty()) {
                throw PatchException("Music card: Maps has a notification listener: ${listeners.map { it.getAttribute("android:name") }}")
            }
            application.appendChild(musicAccess(document))
            showMusicApps(document, manifest)
        }
    }
}

@Suppress("unused")
val musicCardPatch = bytecodePatch(
    name = "Music card",
    description = "Shows the song that plays in one of three corners of the map while Maps is full screen or in a launcher's frame: its cover, name and " +
        "artist, with previous, play or pause, and next. After the car starts, its play button starts the music app you choose, or the one " +
        "that played last. " +
        "Works with music apps as they are. Off by default: turn it on in the Music card row in Settings, which asks for " +
        "Android's permission.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch, musicCardManifestPatch)

    execute {
        requireExtensionMethod(MUSIC_CARD, "install", listOf("Landroid/app/Activity;"), "V")
        requireExtensionMethod(MUSIC_CARD, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(MUSIC_CARD, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(MUSIC_CARD, "getSettingsAction", listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;")
        classDefByOrNull("L${MUSIC_ACCESS.replace('.', '/')};") ?: throw PatchException("Missing extension class $MUSIC_ACCESS")

        val method = findHierarchyHook(MAIN_CLASS, "Maps activity onCreate") {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
        }
        method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $MUSIC_CARD->install(Landroid/app/Activity;)V")
        IncludedFeatures.settingsRows += MUSIC_CARD
        IncludedFeatures.features += "music_card"
        musicCardLogger.info("Music card: hooked $method")
    }
}

private fun Element.names(tag: String) = directChildren(tag).map { it.getAttribute("android:name") }

private fun musicAccess(document: Document): Element {
    val service = document.createElement("service")
    service.setAttribute("android:name", MUSIC_ACCESS)
    service.setAttribute("android:permission", LISTENER_PERMISSION)
    service.setAttribute("android:enabled", "false")
    service.setAttribute("android:exported", "true")
    val action = document.createElement("action")
    action.setAttribute("android:name", LISTENER_ACTION)
    service.appendChild(document.createElement("intent-filter").also { it.appendChild(action) })
    return service
}

private fun showMusicApps(document: Document, manifest: Element) {
    val queries = manifest.directChildren("queries").firstOrNull() ?: throw PatchException("Music card: no queries in the manifest")
    musicAppActions.forEach { name ->
        if (queries.directChildren("intent").any { it.names("action").contains(name) }) return@forEach
        val action = document.createElement("action")
        action.setAttribute("android:name", name)
        queries.appendChild(document.createElement("intent").also { it.appendChild(action) })
    }
    val launcher = document.createElement("intent")
    for ((tag, name) in listOf("action" to "android.intent.action.MAIN", "category" to "android.intent.category.LAUNCHER")) {
        launcher.appendChild(document.createElement(tag).also { it.setAttribute("android:name", name) })
    }
    queries.appendChild(launcher)
}
