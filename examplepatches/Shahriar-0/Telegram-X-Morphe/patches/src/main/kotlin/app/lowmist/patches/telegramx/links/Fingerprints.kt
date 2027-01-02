package app.lowmist.patches.telegramx.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Opens a link that is not one of Telegram. The second parameter is the link.
 */
internal object OpenExternalLinkFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            smali = $$"Lorg/drinkless/tdlib/TdApi$GetExternalLinkInfo;-><init>(Ljava/lang/String;)V"
        )
    )
)

/**
 * Copies any text of the app, such as a message or a link.
 */
internal object CopyTextFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    filters = listOf(
        string("clipboard"),
        methodCall(definingClass = "Landroid/content/ClipData;", name = "newHtmlText")
    )
)

/**
 * Shares a text with another app.
 */
internal object ShareTextFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    filters = listOf(
        string("android.intent.extra.TEXT")
    )
)
