package app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.model

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object Videos {
    override fun toString() = "Lcom/angel/klikk/tv/model/Videos;"

    object IsPaidFingerprint :
        Fingerprint(
            definingClass = Videos.toString(),
            name = "isPaid",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = Boolean.toString(),
            parameters = emptyList(),
        )

    object IsSubscribedFingerprint :
        Fingerprint(
            definingClass = Videos.toString(),
            name = "isSubscribed",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = Boolean.toString(),
            parameters = emptyList(),
        )
}
