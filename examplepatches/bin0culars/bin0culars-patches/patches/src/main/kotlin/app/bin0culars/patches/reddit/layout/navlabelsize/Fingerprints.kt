package app.bin0culars.patches.reddit.layout.navlabelsize

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object NavLabelStyleFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/widget/bottomnav/a;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L"),
    filters = listOf(
        literal(0xff7fff),
        opcode(Opcode.INVOKE_STATIC_RANGE),
    ),
)

internal object LabelFitCheckFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/reddit/widget/bottomnav/a;",
            name = "g",
        ),
    ),
)

internal object NavLabelTextFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("bottom_nav_button_label"),
    ),
)
