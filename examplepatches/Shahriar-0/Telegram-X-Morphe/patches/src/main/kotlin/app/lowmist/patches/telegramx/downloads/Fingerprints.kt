package app.lowmist.patches.telegramx.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Copies a file to the downloads or music folder, and returns the copy or null. The parameter is a class with the file
 * and its type.
 */
internal object SaveToDownloadsFingerprint : Fingerprint(
    returnType = "Ljava/io/File;",
    filters = listOf(
        methodCall(
            smali = "Landroid/os/Environment;->getExternalStoragePublicDirectory(Ljava/lang/String;)Ljava/io/File;"
        ),
        methodCall(
            definingClass = $$"Lorg/drinkless/tdlib/TdApi$GetSuggestedFileName;",
            name = "<init>"
        )
    ),
    custom = { method, _ -> method.parameterTypes.size == 1 }
)
