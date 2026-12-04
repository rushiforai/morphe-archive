package app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.utils

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.com.android.content.Context
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.AccessFlags

object IOUtils {
    override fun toString() = "Lcom/angel/klikk/tv/utils/IOUtils;"

    object GetSharedPreferenceStringFingerprint :
        Fingerprint(
            definingClass = IOUtils.toString(),
            name = "getSharedPreferenceString",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = String.toString(),
            parameters = listOf(Context.toString(), String.toString()),
        )
}
