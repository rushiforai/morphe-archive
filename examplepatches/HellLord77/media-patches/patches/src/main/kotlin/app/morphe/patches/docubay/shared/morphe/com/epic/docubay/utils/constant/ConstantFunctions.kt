package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.utils.constant

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.AccessFlags

object ConstantFunctions {
    override fun toString() = "Lcom/epic/docubay/utils/constant/ConstantFunctions;"

    object IsUserLoggedInFingerprint : Fingerprint(
        definingClass = ConstantFunctions.toString(),
        name = "isUserLoggedIn",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
        returnType = Type.boolean,
        parameters = emptyList(),
    )

    object IsUserSubscribedFingerprint : Fingerprint(
        definingClass = ConstantFunctions.toString(),
        name = "isUserSubscribed",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Type.boolean,
        parameters = emptyList(),
    )
}
