package app.morphe.patches.platform8.user

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patches.platform8.shared.morphe.com.digivive.nexgtv.activities.SplashActivity
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Deprecated("")
object IsProfileCompleteFieldAccessFingerprint :
    Fingerprint(
        filters =
            listOf(
                fieldAccess(
                    definingClass = SplashActivity.toString(),
                    name = "isProfileComplete",
                    type = String.toString(),
                    opcode = Opcode.IGET_OBJECT,
                ),
            ),
    )

@Deprecated("")
object IsAdditionalProfileFieldSkippedFieldAccessFingerprint :
    Fingerprint(
        filters =
            listOf(
                fieldAccess(
                    definingClass = SplashActivity.toString(),
                    name = "isAdditionalProfileFieldSkipped",
                    type = String.toString(),
                    opcode = Opcode.IGET_OBJECT,
                ),
            ),
    )

@Deprecated("")
object CallNextActivityMethodCallFingerprint :
    Fingerprint(
        definingClass = SplashActivity.toString(),
        name = "onResponse",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = Type.VOID,
        parameters = listOf(String.toString(), Type.INT),
        filters =
            listOf(
                methodCall(
                    definingClass = SplashActivity.toString(),
                    name = "callNextActivity",
                    parameters = listOf(Type.INT),
                    returnType = Type.VOID,
                    opcode = Opcode.INVOKE_DIRECT,
                ),
            ),
    )
