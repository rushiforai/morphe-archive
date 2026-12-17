package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.content

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object PageContent {
    override fun toString() = "Lcom/epic/docubay/model/content/PageContent;"

    object GetPremiumFingerprint : Fingerprint(
        definingClass = PageContent.toString(),
        name = "getPremium",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Boolean.toString(),
        parameters = emptyList(),
    )

    @Suppress("ktlint:standard:class-naming")
    object GetPremium_tagFingerprint : Fingerprint(
        definingClass = PageContent.toString(),
        name = "getPremium_tag",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Boolean.toString(),
        parameters = emptyList(),
    )
}
