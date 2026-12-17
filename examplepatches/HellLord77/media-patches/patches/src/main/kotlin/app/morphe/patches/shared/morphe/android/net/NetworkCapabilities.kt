package app.morphe.patches.shared.morphe.android.net

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.AccessFlags

object NetworkCapabilities {
    override fun toString() = "Landroid/net/NetworkCapabilities;"

    object HasTransportFingerprint : Fingerprint(
        definingClass = NetworkCapabilities.toString(),
        name = "hasTransport",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = Type.boolean,
        parameters = listOf(Type.int),
    )
}
