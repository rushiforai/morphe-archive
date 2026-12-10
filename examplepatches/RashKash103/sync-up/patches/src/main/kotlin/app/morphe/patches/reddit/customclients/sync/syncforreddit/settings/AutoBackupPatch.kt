package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags

private val PUBLIC_STATIC = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)

private const val AUTO_BACKUP =
    "Lapp/morphe/extension/syncforreddit/settings/AutoBackup;"

private const val AT_APP_OPEN_METHOD = "atAppOpen(Landroid/app/Activity;)V"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"

/** Every screen of the settings is one of these, and this is where its rows come to exist. */
private const val SETTINGS_SCREEN = "Lpa/d;"

/** The screen the app settles on, which is where a backup is thought about. */
private const val MAIN_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/MainActivity;"

/** Sync's own backup folder, all of it public and static. */
private const val BACKUP_FOLDER = "Lh8/a;"

/** Sync's own Backup screen, which holds the rule saying what a backup may carry. */
private const val BACKUP_SCREEN = "Lpa/q;"

/** Sync's settings store, which is the one every settings screen is pointed at. */
private const val SETTINGS_STORE = "Lt7/z;"

/**
 * Writes Sync's own backup into Sync's own backup folder without being asked each time.
 *
 * <p><b>Nothing here writes a backup.</b> The app already owns every part of one: the folder a
 * reader chose through the system picker, the permission on it that outlives a restart, the file
 * name with the date in it, the rule saying which settings may be carried, and the JSON that its
 * own <i>Restore from backup</i> reads. The one thing it has never had is anything to press the
 * button, so that is all this adds — the file is indistinguishable from the one <i>Backup now</i>
 * writes, and it is listed beside the rest when a backup is restored.
 *
 * <p><b>And where the folder goes is not this bundle's business.</b> A reader who picked a
 * folder their cloud app keeps in step has a backup that leaves the device; a reader who picked
 * an ordinary folder has one that does not. Neither needs an account here, a key here, or
 * anything registered anywhere.
 *
 * <p><b>The four things it calls are checked before anything calls them.</b> Each is public and
 * static in the app, and a call written against one that was not would fail on a device with
 * nothing said at patch time — so the access flags are read here and a patch failure is what
 * comes of being wrong.
 */
@Suppress("unused")
val autoBackupPatch = bytecodePatch(
    name = "Back up settings automatically",
    description = "Writes Sync's own settings backup into the folder you chose under " +
        "Settings, Backup, without being asked each time. Adds the rows to that screen.",
    default = true,
) {
    category("8. Advanced")

    dependsOn(sharedExtensionPatch, autoBackupSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$AUTO_BACKUP->$AT_APP_OPEN_METHOD",
            "$AUTO_BACKUP->$SETTLE_METHOD",
        )

        // What the extension calls into the app, each of which has to be reachable from the
        // package our own classes sit in. A `private static` would compile, assemble, apply and
        // then throw `IllegalAccessError` the first time a backup was due.
        val aString = listOf("Ljava/lang/String;")
        listOf(
            // The folder, the file in it, and whether one has been chosen at all.
            Fingerprint(
                definingClass = BACKUP_FOLDER,
                name = "a",
                parameters = emptyList(),
                returnType = "Landroid/net/Uri;",
                accessFlags = PUBLIC_STATIC,
            ),
            Fingerprint(
                definingClass = BACKUP_FOLDER,
                name = "b",
                parameters = aString,
                returnType = "Landroidx/documentfile/provider/DocumentFile;",
                accessFlags = PUBLIC_STATIC,
            ),
            Fingerprint(
                definingClass = BACKUP_FOLDER,
                name = "c",
                parameters = emptyList(),
                returnType = "Z",
                accessFlags = PUBLIC_STATIC,
            ),
            // The rule saying what a backup may carry.
            Fingerprint(
                definingClass = BACKUP_SCREEN,
                name = "j4",
                parameters = aString,
                returnType = "Z",
                accessFlags = PUBLIC_STATIC,
            ),
            // The settings of whichever account is signed in.
            Fingerprint(
                definingClass = SETTINGS_STORE,
                name = "g",
                parameters = aString,
                returnType = "Landroid/content/SharedPreferences;",
                accessFlags = PUBLIC_STATIC,
            ),
        ).forEach { it.method }

        Fingerprint(
            definingClass = AUTO_BACKUP,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // Whether one is due. File work on a background thread and nothing else: this activity
        // is built again by a fold and again by an account change, so nothing may be shown here.
        Fingerprint(
            definingClass = MAIN_ACTIVITY,
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstructions(
            0,
            "invoke-static { p0 }, $AUTO_BACKUP->$AT_APP_OPEN_METHOD",
        )

        // Sync's settings screens are its own fragments, so the row is worded as a screen
        // finishes loading them. A screen that does not hold it is left alone.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $AUTO_BACKUP->$SETTLE_METHOD",
            )
        }
    }
}
