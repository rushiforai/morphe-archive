package fr.jakubiak.patches.picture

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import fr.jakubiak.patches.shared.Constants.COMPATIBILITY_REMARKABLE
import fr.jakubiak.patches.shared.child
import fr.jakubiak.patches.shared.editQml
import fr.jakubiak.patches.shared.qmlResourcesPatch
import fr.jakubiak.patches.shared.replaceOnce

private const val ACTIVITY = "fr.jakubiak.extension.picture.PictureActivity"

private const val TOOLBAR_MODEL = "property var model: ["
private const val TOOLBAR_SIGNAL = "signal requestExitTextMode"
private const val EXIT_TEXT_MODE = "onRequestExitTextMode: {"
private const val INACTIVE_WARNING = "InactiveWarningMobile {"

private val TOOLBAR_BUTTON = listOf(
    "{",
    "icon: \"qrc:/ark/icons/cards_three_image\",",
    "type: button,",
    "onClicked: () => {",
    "requestPicture()",
    "}",
    "},",
).joinToString("\n")

/**
 * Opens the picture activity and, once the app is back, inserts the files it left behind one after
 * another. They are numbered, and the first one that cannot be loaded ends the list, so a cancelled
 * request inserts nothing. Each insert runs in the background: the next one waits for it and moves
 * the cursor behind the new picture if the app did not.
 */
private val INSERT_PICTURES = """
    property bool picturePending
    property QtObject pictureTarget
    property int pictureCount
    property int pictureCursor
    property int pictureLength
    function pictureFile() {
    return Core.StandardPaths.writableLocation(Core.StandardPaths.CacheLocation) + "/fr_picture_" + pictureCount + ".jpg"
    }
    function loadPicture() {
    pictureProbe.source = ""
    pictureProbe.source = pictureFile()
    }
    Connections {
    target: Qt.application
    function onStateChanged() {
    if (picturePending && Qt.application.state === Qt.ApplicationActive) {
    picturePending = false
    pictureCount = 0
    loadPicture()
    }
    }
    }
    Image {
    id: pictureProbe
    visible: false
    cache: false
    onStatusChanged: {
    const controller = documentView.sceneController
    if (status !== Image.Ready || document !== pictureTarget || !controller) return
    pictureCursor = controller.textCursorIndex
    pictureLength = controller.rootDocumentLength
    controller.insertImageFileAsSceneItem(pictureFile(), Qt.point(0, 0))
    pictureTimer.start()
    }
    }
    Timer {
    id: pictureTimer
    interval: 1000
    onTriggered: {
    const controller = documentView.sceneController
    if (document !== pictureTarget || !controller) return
    const added = controller.rootDocumentLength - pictureLength
    if (added > 0 && controller.textCursorIndex === pictureCursor) {
    controller.selectTextRange(pictureCursor + added, pictureCursor + added)
    }
    pictureCount++
    loadPicture()
    }
    }
""".trimIndent()

private val REQUEST_PICTURE = listOf(
    "onRequestPicture: {",
    "pictureTarget = document",
    "picturePending = Qt.openUrlExternally(\"frpicture://add\")",
    "}",
).joinToString("\n")

private val insertPictureResourcesPatch = patch {
    dependsOn(qmlResourcesPatch)

    execute {
        // A button in the text formatting toolbar, shown while a notebook page is edited.
        editQml(TOOLBAR_SIGNAL) { source ->
            source.replaceOnce(TOOLBAR_SIGNAL, "$TOOLBAR_SIGNAL\nsignal requestPicture")
                .replaceOnce(TOOLBAR_MODEL, "$TOOLBAR_MODEL\n$TOOLBAR_BUTTON")
                // One more button before the row has to scroll.
                .replaceOnce("(buttonWidth * 8)", "(buttonWidth * 9)")
        }
        // The document page outlives the toolbar, which is hidden once the keyboard closes.
        editQml(EXIT_TEXT_MODE) { source ->
            source.replaceOnce("import QtQuick\n", "import QtQuick\nimport QtCore as Core\n")
                .replaceOnce(
                    EXIT_TEXT_MODE,
                    "$REQUEST_PICTURE\n$EXIT_TEXT_MODE",
                )
                .replaceOnce(INACTIVE_WARNING, "$INSERT_PICTURES\n$INACTIVE_WARNING")
        }
    }
}

private val insertPictureManifestPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").singleOrNull()
                ?: throw PatchException("application not found in the manifest")
            // Exported because Android only delivers the app's own implicit VIEW intent to
            // exported activities. It is not browsable, so web pages cannot open it.
            val activity = application.child(
                "activity",
                "android:name" to ACTIVITY,
                "android:exported" to "true",
                "android:configChanges" to "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|uiMode",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
            )
            val filter = activity.child("intent-filter")
            filter.child("action", "android:name" to "android.intent.action.VIEW")
            filter.child("category", "android:name" to "android.intent.category.DEFAULT")
            filter.child("data", "android:scheme" to "frpicture", "android:host" to "add")
        }
    }
}

@Suppress("unused")
val insertPicturePatch = patch(
    name = "Insert pictures",
    description = "Adds a button to the text toolbar that inserts photos or scanned pages into the page.",
) {
    compatibleWith(COMPATIBILITY_REMARKABLE)

    dependsOn(inlineImageFilePatch, insertPictureResourcesPatch, insertPictureManifestPatch)

    extendWith("extensions/picture.mpe")
}
