package app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentDetails

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object Episode {
    override fun toString() = "Lcom/epic/docubay/model/contentDetails/Episode;"

    object GetPremiumFingerprint : Fingerprint(
        definingClass = Episode.toString(),
        name = "getPremium",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Boolean.toString(),
        parameters = emptyList(),
    )
}
