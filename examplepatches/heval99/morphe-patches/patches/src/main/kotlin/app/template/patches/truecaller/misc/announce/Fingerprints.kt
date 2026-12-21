package app.template.patches.truecaller.misc.announce

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// Announce caller ID's speak method: it reads the user's own announcement text
// ("keyAnnounceCallerIdText", with "[CALLERID]" replaced by the caller), and when that is empty it
// builds the stock sentence with getString(incoming_call_announcement_prefix, name) on a context
// set to the speech locale.
internal object AnnounceCallerIdSpeakFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("keyAnnounceCallerIdText"),
        string("[CALLERID]"),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "getString",
            parameters = listOf("I", "[Ljava/lang/Object;"),
            returnType = "Ljava/lang/String;",
        ),
    ),
)
