package app.morphe.patches.epicon.shared.morphe.com.epicchannel.epicon.utils.constant

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.com.android.content.Context
import com.android.tools.smali.dexlib2.AccessFlags

object ConstantFunctions {
    override fun toString() = "Lcom/epicchannel/epicon/utils/constant/ConstantFunctions;"

    object IsDeviceRootedFingerprint : Fingerprint(
        definingClass = ConstantFunctions.toString(),
        name = "isDeviceRooted",
        accessFlags =
            listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED),
        returnType = Type.BOOLEAN,
        parameters = listOf(Context.toString()),
    )
}
