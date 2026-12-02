package app.bin0culars.patches.reddit.layout.videopip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object FullBleedUpdateActiveFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/fullbleedplayer/ui/FullBleedViewModel;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Set;", name = "contains"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
    ),
)

object VideoMediaStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("VideoMediaState(key="),
        string(", playerState="),
    ),
)

object ChromeStateModificationToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("ChromeStateModification(modifier="),
    ),
)

object ToggleChromeFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/reddit/screen/configurationchange/ScreenOrientation;",
            name = "LANDSCAPE",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            definingClass = { ChromeStateModificationToStringFingerprint.originalClassDef },
            name = "<init>",
            parameters = listOf("Lkotlin/jvm/functions/Function1;"),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lcom/reddit/fullbleedplayer/data/viewstateproducers/f;",
            name = "c",
            parameters = listOf("L"),
            returnType = "V",
        ),
    ),
)
