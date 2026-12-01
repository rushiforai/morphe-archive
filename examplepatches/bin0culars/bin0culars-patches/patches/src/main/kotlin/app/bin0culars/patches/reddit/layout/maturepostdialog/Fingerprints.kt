package app.bin0culars.patches.reddit.layout.maturepostdialog

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

object ContinueVerifyNsfwFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/postdetail/refactor/events/handlers/PostLoadedNsfwIncognitoVerifyEventHandler;",
    name = "continueVerifyNsfwIncognito",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            name = "shownOver18Dialog",
            type = "Z",
        ),
    ),
)
