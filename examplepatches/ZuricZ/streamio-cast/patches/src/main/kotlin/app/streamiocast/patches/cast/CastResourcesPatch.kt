package app.streamiocast.patches.cast

import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.resource.ResourceType

private const val NS_ANDROID = "android"

/** The app's Application class from the manifest, as a dex type, or null. Read by [castPatch]. */
internal var applicationClassType: String? = null

/**
 * Manifest entries and library resources for the Cast extension.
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
                setAttribute("$NS_ANDROID:name", EXTENSION_CAST_ACTIVITY_NAME)
                setAttribute("$NS_ANDROID:exported", "false")
                setAttribute("$NS_ANDROID:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                setAttribute("$NS_ANDROID:label", "Cast")
                setAttribute("$NS_ANDROID:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden")
            }

            // Read by CastContext to create the CastOptions.
            application.appendChild("meta-data") {
                setAttribute("$NS_ANDROID:name", "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME")
                setAttribute("$NS_ANDROID:value", EXTENSION_CAST_OPTIONS_PROVIDER_NAME)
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
            if ("android.permission.ACCESS_NETWORK_STATE" !in permissions) {
                manifest.root.insertChild(application.index, "uses-permission") {
                    setAttribute("$NS_ANDROID:name", "android.permission.ACCESS_NETWORK_STATE")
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

        // The cast icon for the button in Stremio's control bar (Material "cast", 24 dp). Stremio's
        // icon button tints it like its other icons.
        if (!hasResourceId(ResourceType.DRAWABLE, "streamiocast_cast")) {
            resourceFile("res/drawable/streamiocast_cast.xml", false).apply { parentFile.mkdirs() }.writeText(
                """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp" android:height="24dp"
                    android:viewportWidth="24" android:viewportHeight="24">
                    <path android:fillColor="#FFFFFFFF"
                        android:pathData="M21,3L3,3c-1.1,0 -2,0.9 -2,2v3h2L3,5h18v14h-7v2h7c1.1,0 2,-0.9 2,-2L23,5c0,-1.1 -0.9,-2 -2,-2zM1,18v3h3c0,-1.66 -1.34,-3 -3,-3zM1,14v2c2.76,0 5,2.24 5,5h2c0,-3.87 -3.13,-7 -7,-7zM1,10v2c4.97,0 9,4.03 9,9h2c0,-6.08 -4.93,-11 -11,-11z" />
                </vector>
                """.trimIndent() + "\n",
            )
        }

        // Device icon in the "Cast to" list (a TV, as in the standard Cast dialog).
        if (!hasResourceId(ResourceType.DRAWABLE, "streamiocast_tv")) {
            resourceFile("res/drawable/streamiocast_tv.xml", false).apply { parentFile.mkdirs() }.writeText(
                """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp" android:height="24dp"
                    android:viewportWidth="24" android:viewportHeight="24">
                    <path android:fillColor="#FFFFFFFF"
                        android:pathData="M21,3L3,3c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h5v2h8v-2h5c1.1,0 1.99,-0.9 1.99,-2L23,5c0,-1.1 -0.9,-2 -2,-2zM21,17L3,17L3,5h18v12z" />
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
