@file:Suppress("ktlint:standard:filename")

package app.southstar21.patches.instagram.misc.signature

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The class Instagram uses to decide whether another app's signature is trusted. Only the error
 * strings survive obfuscation, and the check itself is the (app, flag) method walking the
 * trusted signatures with keySet().
 */
internal object IsTrustedSignatureFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("The provider for uri '", "' is not trusted: "),
    ),
    returnType = "Z",
    parameters = listOf("L", "Z"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "keySet"
        } == true
    },
)
