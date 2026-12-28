package app.pebblepatches.patches.pdgalive

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.pebblepatches.patches.shared.Constants.COMPATIBILITY_PDGA_LIVE

private const val EXTENSION_PACKAGE = "app.pebblepatches.extension.pdgalive"
private const val BRIDGE_SCRIPT = "pebble-bridge.js"

private const val PEBBLEKIT_SEND_DATA = "io.rebble.pebblekit2.SEND_DATA_TO_WATCH"
private const val PEBBLEKIT_RECEIVE_DATA = "io.rebble.pebblekit2.RECEIVE_DATA_FROM_WATCH"

@Suppress("unused")
val pebbleSupportPatch = patch(
    name = "Pebble support",
    description = "Adds scoring on Pebble smartwatches. Requires the PDGA Live Pebble watchapp and the " +
            "Pebble phone app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PDGA_LIVE)

    extendWith("extensions/pdga-live.mpe")

    val openWatchappOnRoundStart by booleanOption(
        key = "openWatchappOnRoundStart",
        default = true,
        title = "Open watchapp when a round starts",
        description = "Opens the PDGA Live watchapp on the Pebble when a scorecard is opened on the phone, " +
                "and closes it when the scorecard is submitted.",
    )

    execute {
        // PDGA Live is a web app in a Capacitor shell. Capacitor loads the plugins in this list by name.
        resourceFile("assets/capacitor.plugins.json").let { file ->
            val plugins = file.readText().trimEnd()
            if (!plugins.endsWith("]")) throw PatchException("Unexpected Capacitor plugin list")
            file.writeText(
                plugins.dropLast(1).trimEnd() +
                        """,{"pkg":"pebble-patches","classpath":"$EXTENSION_PACKAGE.PebblePatchesPlugin"}]""",
            )
        }

        resourceFile("assets/public/index.html").let { file ->
            val html = file.readText()
            if (!html.contains("</head>")) throw PatchException("Unexpected index.html")
            file.writeText(html.replaceFirst("</head>", """<script defer src="/$BRIDGE_SCRIPT"></script></head>"""))
        }
        val script = object {}.javaClass.getResource("/pdgalive/$BRIDGE_SCRIPT")
            ?: throw PatchException("$BRIDGE_SCRIPT is missing from the patches file")
        resourceFile("assets/public").resolve(BRIDGE_SCRIPT).writeBytes(script.readBytes())

        if (openWatchappOnRoundStart == false) {
            IsAutoOpenEnabledFingerprint.method.returnEarly(false)
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Android 11+ hides the Pebble app's PebbleKit service unless it's declared.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            queries.appendChild("intent") {
                appendChild("action") { setAttribute("android:name", PEBBLEKIT_SEND_DATA) }
            }

            for (permission in listOf("FOREGROUND_SERVICE", "FOREGROUND_SERVICE_SPECIAL_USE")) {
                manifest.root.appendChild("uses-permission") {
                    setAttribute("android:name", "android.permission.$permission")
                }
            }

            val application = manifest.elements("application").first()
            // The Pebble app binds this service to deliver messages from the watchapp.
            application.appendChild("service") {
                setAttribute("android:name", "$EXTENSION_PACKAGE.PdgaPebbleListenerService")
                setAttribute("android:exported", "true")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", PEBBLEKIT_RECEIVE_DATA) }
                }
            }
            application.appendChild("service") {
                setAttribute("android:name", "$EXTENSION_PACKAGE.RoundService")
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "specialUse")
                appendChild("property") {
                    setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                    setAttribute("android:value", "Keeps a smartwatch connected while scoring a round")
                }
            }
        }
    }
}
