package fr.jakubiak.patches.scan

import app.morphe.patcher.patch.patch
import fr.jakubiak.patches.shared.Constants.COMPATIBILITY_REMARKABLE
import fr.jakubiak.patches.shared.editQml
import fr.jakubiak.patches.shared.qmlResourcesPatch
import fr.jakubiak.patches.shared.replaceOnce

private const val IMPORTED = "function onEntryImported(visibleName, id) {"
private const val LIBRARY_CONNECTIONS = "Connections {\n        target: Library\n"

/** Notes the open folder when a scan arrives from the scanner activity. */
private val REMEMBER_SCAN = listOf(
    "property string scanName",
    "property string scanFolder",
    "Connections {",
    "target: PlatformHelpers",
    "function onDocumentAccepted(url, name, parent, scanned) {",
    "if (scanned && rootPage.visible) {",
    "scanName = collectionId ? name : \"\"",
    "scanFolder = collectionId",
    "}",
    "}",
    "}",
).joinToString("\n")

private val MOVE_SCAN = listOf(
    "if (scanName && visibleName === scanName) {",
    "scanName = \"\"",
    "LibraryController.moveEntries([id], scanFolder)",
    "}",
).joinToString("\n")

@Suppress("unused")
val scanIntoCurrentFolderPatch = patch(
    name = "Scan into current folder",
    description = "Saves scanned documents in the open folder instead of the top level of My files.",
) {
    compatibleWith(COMPATIBILITY_REMARKABLE)

    dependsOn(qmlResourcesPatch)

    execute {
        // The app's native code imports every scan with an empty parent folder, and the import
        // cannot be given one from here. The folder page moves the new document once it exists.
        editQml(IMPORTED) { source ->
            source.replaceOnce(LIBRARY_CONNECTIONS, "$REMEMBER_SCAN\n$LIBRARY_CONNECTIONS")
                .replaceOnce(IMPORTED, "$IMPORTED\n$MOVE_SCAN")
        }
    }
}
