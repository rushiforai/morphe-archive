package app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.retrofit.response

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object DeviceCheckResponse {
    override fun toString() = "Lcom/angel/klikk/tv/retrofit/response/DeviceCheckResponse;"

    object GetResultFingerprint :
        Fingerprint(
            definingClass = DeviceCheckResponse.toString(),
            name = "getResult",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = Boolean.toString(),
            parameters = emptyList(),
        )
}
