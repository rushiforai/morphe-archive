package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentPlay

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Integer
import com.android.tools.smali.dexlib2.AccessFlags

object ContentPlayResponse {
    override fun toString() = "Lcom/epic/docubay/model/contentPlay/ContentPlayResponse;"

    object GetErrorcodeFingerprint : Fingerprint(
        definingClass = ContentPlayResponse.toString(),
        name = "getErrorcode",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Integer.toString(),
        parameters = emptyList(),
    )
}
