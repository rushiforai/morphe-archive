package app.morphe.patches.yahoofantasy.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/GameReminderPatch;"
private const val RECEIVER_CLASS = "app.morphe.extension.yahoofantasy.patches.GameReminderReceiver"

internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/yahoo/mobile/client/android/fantasyfootball/YahooFantasyApp;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** The players of a fantasy team. */
internal object TeamPlayersFingerprint : Fingerprint(
    definingClass = "Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/Team;",
    name = "getPlayers",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)

private val gameReminderManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            // Exact alarms, so the reminder is not late. USE_EXACT_ALARM is granted with the app
            // on Android 13 and newer, SCHEDULE_EXACT_ALARM on Android 12.
            val permissions = document.getElementsByTagName("uses-permission")
            val existing = (0 until permissions.length).map {
                (permissions.item(it) as Element).getAttribute("android:name")
            }
            mapOf(
                "android.permission.RECEIVE_BOOT_COMPLETED" to null,
                "android.permission.USE_EXACT_ALARM" to null,
                "android.permission.SCHEDULE_EXACT_ALARM" to "32",
            ).filterKeys { it !in existing }.forEach { (name, maxSdk) ->
                manifest.insertBefore(document.createElement("uses-permission").apply {
                    setAttribute("android:name", name)
                    if (maxSdk != null) setAttribute("android:maxSdkVersion", maxSdk)
                }, document.getElementsByTagName("application").item(0))
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("receiver").apply {
                setAttribute("android:name", RECEIVER_CLASS)
                setAttribute("android:exported", "false")
                // Alarms are cleared when the phone restarts and when the app is updated.
                appendChild(document.createElement("intent-filter").apply {
                    listOf(
                        "android.intent.action.BOOT_COMPLETED",
                        "android.intent.action.MY_PACKAGE_REPLACED",
                    ).forEach { action ->
                        appendChild(document.createElement("action").apply {
                            setAttribute("android:name", action)
                        })
                    }
                })
            })
        }
    }
}

@Suppress("unused")
val gameReminderPatch = bytecodePatch(
    name = "Game start reminder",
    description = "Adds a notification 30 minutes before the first game of the day that your players " +
        "play in, if you have not opened one of your teams yet that day. Game times come from ESPN's public " +
        "scoreboard, which is sent only the sport and the date.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch, gameReminderManifestPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onAppCreate(Landroid/app/Application;)V"
        )

        // The method has a single register, which the list overwrites before the return, so the
        // team is passed at the start and the extension reads its roster.
        TeamPlayersFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->onTeamPlayers(Ljava/lang/Object;)V"
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
