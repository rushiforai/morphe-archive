package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.docuByte

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object DocuByteContent {
    override fun toString() = "Lcom/epic/docubay/model/docuByte/DocuByteContent;"

    object GetPremiumFingerprint : Fingerprint(
        definingClass = DocuByteContent.toString(),
        name = "getPremium",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Boolean.toString(),
        parameters = emptyList(),
    )
}
