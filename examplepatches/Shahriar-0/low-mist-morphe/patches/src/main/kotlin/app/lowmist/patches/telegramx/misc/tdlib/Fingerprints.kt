package app.lowmist.patches.telegramx.misc.tdlib

import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val TDLIB_EXTENSION_CLASS = "$EXTENSION_PACKAGE/tdlib/TdlibHook;"

/** JNI needs the names of this class, its native methods and everything in TdApi, so they are never obfuscated. */
private const val CLIENT_CLASS = "Lorg/drinkless/tdlib/Client;"

/**
 * Receives the results and updates of TDLib.
 */
internal object ReceiveFingerprint : Fingerprint(
    definingClass = CLIENT_CLASS,
    filters = listOf(
        methodCall(
            smali = $$"$$CLIENT_CLASS->nativeClientReceive([I[J[Lorg/drinkless/tdlib/TdApi$Object;D)I"
        )
    )
)

/**
 * Sends a request to TDLib.
 */
internal object SendFingerprint : Fingerprint(
    definingClass = CLIENT_CLASS,
    filters = listOf(
        methodCall(
            smali = $$"$$CLIENT_CLASS->nativeClientSend(IJLorg/drinkless/tdlib/TdApi$Function;)V"
        )
    )
)

internal object AddInterceptorsExtensionFingerprint : Fingerprint(
    definingClass = TDLIB_EXTENSION_CLASS,
    name = "addInterceptors"
)
