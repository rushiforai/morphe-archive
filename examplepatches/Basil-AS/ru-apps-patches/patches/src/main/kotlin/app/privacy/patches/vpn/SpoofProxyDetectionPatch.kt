// New patch (not ported) — written for this repo, 2026-10-07.
// Design input: research/notes/01_mintsifry_metodichka.md's client-side checklist lists
// `http.proxyHost`/proxy system-property checks separately from the TRANSPORT_VPN API
// check; research/vpn_detection_analysis.md section 2.1's table shows 9/30 apps in the
// RKS Global study checking proxy host/port specifically. Not covered by any ported
// patch (xob0t's SpoofVpnStatusPatch only covers LinkProperties.getHttpProxy, the
// ConnectivityManager-level proxy API — not the older System.getProperty JVM-level one,
// which some apps check in addition, e.g. for Java-level HTTP client libraries that
// don't go through Android's network stack).
package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SYSTEM = "Ljava/lang/System;"

private val PROXY_PROPERTY_KEYS = setOf(
    "http.proxyHost",
    "http.proxyPort",
    "https.proxyHost",
    "https.proxyPort",
    "socksProxyHost",
    "socksProxyPort",
)

/**
 * `System.getProperty(String)` is a generic JVM API used for dozens of unrelated
 * properties (`os.name`, `java.version`, ...). The actual argument must resolve to
 * a proxy key; an unrelated literal near the call is not evidence about that argument.
 */
private fun MethodReference.isSystemGetProperty() = definingClass == SYSTEM &&
    name == "getProperty" &&
    parameterTypes.size == 1 &&
    parameterTypes[0].toString() == "Ljava/lang/String;" &&
    returnType == "Ljava/lang/String;"

/** Plan against the original method, including aliases and control-flow barriers. */
internal fun Method.proxyPropertyEdits(): List<Pair<Int, Int>> {
    val instructions = instructionsOrNull?.toList() ?: return emptyList()
    val flow by lazy { VpnInstructionFlow(this, instructions) }
    return instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) {
            return@mapIndexedNotNull null
        }
        val reference = instruction.methodReferenceOrNull() ?: return@mapIndexedNotNull null
        if (!reference.isSystemGetProperty()) return@mapIndexedNotNull null
        val argument = instruction.invokeRegisters().singleOrNull() ?: return@mapIndexedNotNull null
        val key = (flow.valueBefore(index, argument) as? VpnValue.Text)?.value
        if (key !in PROXY_PROPERTY_KEYS) return@mapIndexedNotNull null
        val result = instructions.getOrNull(index + 1) as? OneRegisterInstruction
            ?: return@mapIndexedNotNull null
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapIndexedNotNull null
        index + 1 to result.registerA
    }
}

internal fun MutableMethod.applyProxyPropertyEdits(edits: List<Pair<Int, Int>>) {
    edits.forEach { (index, register) -> replaceInstruction(index, intConstant(register)) }
}

@Suppress("unused")
val spoofProxyDetectionPatch = bytecodePatch(
    name = "Spoof system proxy properties",
    description = "Makes System.getProperty(\"http.proxyHost\") and the other JVM-level " +
        "proxy property keys return null when the actual argument is proven. " +
        "Preserves unrelated or unknown property reads and original call exceptions.",
    default = false,
) {
    execute {
        var patchedCalls = 0

        classDefForEach { classDef ->
            val planned = classDef.methods.mapNotNull { method ->
                method.proxyPropertyEdits().takeIf { it.isNotEmpty() }?.let { method to it }
            }
            if (planned.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            planned.forEach { (original, edits) ->
                val method = mutable.methods.single {
                    it.name == original.name && it.parameterTypes == original.parameterTypes &&
                        it.returnType == original.returnType
                }
                method.applyProxyPropertyEdits(edits)
                patchedCalls += edits.size
            }
        }

        if (patchedCalls == 0) {
            println("Spoof system proxy properties: no local proxy-property reads were found.")
            return@execute
        }

        println("Spoof system proxy properties: patched $patchedCalls System.getProperty() calls.")
    }
}
