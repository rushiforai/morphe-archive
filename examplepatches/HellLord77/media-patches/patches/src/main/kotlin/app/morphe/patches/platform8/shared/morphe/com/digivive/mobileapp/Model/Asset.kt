@file:Suppress("ktlint:standard:package-name")

package app.morphe.patches.platform8.shared.morphe.com.digivive.mobileapp.Model

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.AccessFlags

object Asset {
    override fun toString() = "Lcom/digivive/mobileapp/Model/Asset;"

    object GetContentAvailabilityFingerprint :
        Fingerprint(
            definingClass = Asset.toString(),
            name = "getContentAvailability",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = String.toString(),
            parameters = emptyList(),
        )
}
