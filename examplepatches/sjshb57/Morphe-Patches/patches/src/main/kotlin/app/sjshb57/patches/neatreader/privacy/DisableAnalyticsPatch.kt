package app.sjshb57.patches.neatreader.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val analyticsFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("Device ID", "User Name", "Server"),
)

private fun MethodReference.isFirebaseCall() =
    definingClass.startsWith("Lcom/google/firebase/analytics/") ||
        definingClass.startsWith("Lcom/google/firebase/crashlytics/")

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable Analytics",
    description = "Disables application analytics and crash reporting while retaining the Firebase libraries.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Privacy")

    execute {
        val reporter = analyticsFingerprint.matchAll().single().classDef
        val methods = reporter.methods.filter { method ->
            method.returnType == "V" && method.name != "<init>" && method.name != "<clinit>" &&
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isFirebaseCall() == true
                } == true
        }
        check(methods.isNotEmpty()) { "No analytics reporting methods found" }
        methods.forEach { method ->
            val code = method.implementation!!.instructions
            var start = 0
            while (start + 1 < code.size) {
                val name = code[start]
                val call = code[start + 1]
                if (name.opcode != Opcode.CONST_STRING && name.opcode != Opcode.CONST_STRING_JUMBO) break
                if (call.opcode != Opcode.INVOKE_STATIC) break
                val ref = (call as ReferenceInstruction).reference as? MethodReference ?: break
                if (ref.returnType != "V" || ref.parameterTypes.map { it.toString() } !=
                    listOf("Ljava/lang/Object;", "Ljava/lang/String;")) break
                if ((call as FiveRegisterInstruction).registerCount != 2 ||
                    call.registerD != (name as OneRegisterInstruction).registerA) break
                start += 2
            }
            method.addInstruction(start, "return-void")
        }
    }
}
