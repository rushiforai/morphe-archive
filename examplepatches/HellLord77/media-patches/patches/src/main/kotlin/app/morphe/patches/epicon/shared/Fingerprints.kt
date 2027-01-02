package app.morphe.patches.epicon.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.com.android.content.Context
import com.android.tools.smali.dexlib2.AccessFlags

object ConstantFunctionsIsDeviceRootedFingerprint : Fingerprint(
    definingClass = "Lcom/epicchannel/epicon/",
    accessFlags =
        listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = Type.BOOLEAN,
    parameters = listOf(Context.toString()),
)
