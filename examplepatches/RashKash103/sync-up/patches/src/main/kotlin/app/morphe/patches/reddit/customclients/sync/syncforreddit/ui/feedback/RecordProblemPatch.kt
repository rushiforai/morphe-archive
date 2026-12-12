package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.feedback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.help.helpPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.settingsSearchPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val RECORD = "Lapp/morphe/extension/syncforreddit/ui/feedback/record/"

private const val RECORDING = "${RECORD}Recording;"

private const val SCREEN = "${RECORD}RecordScreen;"

private const val SERVICE = "${RECORD}RecordingService;"

private const val ON_SCREEN = "${RECORD}OnScreen;"

private const val SERVICE_CLASS =
    "app.morphe.extension.syncforreddit.ui.feedback.record.RecordingService"

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"
private const val HEADER = "$PREFERENCES.HeaderPreference"

/** The screen's id, which no screen of Sync's own uses, and which the extension answers to. */
private const val SCREEN_ID = "8300"

internal const val SCREEN_REFERENCE = "SYNC_UP_RECORD"

private const val SCREEN_XML = "cat_sync_up_record"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * The screen, the way in, the notification's icon, and the service, written into the app.
 *
 * <p>Has no name, and so is not offered on its own: it is part of `Report a Sync problem`.
 */
