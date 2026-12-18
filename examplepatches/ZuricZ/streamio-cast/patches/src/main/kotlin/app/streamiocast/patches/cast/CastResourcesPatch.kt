package app.streamiocast.patches.cast

import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.resource.ResourceType

private const val NS_ANDROID = "android"

/** The app's Application class from the manifest, as a dex type, or null. Read by [castPatch]. */
internal var applicationClassType: String? = null

/**
 * Manifest entries, icons and library resources for the Cast extension.
 */
internal val castResourcesPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            val packageName = manifest.root.attribute("package").orEmpty()
            applicationClassType = application.attribute("$NS_ANDROID:name")?.let { name ->
                val full = if (name.startsWith(".")) packageName + name else if ('.' !in name) "$packageName.$name" else name
                "L" + full.replace('.', '/') + ";"
            }

            application.appendChild("activity") {
                setAttribute("$NS_ANDROID:name", extensionClassName("CastActivity"))
                setAttribute("$NS_ANDROID:exported", "false")
                setAttribute("$NS_ANDROID:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                setAttribute("$NS_ANDROID:label", "Cast")
                setAttribute("$NS_ANDROID:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden")
            }

            // Keeps casting (the audio converter and the subtitles) going with Stremio closed.
            application.appendChild("service") {
                setAttribute("$NS_ANDROID:name", extensionClassName("CastService"))
                setAttribute("$NS_ANDROID:exported", "false")
                setAttribute("$NS_ANDROID:foregroundServiceType", "mediaPlayback")
            }

            // Read by CastContext to create the CastOptions.
            application.appendChild("meta-data") {
                setAttribute("$NS_ANDROID:name", "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME")
                setAttribute("$NS_ANDROID:value", extensionClassName("CastOptionsProvider"))
            }

            // From the manifest of play-services-basement. Play services checks it before it loads the
            // Cast module; the value is in library-values.xml.
            val metaData = application.children.filter { it.tag == "meta-data" }.mapNotNull { it.attribute("$NS_ANDROID:name") }
            if ("com.google.android.gms.version" !in metaData) {
                application.appendChild("meta-data") {
                    setAttribute("$NS_ANDROID:name", "com.google.android.gms.version")
                    setAttribute("$NS_ANDROID:value", "@integer/google_play_services_version")
                }
            }

            // From the manifest of play-services-cast-framework, which Morphe does not merge.
            val permissions = manifest.elements("uses-permission").mapNotNull { it.attribute("$NS_ANDROID:name") }.toSet()
            // ACCESS_NETWORK_STATE: the Cast framework. CHANGE_WIFI_MULTICAST_STATE: the multicast
            // lock of the DLNA search, without which some phones drop the TVs' replies. The rest:
            // CastService (Stremio 2.7.0 has them already, for its own server).
            for (permission in listOf(
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.CHANGE_WIFI_MULTICAST_STATE",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.WAKE_LOCK",
            )) {
                if (permission in permissions) continue
                manifest.root.insertChild(application.index, "uses-permission") {
                    setAttribute("$NS_ANDROID:name", permission)
                }
            }
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.insertChild(application.index, "queries")
            queries.appendChild("package") {
                setAttribute("$NS_ANDROID:name", "com.google.android.gms.policy_cast_dynamite")
            }
        }

        // META-INF/services files of the bundled libraries, with the extension's class names (written
        // by the extension build). Morphe merges only dex code; ServiceLoader reads these from the APK.
        object {}.javaClass.getResourceAsStream("/extensions/extension.services")?.bufferedReader()?.use { reader ->
            reader.readLines().filter { '=' in it }.forEach { line ->
                val service = line.substringBefore('=')
                val file = resourceFile("META-INF/services/$service", false)
                file.parentFile.mkdirs()
                file.writeText(line.substringAfter('=').split(',').joinToString("\n", postfix = "\n"))
            }
        }

        // ffmpeg and ffprobe (scripts/build-ffmpeg-android.sh) for Stremio's streaming server, which then
        // converts the audio for Chromecasts (see Ffmpeg in the extension). As native libraries: the
        // installer extracts them (Stremio has extractNativeLibs="true") to the only folder an app may
        // run programs from.
        // Not into a 32-bit build: an arm64-v8a folder there would make an arm64 phone take it as the app's
        // ABI and leave out Stremio's own (32-bit) libraries. A base APK with no libraries at all (Morphe
        // Manager patches the base of a bundle and installs it with the bundle's ABI split) gets them: they
        // install next to the split's arm64-v8a libraries.
        val abis = resourceFile("lib", false).list()?.toList().orEmpty()
        if (abis.isEmpty() || "arm64-v8a" in abis) {
            for (binary in listOf("libstreamiocast_ffmpeg.so", "libstreamiocast_ffprobe.so")) {
                val input = object {}.javaClass.getResourceAsStream("/stremio/ffmpeg/arm64-v8a/$binary")
                    ?: throw PatchException("$binary is missing from the patches")
                val file = resourceFile("lib/arm64-v8a/$binary", false)
                file.parentFile.mkdirs()
                input.use { source -> file.outputStream().use { source.copyTo(it) } }
            }
        } else {
            java.util.logging.Logger.getLogger("app.streamiocast.patches.cast.CastResourcesPatch").warning("Not an arm64-v8a build of Stremio (libraries for $abis only): no audio conversion for Chromecasts")
        }

        // Icons of the patch (Material, 24 dp, white): the cast button in Stremio's control bar (Stremio's
        // icon button tints it like its other icons), the device icon of the "Cast to" list, and the
        // cast screen's volume. Stremio has none of these.
        mapOf(
            "streamiocast_cast" to "M21,3L3,3c-1.1,0 -2,0.9 -2,2v3h2L3,5h18v14h-7v2h7c1.1,0 2,-0.9 2,-2L23,5c0,-1.1 -0.9,-2 -2,-2zM1,18v3h3c0,-1.66 -1.34,-3 -3,-3zM1,14v2c2.76,0 5,2.24 5,5h2c0,-3.87 -3.13,-7 -7,-7zM1,10v2c4.97,0 9,4.03 9,9h2c0,-6.08 -4.93,-11 -11,-11z",
            "streamiocast_tv" to "M21,3L3,3c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h5v2h8v-2h5c1.1,0 1.99,-0.9 1.99,-2L23,5c0,-1.1 -0.9,-2 -2,-2zM21,17L3,17L3,5h18v12z",
            "streamiocast_volume" to "M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02zM14,3.23v2.06c2.89,0.86 5,3.54 5,6.71s-2.11,5.85 -5,6.71v2.06c4.01,-0.91 7,-4.49 7,-8.77s-2.99,-7.86 -7,-8.77z",
            "streamiocast_volume_off" to "M16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v2.21l2.45,2.45c0.03,-0.2 0.05,-0.41 0.05,-0.63zM19,12c0,0.94 -0.2,1.82 -0.54,2.64l1.51,1.51C20.63,14.91 21,13.5 21,12c0,-4.28 -2.99,-7.86 -7,-8.77v2.06c2.89,0.86 5,3.54 5,6.71zM4.27,3L3,4.27 7.73,9H3v6h4l5,5v-6.73l4.25,4.25c-0.67,0.52 -1.42,0.93 -2.25,1.18v2.06c1.38,-0.31 2.63,-0.95 3.69,-1.81L19.73,21 21,19.73l-9,-9L4.27,3zM12,4L9.91,6.09 12,8.18V4z",
        ).forEach { (name, path) ->
            if (hasResourceId(ResourceType.DRAWABLE, name)) return@forEach
            resourceFile("res/drawable/$name.xml", false).apply { parentFile.mkdirs() }.writeText(
                """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp" android:height="24dp"
                    android:viewportWidth="24" android:viewportHeight="24">
                    <path android:fillColor="#FFFFFFFF" android:pathData="$path" />
                </vector>
                """.trimIndent() + "\n",
            )
        }

        // Value resources of the bundled libraries that the app does not have yet.
        // LibraryResources in the extension maps the libraries' R fields to them at runtime.
        val source = object {}.javaClass.getResourceAsStream("/stremio/cast/library-values.xml")
            ?: error("library-values.xml is missing from the patches file")
        readXml(source).use { values ->
            // The encoder reads the type of a values file from its name, so each type gets its own
            // file, such as res/values/bools.xml. Opened with copy = false, a file adds to the app's
            // resources of that type without reading them.
            values.root.children
                .groupBy { if (it.tag == "item") it.attribute("type") else it.tag }
                .forEach { (typeName, elements) ->
                    val type = typeName?.let(ResourceType::fromValueOrNull) ?: return@forEach
                    val missing = elements.filter { element ->
                        element.attribute("name")?.let { !hasResourceId(type, it) } ?: false
                    }
                    if (missing.isEmpty()) return@forEach
                    resourceXml("res/values/${typeName}s.xml", copy = false).use { target ->
                        missing.forEach { element ->
                            target.root.appendChild(element.tag) {
                                element.attributeNames.forEach { setAttribute(it, element.attribute(it)!!) }
                                text = element.text
                            }
                        }
                    }
                }
        }
    }
}
