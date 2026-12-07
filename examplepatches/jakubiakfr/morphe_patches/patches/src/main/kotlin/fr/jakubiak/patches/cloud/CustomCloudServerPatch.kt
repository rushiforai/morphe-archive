package fr.jakubiak.patches.cloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import fr.jakubiak.patches.shared.Constants.COMPATIBILITY_REMARKABLE
import fr.jakubiak.patches.shared.QtOpenUrlFingerprint
import fr.jakubiak.patches.shared.child
import fr.jakubiak.patches.shared.editQml
import fr.jakubiak.patches.shared.qmlResourcesPatch
import fr.jakubiak.patches.shared.replaceOnce

private const val EXTENSION = "Lfr/jakubiak/extension/cloud/CloudRedirect;"
private const val SETTINGS_ACTIVITY = "fr.jakubiak.extension.cloud.CloudSettingsActivity"
private const val SETTINGS_URL = "rmcloud://settings"
private const val OPEN_SETTINGS = "Qt.openUrlExternally(\"$SETTINGS_URL\")"
private const val LIBRARY_DIRECTORY = "lib/arm64-v8a"
private val NATIVE_LIBRARIES = listOf("librmcloud.so", "libshadowhook.so", "libshadowhook_nothing.so")

private object NativeLibraries

private val customCloudServerResourcesPatch = patch {
    dependsOn(qmlResourcesPatch)

    execute {
        // The libraries that redirect the traffic.
        NATIVE_LIBRARIES.forEach { name ->
            val stream = NativeLibraries::class.java.getResourceAsStream("/rmcloud/arm64-v8a/$name")
                ?: throw PatchException("$name is missing from the patches file")
            val target = resourceFile("$LIBRARY_DIRECTORY/$name")
            target.parentFile.mkdirs()
            stream.use { input -> target.outputStream().use { input.copyTo(it) } }
        }

        // Entry points to the settings in the app's own UI: below the login button and in Settings.
        editQml("id: deviceNotConnected") { source ->
            val version = "linkText: Values.isMobile ? qsTr(\"Version %1 (%2)\").arg(appVersion).arg(appBuild) : \"\""
            source
                .replaceOnce(
                    version,
                    "linkText: \"Cloud server \\u00b7 \" + qsTr(\"Version %1 (%2)\").arg(appVersion).arg(appBuild)\n" +
                        "onLinkClicked: $OPEN_SETTINGS",
                )
                .replaceOnce("linkActive: false", "")
        }
        editQml("actions.openSupportPageAction.trigger()") { source ->
            // Anchored without "onClicked: ", because the theme patch respaces this source.
            val checkSync = "actions.checkSyncAction.trigger()"
            source.replaceOnce(
                checkSync,
                "$checkSync\n}\nArkControls.CellItem {\ntext: \"Cloud server\"\nonClicked: $OPEN_SETTINGS",
            )
        }
    }
}

private val customCloudServerManifestPatch = patch {
    execute {
        // Static launcher shortcut, usable even if the app's UI cannot be reached.
        val shortcuts = resourceFile("res/xml/rmcloud_shortcuts.xml")
        shortcuts.parentFile.mkdirs()
        shortcuts.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
                <shortcut android:shortcutId="rmcloud_settings" android:shortcutShortLabel="@string/rmcloud_settings">
                    <intent android:action="android.intent.action.VIEW" android:data="$SETTINGS_URL"
                        android:targetPackage="com.remarkable.mobile" android:targetClass="$SETTINGS_ACTIVITY"/>
                </shortcut>
            </shortcuts>
            """.trimIndent(),
        )

        resourceXml("res/values/strings.xml").use { strings ->
            strings.root.child("string", "name" to "rmcloud_settings").text = "Cloud server"
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").single()
            // The patcher stores added libraries compressed, which Android only accepts when it
            // extracts native libraries at install time.
            application.setAttribute("android:extractNativeLibs", "true")
            // Exported because Android only delivers the app's own implicit VIEW intent to
            // exported activities. It is not browsable, so web pages cannot open it.
            val activity = application.child(
                "activity",
                "android:name" to SETTINGS_ACTIVITY,
                "android:exported" to "true",
                "android:label" to "@string/rmcloud_settings",
                "android:theme" to "@android:style/Theme.DeviceDefault.Light",
            )
            val filter = activity.child("intent-filter")
            filter.child("action", "android:name" to "android.intent.action.VIEW")
            filter.child("category", "android:name" to "android.intent.category.DEFAULT")
            filter.child("data", "android:scheme" to "rmcloud", "android:host" to "settings")

            val main = application.children("activity")
                .singleOrNull { it.attribute("android:name") == "com.remarkable.mobile.MainActivity" }
                ?: throw PatchException("MainActivity not found in the manifest")
            main.child(
                "meta-data",
                "android:name" to "android.app.shortcuts",
                "android:resource" to "@xml/rmcloud_shortcuts",
            )
        }
    }
}

@Suppress("unused")
val customCloudServerPatch = patch(
    name = "Custom cloud server",
    description = "Adds a Cloud server screen to connect the app to a self-hosted server such as rmfakecloud.",
) {
    compatibleWith(COMPATIBILITY_REMARKABLE)

    dependsOn(customCloudServerResourcesPatch, customCloudServerManifestPatch)

    extendWith("extensions/cloud.mpe")

    execute {
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION->init(Landroid/content/Context;)V",
        )
        // Opens the pairing page of the custom server when the user presses "Log in".
        QtOpenUrlFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION->rewriteBrowserUrl(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )
    }
}
