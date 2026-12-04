package app.morphe.patches.iscreen.user

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.isNotExtension
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.Opcode

object GetRefreshTokenMethodCallFingerprint :
    Fingerprint(
        filters =
            listOf(
                methodCall(
                    definingClass = "Lcom/rockstreamer/iscreen/util/PreferenceUtil;",
                    name = "getRefreshToken",
                    parameters = emptyList(),
                    returnType = String.toString(),
                    opcode = Opcode.INVOKE_VIRTUAL,
                ),
            ),
        custom = ::isNotExtension,
    )
