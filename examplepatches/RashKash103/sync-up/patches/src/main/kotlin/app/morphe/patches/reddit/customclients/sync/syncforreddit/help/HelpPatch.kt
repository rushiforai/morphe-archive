package app.morphe.patches.reddit.customclients.sync.syncforreddit.help

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val HELP = "Lapp/morphe/extension/syncforreddit/help/Help;"

/** Where the pages go in the app, which the extension reads them back from. */
private const val FOLDER = "assets/sync_up_help"

/** Reads one of the files the build carried into the bundle. */
private fun bundled(name: String): String =
    object {}.javaClass.classLoader.getResourceAsStream("help/$name")
        ?.use { it.readBytes().toString(Charsets.UTF_8) }
        ?: throw PatchException("The bundle carries no help/$name. Was it built from the repository?")

/**
 * Writes the repository's own help pages, `docs/help/`, into the app's assets.
 *
 * <p><b>The file is the page.</b> The build copies each Markdown file into the bundle unchanged,
 * so what Sync shows is exactly what GitHub shows for the version the bundle was built from.
 * There is nothing to keep in step, and nothing is fetched while the app runs.
 */
private val helpPagesPatch = resourcePatch(
    description = "Writes the help pages into the app.",
) {
    execute {
        bundled("index.txt").lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach {
            get("$FOLDER/$it").apply { parentFile.mkdirs() }.writeText(bundled(it))
        }
    }
}

/**
 * Shows the repository's help pages inside Sync. Machinery with no name, so it is not offered on
 * its own: anything with a help row depends on it and calls `Help.show`.
 */
val helpPatch = bytecodePatch(
    description = "Shows the help pages inside Sync.",
) {
    dependsOn(sharedExtensionPatch, helpPagesPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // Sync's own accent, which the window is drawn in. Reached from the extension's
        // package, so it has to be public; a build where it moved fails here, not on a device.
        Fingerprint(
            definingClass = "Lgb/i;",
            name = "q",
            parameters = emptyList(),
            returnType = "I",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        ).method

        Fingerprint(definingClass = HELP, name = "isPatchIncluded").method.returnEarly(true)
        Fingerprint(definingClass = HELP, name = "version").method
            .returnEarly(bundled("version.txt").trim())
    }
}
