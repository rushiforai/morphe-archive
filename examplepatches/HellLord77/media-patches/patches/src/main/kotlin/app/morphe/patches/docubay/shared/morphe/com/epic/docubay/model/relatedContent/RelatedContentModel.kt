package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.relatedContent

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object RelatedContentModel {
    override fun toString() = "Lcom/epic/docubay/model/relatedContent/RelatedContentModel;"

    object GetPremiumFingerprint : Fingerprint(
        definingClass = RelatedContentModel.toString(),
        name = "getPremium",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Boolean.toString(),
        parameters = emptyList(),
    )
}
