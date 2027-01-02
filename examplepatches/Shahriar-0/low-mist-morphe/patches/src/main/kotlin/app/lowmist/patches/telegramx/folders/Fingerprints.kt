package app.lowmist.patches.telegramx.folders

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Sets the number of unread chats of a tab. It can be with or without muted chats, so there are two calls.
 */
internal object UpdateFolderCounterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", $$"Lorg/drinkless/tdlib/TdApi$ChatList;", "L", "L", "Z"),
    filters = listOf(
        methodCall(returnType = "V", parameters = listOf("J", "Ljava/lang/String;", "Z", "Z")),
        methodCall(returnType = "V", parameters = listOf("J", "Ljava/lang/String;", "Z", "Z"))
    )
)
