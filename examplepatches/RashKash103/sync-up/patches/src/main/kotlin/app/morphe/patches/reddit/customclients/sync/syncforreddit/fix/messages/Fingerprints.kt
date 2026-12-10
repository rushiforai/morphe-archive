package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.messages

import app.morphe.patcher.Fingerprint

/** Where the editor checks what was written before it sends a message. */
internal val sendMessageFingerprint = Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("Enter a subject"),
    custom = { _, classDef -> classDef.sourceFile == "EditFragment.java" },
)
