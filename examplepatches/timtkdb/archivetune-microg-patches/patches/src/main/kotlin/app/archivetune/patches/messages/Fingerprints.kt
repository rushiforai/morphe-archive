package app.archivetune.patches.messages

import app.morphe.patcher.Fingerprint

/** The extension's switch for optional messages. It returns false until this patch makes it return true. */
internal object StatusMessagesIsEnabledFingerprint : Fingerprint(
    definingClass = "Lapp/archivetune/microg/extension/StatusMessages;",
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf(),
)
