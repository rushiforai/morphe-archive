package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.missing

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val VIEWER_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/ImageViewerFragment;"
internal const val PEEK_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/ImagePeekDialogFragment;"

/** `ImageViewerFragment.q4(String, int)`: shows the viewer's error, logging it as "Errors". */
internal val viewerErrorFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
    strings = listOf("Errors", "ImageViewer"),
    custom = { method, classDef -> classDef.type == VIEWER_CLASS && !AccessFlags.STATIC.isSet(method.accessFlags) },
)

/** `ImagePeekDialogFragment.X3(String, int)`: shows the peek's error. */
internal val peekErrorFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
    custom = { method, classDef -> classDef.type == PEEK_CLASS && !AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal const val ALBUM_CLASS =
    "Lcom/laurencedawson/reddit_sync/ui/activities/media/MultiImageActivity;"

/** `MultiImageActivity.y1()`: hands "Error loading album" to the method that says it. */
internal val albumErrorFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Error loading album"),
    custom = { _, classDef -> classDef.type == ALBUM_CLASS },
)
