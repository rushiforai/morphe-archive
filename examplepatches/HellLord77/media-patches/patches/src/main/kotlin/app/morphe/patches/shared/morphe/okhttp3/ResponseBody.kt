package app.morphe.patches.shared.morphe.okhttp3

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.io.Reader
import com.android.tools.smali.dexlib2.AccessFlags

object ResponseBody {
    override fun toString() = "Lokhttp3/ResponseBody;"

    object CharStreamFingerprint : Fingerprint(
        definingClass = ResponseBody.toString(),
        name = "charStream",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = Reader.toString(),
        parameters = emptyList(),
    )

    object Companion {
        override fun toString() = $$"Lokhttp3/ResponseBody$Companion;"
    }
}
