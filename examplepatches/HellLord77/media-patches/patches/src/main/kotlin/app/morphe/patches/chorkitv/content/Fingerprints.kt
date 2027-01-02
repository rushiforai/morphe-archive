package app.morphe.patches.chorkitv.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.isNotExtension
import app.morphe.patches.shared.morphe.android.net.Uri
import app.morphe.patches.shared.morphe.java.lang.String
import com.android.tools.smali.dexlib2.Opcode

object UriParseMethodCallFingerprint :
    Fingerprint(
        filters =
            listOf(
                methodCall(
                    definingClass = Uri.toString(),
                    name = "parse",
                    parameters = listOf(String.toString()),
                    returnType = Uri.toString(),
                    opcode = Opcode.INVOKE_STATIC,
                ),
            ),
        custom = ::isNotExtension,
    )
