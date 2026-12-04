package app.morphe.patches.klikk.shared.morphe.com.angel.klikk.utils

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.com.android.content.Context
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.AccessFlags

object IOUtils {
    override fun toString() = "Lcom/angel/klikk/utils/IOUtils;"

    object IsUserLoggedInFingerprint :
        Fingerprint(
            definingClass = IOUtils.toString(),
            name = "isUserLoggedIn",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = Type.boolean,
            parameters = listOf(Context.toString()),
        )

    object HasValidSubscriptionContextFingerprint :
        Fingerprint(
            definingClass = IOUtils.toString(),
            name = "hasValidSubscription",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = Type.boolean,
            parameters = listOf(Context.toString()),
        )

    object HasValidSubscriptionStringFingerprint :
        Fingerprint(
            definingClass = IOUtils.toString(),
            name = "hasValidSubscription",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = Type.boolean,
            parameters = listOf(String.toString()),
        )
}
