package app.linksheet.patches.samsung

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object SvcParamBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "Landroid/os/Bundle;", "I", "Ljava/lang/String;"),
    filters = listOf(
        string("client_id"),
        string("redirect_uri"),
        string("state"),
        string("Y"),
        string("1"),
        string("|"),
        methodCall(
            definingClass = "Ljava/lang/StringBuilder;",
            name = "append",
            location = MatchAfterImmediately()
        ),
        methodCall(
            definingClass = "Ljava/lang/StringBuilder;",
            name = "append",
            location = MatchAfterImmediately()
        ),
    )
)