internal val recordProblemResourcesPatch = resourcePatch(
    description = "Adds the screen that records a problem, and the service that records it.",
) {
    dependsOn(settingsSearchPatch)

    execute {

        GatheredSettings.page(
            "Record a problem",
            "Record what happens, to send with a report",
            "outline_videocam_24",
            reference = SCREEN_REFERENCE,
            files = listOf("res/xml/$SCREEN_XML.xml"),
        )
        GatheredSettings.searchOn(
            SCREEN_XML,
            "Record a problem",
            "outline_videocam_24",
            reference = SCREEN_REFERENCE,
        )
        // Rows that are pressed where they stand, not settings to find again somewhere else.
        GatheredSettings.notGathered(
            "sync_up_record_start", "sync_up_record_now", "sync_up_record_last",
            "sync_up_record_animations", "sync_up_record_taps", "sync_up_record_about",
            "sync_up_record_help",
        )

        // A filled dot, for the status bar while a recording runs. White on nothing, which is
        // what a notification icon has to be; the app's own icons follow the theme and the
        // status bar cannot resolve one.
        get("res/drawable/sync_up_recording.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<vector xmlns:android=\"$ANDROID_NAMESPACE\"\n" +
                    "    android:width=\"24dp\"\n" +
                    "    android:height=\"24dp\"\n" +
                    "    android:viewportWidth=\"24\"\n" +
                    "    android:viewportHeight=\"24\">\n" +
                    "    <path\n" +
                    "        android:fillColor=\"#FFFFFFFF\"\n" +
                    "        android:pathData=\"M12,4a8,8 0,1 0,0.001 0z\" />\n" +
                    "</vector>\n",
        )

        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val id = document.createElement("integer")
            id.setAttribute("name", SCREEN_REFERENCE)
            id.appendChild(document.createTextNode(SCREEN_ID))
            resources.appendChild(id)
        }

        get("res/xml/$SCREEN_XML.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<PreferenceScreen xmlns:android=\"$ANDROID_NAMESPACE\"\n" +
                    "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                    "    <$HEADER app:title=\"Record a problem\" />\n" +
                    "</PreferenceScreen>\n",
        )

        document("res/xml/$SCREEN_XML.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as Element

            fun category(title: String): Element {
                val category = document.createElement("PreferenceCategory")
                val heading = document.createElement(CATEGORY)
                heading.setAttribute("app:categoryTitle", title)
                category.appendChild(heading)
                screen.appendChild(category)
                return category
            }

            fun Element.row(tag: String, vararg attributes: Pair<String, String>) {
                val row = document.createElement(tag)
                attributes.forEach { (name, value) -> row.setAttribute(name, value) }
                appendChild(row)
            }

            category("Record").apply {
                row(
                    ROW,
                    "android:key" to "sync_up_record_start",
                    "android:title" to "Start recording",
                    "android:summary" to "Records what Sync does while you make the problem " +
                            "happen. Stop it here or from the notification.",
                )
                row(
                    ROW,
                    "android:key" to "sync_up_record_now",
                    "android:title" to "Save what just happened",
                    "android:summary" to "Saves what Sync logged over the last few minutes, " +
                            "without recording again.",
                )
                // Hidden until there is one, and shown again for as long as it is kept.
                row(
                    ROW,
                    "android:key" to "sync_up_record_last",
                    "android:title" to "The last recording",
                    "android:summary" to "Share it, save it, report with it, or throw it away.",
                    "app:isPreferenceVisible" to "false",
                )
            }

            category("What to include").apply {
                row(
                    CHECK_BOX,
                    "android:key" to "sync_up_record_screen",
                    "android:title" to "Record the screen",
                    "android:summary" to "Keeps the last minute or so, whatever it runs for. The " +
                            "whole screen is recorded, so close anything private first. " +
                            "Android asks first, and shows that it is recording.",
                    "android:defaultValue" to "false",
                )
                row(
                    CHECK_BOX,
                    "android:key" to "sync_up_record_settings",
                    "android:title" to "Include my settings",
                    "android:summary" to "Without keys, addresses, or anything about other " +
                            "people, such as tags and filters, which are only counted.",
                    "android:defaultValue" to "true",
                )
            }

            category("Glitches too quick to see").apply {
                row(
                    ROW,
                    "android:key" to "sync_up_record_animations",
                    "android:title" to "Slow down animations",
                    "android:summary" to "Opens Developer options. Set Animator duration " +
                            "scale to 5x or 10x so a quick glitch can be seen and recorded.",
                )
                row(
                    ROW,
                    "android:key" to "sync_up_record_taps",
                    "android:title" to "Show taps",
                    "android:summary" to "Opens Developer options. Turn on Show taps so a " +
                            "recording shows where you touched.",
                )
            }

            category("What a recording holds").apply {
                row(
                    ROW,
                    "android:key" to "sync_up_record_help",
                    "android:title" to "How recording works",
                    "android:summary" to "What is recorded, what is taken out, and how to " +
                            "send it",
                )
                row(
                    ROW,
                    "android:key" to "sync_up_record_about",
                    "android:summary" to "What Sync and these patches logged while recording, " +
                            "which includes the addresses of what you opened. Your account " +
                            "names, keys, passwords, certificates, and the addresses of servers " +
                            "you run are taken out first, and nothing leaves your phone until " +
                            "you choose to share it.",
                    "android:selectable" to "false",
                )
            }
        }

        // The service that keeps a recording going and records the screen. A foreground
        // service of the media projection type is the only thing Android lets record a screen.
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element

            val permissions = document.getElementsByTagName("uses-permission")
            val declared = (0 until permissions.length)
                .map { (permissions.item(it) as Element).getAttribute("android:name") }
                .toSet()
            listOf(
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION",
            ).filterNot { it in declared }.forEach { name ->
                val permission = document.createElement("uses-permission")
                permission.setAttribute("android:name", name)
                manifest.insertBefore(permission, application)
            }

            val service = document.createElement("service")
            service.setAttribute("android:name", SERVICE_CLASS)
            service.setAttribute("android:exported", "false")
            service.setAttribute("android:foregroundServiceType", "mediaProjection")
            application.appendChild(service)
        }
    }
}

/**
 * Sync's own logging, which its build emptied: the two methods that write a message are a bare
 * `return-void`. Found by what calls them rather than by name — the class's one-argument
 * methods each hand the tag `reddit_sync` to one of them.
 */
private val syncLoggingFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("reddit_sync"),
    custom = { _, classDef ->
        classDef.methods.count { method ->
            method.parameterTypes.map { it.toString() } ==
                    listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                    method.returnType == "V" &&
                    method.implementation?.instructions?.count() == 1
        } >= 2
    },
)

