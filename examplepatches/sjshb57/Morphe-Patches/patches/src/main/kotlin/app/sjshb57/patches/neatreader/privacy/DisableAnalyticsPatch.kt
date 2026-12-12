package app.sjshb57.patches.neatreader.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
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
        val reporter = analyticsFingerprint.matchAllClasses(1..1).single()
        val methods = reporter.methods.filter { method ->
            method.returnType == "V" && method.name != "<init>" && method.name != "<clinit>" &&
                method.instructionsOrNull?.any {
                    it.getReference<MethodReference>()?.isFirebaseCall() == true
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
                if (call.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) break
                val ref = call.getReference<MethodReference>() ?: break
                if (ref.returnType != "V" || ref.parameterTypes.map { it.toString() } !=
                    listOf("Ljava/lang/Object;", "Ljava/lang/String;")) break
                val callRegisters = call.registersUsed
                if (callRegisters.size != 2 || callRegisters[1] != name.registersUsed.singleOrNull()) break
                start += 2
            }
            method.addInstruction(start, "return-void")
        }
    }
}
