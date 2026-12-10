package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.upload

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private val UPLOAD_PARAMETERS = listOf(
    "Landroid/content/Context;",
    "Landroid/net/Uri;",
    "Lcom/android/volley/Response\$Listener;",
    "Lcom/android/volley/Response\$ErrorListener;",
)

/**
 * The one way the app uploads a picture, whether it is being put into some text being written or
 * posted on its own. Both callers come through here.
 */
internal val uploadPictureFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = UPLOAD_PARAMETERS,
    returnType = "V",
    custom = { _, classDef -> classDef.sourceFile == "UploadManager.java" },
)