/**
 * Records a problem: what the app logs while the reader makes it happen, and the screen if
 * they ask, cleaned of anything private and offered for a report.
 *
 * <p>Has no name, and so is not offered on its own: it is part of `Report a Sync problem`.
 */
internal val recordProblemPatch = bytecodePatch(
    description = "Records what the app logs, and the screen, while a problem is made to happen.",
) {
    dependsOn(sharedExtensionPatch, recordProblemResourcesPatch, helpPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$RECORDING->atStart(Landroid/content/Context;)V",
            "$RECORDING->whatCameBack(IILandroid/content/Intent;)V",
            "$RECORDING->syncSays(Ljava/lang/String;Ljava/lang/String;)V",
            "$RECORDING->syncFailed(Ljava/lang/Throwable;)V",
            "$ON_SCREEN->watch(Landroid/view/View;)V",
            "$SCREEN->screenFor(I)Lpa/d;",
            "$SCREEN->titleFor(I)Ljava/lang/String;",
        )

        // Built by the system and by the settings by name, so each has to be public with a
        // public no-argument constructor, and neither fails until a device says so.
        listOf(SERVICE, SCREEN).forEach { type ->
            val built = classDefByOrNull(type) ?: throw PatchException("$type is not in the app")
            if (built.accessFlags and AccessFlags.PUBLIC.value == 0) {
                throw PatchException("$type is not public, so it cannot be built")
            }
            built.methods.firstOrNull { method ->
                method.name == "<init>" && method.parameters.isEmpty() &&
                        method.accessFlags and AccessFlags.PUBLIC.value != 0
            } ?: throw PatchException("$type has no public no-argument constructor")
        }

        answerTheScreenLookupWith(SCREEN)

        // Watches which screen is in front from the start, and picks up a recording the app
        // did not live to finish.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $RECORDING->atStart(Landroid/content/Context;)V",
        )

        // Every one of Sync's sheets, which are windows of their own that no activity's watching
        // reaches: the account switcher is one, and it lists every account's name.
        Fingerprint(
            definingClass = "Ls9/f;",
            name = "o2",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static { p1 }, $ON_SCREEN->watch(Landroid/view/View;)V",
        )

        // Android's answer to being asked to record the screen arrives here, like the picker's.
        Fingerprint(
            definingClass = "Landroidx/activity/ComponentActivity;",
            name = "onActivityResult",
            parameters = listOf("I", "I", "Landroid/content/Intent;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static { p1, p2, p3 }, " +
                    "$RECORDING->whatCameBack(IILandroid/content/Intent;)V",
        )

        // Sync's own logging, handed back to the log while a recording runs. Each of the two
        // emptied methods takes the tag and the message, and nothing else is in them.
        val logging = mutableClassDefBy(syncLoggingFingerprint.originalClassDef.type)
        var handedBack = 0
        logging.methods.filter { method ->
            method.parameterTypes.map { it.toString() } ==
                    listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                    method.returnType == "V" &&
                    method.implementation?.instructions?.count() == 1
        }.forEach { method ->
            method.addInstruction(
                0,
                "invoke-static { p0, p1 }, " +
                        "$RECORDING->syncSays(Ljava/lang/String;Ljava/lang/String;)V",
            )
            handedBack++
        }
        if (handedBack == 0) {
            throw PatchException("Sync's logging has no emptied methods to hand back")
        }

        // And what it hands its crash reporting, which is the one record of a caught failure.
        logging.methods.filter { method ->
            method.parameterTypes.map { it.toString() } ==
                    listOf("Ljava/lang/Exception;", "Z") && method.returnType == "V"
        }.forEach { method ->
            method.addInstruction(
                0,
                "invoke-static { p0 }, $RECORDING->syncFailed(Ljava/lang/Throwable;)V",
            )
        }
    }
}
