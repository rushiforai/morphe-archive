package app.morphe.patches.all.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.isNotExtension
import app.morphe.patches.shared.morphe.android.net.NetworkCapabilities
import com.android.tools.smali.dexlib2.Opcode

object NetworkCapabilitiesHasTransportMethodCallFingerprint :
    Fingerprint(
        filters =
            listOf(
                methodCall(
                    definingClass = NetworkCapabilities.toString(),
                    name = "hasTransport",
                    parameters = listOf(Type.int),
                    returnType = Type.boolean,
                    opcode = Opcode.INVOKE_VIRTUAL,
                ),
            ),
        custom = ::isNotExtension,
    )
