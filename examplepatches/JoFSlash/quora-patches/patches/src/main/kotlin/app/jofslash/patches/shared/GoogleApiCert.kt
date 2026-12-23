package app.jofslash.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CERT_HEADER = "X-Android-Cert"

// HttpURLConnection's and OkHttp's ways to set a header: {target, name, value}.
private val HEADER_SETTERS = setOf("setRequestProperty", "addRequestProperty", "header", "addHeader")

private fun Instruction.isCertHeader() = opcode == Opcode.CONST_STRING &&
    ((this as ReferenceInstruction).reference as StringReference).string == CERT_HEADER

private fun sendsCert(method: Method) = method.implementation?.instructions?.any { it.isCertHeader() } == true

/**
 * Google's APIs (Firebase Installations, Remote Config, Firebase Auth, ML Kit and others) get the
 * app's certificate in the X-Android-Cert header along with the app's API key, and the key often
 * only accepts the official certificate. A re-signed app then gets 403: no push token, no remote
 * config, no Firebase sign-in. This makes every such request send the official certificate's
 * SHA-1 ([signature]) instead, wherever R8 has put the code that sets the header.
 *
 * Returns the number of requests changed.
 */
internal fun BytecodePatchContext.sendOfficialCertToGoogle(signature: String): Int {
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef -> if (classDef.methods.any(::sendsCert)) owners += classDef }
    var changed = 0
    owners.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter(::sendsCert).forEach { method ->
            val instructions = method.implementation!!.instructions.toList()
            // const-string vN, "X-Android-Cert" ... invoke-virtual {target, vN, value}, setRequestProperty
            val calls = instructions.indices.filter { instructions[it].isCertHeader() }.mapNotNull { headerIndex ->
                val headerRegister = (instructions[headerIndex] as OneRegisterInstruction).registerA
                (headerIndex + 1 until instructions.size).firstOrNull { i ->
                    val insn = instructions[i]
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE) &&
                        ((insn as ReferenceInstruction).reference as MethodReference).name in HEADER_SETTERS &&
                        (insn as FiveRegisterInstruction).registerCount == 3 &&
                        insn.registerD == headerRegister && insn.registerE != headerRegister
                }
            }.distinct()
            // From the last call back, so the indices before it stay where they are.
            calls.sortedDescending().forEach { callIndex ->
                val valueRegister = (instructions[callIndex] as FiveRegisterInstruction).registerE
                method.addInstruction(callIndex, "const-string v$valueRegister, \"${signature.uppercase()}\"")
                changed++
            }
        }
    }
    return changed
}
