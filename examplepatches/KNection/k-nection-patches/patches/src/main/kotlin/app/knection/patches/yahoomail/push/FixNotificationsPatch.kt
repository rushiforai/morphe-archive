package app.knection.patches.yahoomail.push

import app.knection.patches.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private const val INSTALLATIONS_PACKAGE = "Lcom/google/firebase/installations/"
private const val CERT_HEADER = "X-Android-Cert"

/** SHA-1 of the certificate that Yahoo signs Yahoo Mail with. It is public, and is part of every original APK. */
private const val YAHOO_CERT_SHA1 = "BEF32362C09F50807E025FAD8E1F78A8C34A3805"

private fun Method.certHeaderIndex() = implementation?.instructions?.indexOfFirst {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == CERT_HEADER
} ?: -1

/**
 * Before the app can get notifications, it registers with Google's Firebase Installations service and tells it
 * which certificate the app is signed with. A patched app has another certificate, so Google refuses it, and the
 * push registration then fails with FIS_AUTH_ERROR. This patch sends the original certificate's fingerprint.
 *
 * Only that one request is changed. Everything else on the phone still sees the real signature.
 */
@Suppress("unused")
val fixNotificationsPatch = patch(
    name = "Fix notifications (experimental)",
    description = "Google refuses to register a patched app for new mail notifications. This tells Google that the app " +
        "still has Yahoo's original signature, in that one request only. It may stop working at any time.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    execute {
        val found = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(INSTALLATIONS_PACKAGE)) return@classDefForEach
            classDef.methods.forEach { if (it.certHeaderIndex() >= 0) found += classDef.type to it.name }
        }
        val (classType, methodName) = found.singleOrNull()
            ?: throw PatchException("Expected one method that sends $CERT_HEADER, but found ${found.size}.")

        val method = mutableClassDefBy(classType).methods.first {
            it.name == methodName && it.certHeaderIndex() >= 0
        }

        // connection.addRequestProperty("X-Android-Cert", fingerprint)
        val callIndex = method.certHeaderIndex() + 1
        val call = method.implementation!!.instructions[callIndex]
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (target?.name != "addRequestProperty" || call !is FiveRegisterInstruction) {
            throw PatchException("The code that sends $CERT_HEADER does not look as expected.")
        }

        method.addInstructions(callIndex, "const-string v${call.registerE}, \"$YAHOO_CERT_SHA1\"")

        Logger.getLogger("FixNotificationsPatch").info("Changed the signature sent by $classType->$methodName")
    }
}
