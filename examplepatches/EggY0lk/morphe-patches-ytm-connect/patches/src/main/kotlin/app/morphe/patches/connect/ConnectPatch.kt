package app.morphe.patches.connect

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.connect.fingerprints.MusicActivityOnCreateFingerprint
import app.morphe.patches.connect.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC

private const val CONNECT_ACTIVITY = "app.morphe.ytmconnect.extension.connect.ConnectActivity"
private const val CONNECT_FOREGROUND_SERVICE = "app.morphe.ytmconnect.extension.connect.ConnectForegroundService"

/** Connect resources injected into YouTube Music: permissions and the ConnectActivity manifest entry. */
private val connectResources = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val perms = setOf(
                "android.permission.INTERNET",
                "android.permission.ACCESS_WIFI_STATE",
                "android.permission.CHANGE_WIFI_MULTICAST_STATE",
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.ACCESS_NETWORK_STATE",
                "android.permission.WAKE_LOCK"
            )
            val existing = manifest.elements("uses-permission")
                    .associateBy { it.attribute("android:name") ?: "" }
            perms.forEach { name ->
                if (!existing.containsKey(name)) {
                    manifest.root.appendChild("uses-permission") {
                        setAttribute("android:name", name)
                    }
                }
            }

            val application = manifest.elements("application").firstOrNull()
                    ?: manifest.root.appendChild("application")
            val existingActivities = application.elements("activity")
                    .associateBy { it.attribute("android:name") ?: "" }
            if (!existingActivities.containsKey(CONNECT_ACTIVITY)) {
                application.appendChild("activity") {
                    setAttribute("android:name", CONNECT_ACTIVITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:label", "YT Music Connect")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Dialog.NoActionBar")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", "android.intent.action.MAIN")
                        }
                    }
                }
            }

            val existingServices = application.elements("service")
                    .associateBy { it.attribute("android:name") ?: "" }
            if (!existingServices.containsKey(CONNECT_FOREGROUND_SERVICE)) {
                application.appendChild("service") {
                    setAttribute("android:name", CONNECT_FOREGROUND_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "specialUse")
                }
            }
        }
    }
}

/** Hook both MediaSession factories (class names are specific to YT Music 9.35.54). */
val ezTokenPatch = patch {
    dependsOn(connectResources)
    execute {
        listOf("Lez;", "Lfc;").forEach { type ->
            app.morphe.patcher.Fingerprint(
                definingClass = type,
                name = "g",
                returnType = "Landroid/media/session/MediaSession;",
                parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
            ).method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, Lapp/morphe/ytmconnect/extension/connect/ConnectActivity;->registerEzInstance(Ljava/lang/Object;)V",
            )
        }
    }
}

/** YouTube Music Connect: discover Pear Desktop players on the LAN and remote-control playback. */
val youTubeMusicConnectPatch = patch(
    name = "YouTube Music Connect",
    description = "Discover Pear Desktop players on the LAN and remote-control playback, queue and volume. " +
            "Requires the API Server plugin in Pear Desktop. by EggY0lk",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        connectResources,
        ezTokenPatch,
    )

    extendWith("extensions/extension.mpe")

    execute {
        // Hook ConnectActivity.install into YouTube Music's MusicActivity.onCreate so discovery starts.
        MusicActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, Lapp/morphe/ytmconnect/extension/connect/ConnectActivity;->install(Landroid/app/Activity;)V",
        )
    }
}
