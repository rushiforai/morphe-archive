package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object CustomFeedsDrawerRowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/screens/drawer/community/GenericPredefinedUiModelType;",
            name = "CUSTOM_FEEDS",
        ),
    ),
)

internal object DrawerHeaderComposableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "L", "Z", "Ljava/lang/String;", "Z", "L", "I"),
)
