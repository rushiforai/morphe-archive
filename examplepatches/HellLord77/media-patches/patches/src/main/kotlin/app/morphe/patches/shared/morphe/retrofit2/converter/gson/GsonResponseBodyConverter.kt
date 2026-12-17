package app.morphe.patches.shared.morphe.retrofit2.converter.gson

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Object
import app.morphe.patches.shared.morphe.okhttp3.ResponseBody
import com.android.tools.smali.dexlib2.AccessFlags

object GsonResponseBodyConverter {
    override fun toString() = "Lretrofit2/converter/gson/GsonResponseBodyConverter;"

    object ConvertFingerprint : Fingerprint(
        definingClass = GsonResponseBodyConverter.toString(),
        name = "convert",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = Object.toString(),
        parameters = listOf(ResponseBody.toString()),
    )
}
