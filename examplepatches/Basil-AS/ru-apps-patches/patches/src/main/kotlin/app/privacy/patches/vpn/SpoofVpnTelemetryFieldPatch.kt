package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.Locale

internal val VPN_TELEMETRY_KEYS = setOf(
    "vpn", "is_vpn", "is_vpn_on", "isvpnconnected", "vpn_enabled", "vpn_connected", "setvpn",
    "isvpnon", "isvpn", "has_vpn", "hasvpn", "vpnconnected", "isvpnenabled", "is_vpn_enabled",
    "is_system_vpn_detected", "is_default_network_vpn", "vpn_active", "network_check_vpn_detected",
    "vpn_status", "vpnstate", "vpnconnectionstate",
)

private val mapTypes = setOf(
    "Ljava/util/Map;", "Ljava/util/HashMap;", "Ljava/util/LinkedHashMap;", "Ljava/util/TreeMap;",
    "Ljava/util/concurrent/ConcurrentMap;", "Ljava/util/concurrent/ConcurrentHashMap;",
)
private val vpnHeaders = setOf("X-VPN-Connected", "X-Mobile-IsVpnEnable")

private fun Instruction.discardsValue(register: Int): Boolean {
    if (!writesToRegister(register) || this !is OneRegisterInstruction || registerA != register) return false
    return when (opcode) {
        Opcode.MOVE_RESULT_OBJECT, Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.NEW_INSTANCE,
        Opcode.SGET_OBJECT, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> true
        Opcode.IGET_OBJECT -> this is TwoRegisterInstruction && registerB != register
        else -> false
    }
}

internal data class VpnTelemetryEdit(val index: Int, val replacement: String, val kind: String)

private fun MethodReference.isMapPut() = definingClass in mapTypes && name == "put" &&
    parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") && returnType == "Ljava/lang/Object;"

internal fun Method.vpnTelemetryEdits(): List<VpnTelemetryEdit> {
    if (definingClass.startsWith("Lapp/privacy/morphe/")) return emptyList()
    val code = instructionsOrNull?.toList() ?: return emptyList()
    val flow by lazy { VpnInstructionFlow(this, code) }
    val edits = mutableListOf<VpnTelemetryEdit>()
    code.forEachIndexed { index, instruction ->
        val ref = instruction.methodReferenceOrNull() ?: return@forEachIndexed
        val args = instruction.invokeRegisters()
        if (ref.isMapPut() && args.size == 3 &&
            instruction.opcode in setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
        ) {
            val key = (flow.valueBefore(index, args[1]) as? VpnValue.Text)?.value ?: return@forEachIndexed
            if (key.lowercase(Locale.ROOT) !in VPN_TELEMETRY_KEYS) return@forEachIndexed
            // The helper changes only a Boolean at the actual Map sink. A nearby key,
            // Room schema object, null, enum, number or string is never rewritten.
            edits += VpnTelemetryEdit(index, instruction.staticInvoke(
                "$VPN_RUNTIME->putVpnFlag(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), "boolean_map_guard")
        } else if (ref.definingClass == "Lokhttp3/Request\$Builder;" && ref.name in setOf("header", "addHeader") &&
            ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            ref.returnType == "Lokhttp3/Request\$Builder;" && args.size == 3 && index >= 3
        ) {
            val key = (flow.valueBefore(index, args[1]) as? VpnValue.Text)?.value ?: return@forEachIndexed
            if (key !in vpnHeaders) return@forEachIndexed
            // Proven in Avito 238.5 and Beeline 5.52.5: valueOf(Z), result, key, header.
            // The string register is overwritten immediately after the sink, so changing
            // this one result cannot alter another header or a later use of the flag.
            val source = code[index - 3].methodReferenceOrNull() ?: return@forEachIndexed
            val result = code[index - 2] as? OneRegisterInstruction ?: return@forEachIndexed
            val keyLoad = code[index - 1] as? OneRegisterInstruction ?: return@forEachIndexed
            if (source.definingClass != "Ljava/lang/String;" || source.name != "valueOf" ||
                source.parameterTypes.map { it.toString() } != listOf("Z") || source.returnType != "Ljava/lang/String;" ||
                result.opcode != Opcode.MOVE_RESULT_OBJECT || result.registerA != args[2] ||
                keyLoad.opcode !in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) || keyLoad.registerA != args[1] ||
                args.toSet().size != 3 || !code.getOrNull(index + 1).let { it != null && it.discardsValue(args[2]) }
            ) return@forEachIndexed
            // Straight-line key resolution also refuses incoming branch/handler targets.
            edits += VpnTelemetryEdit(index - 2, "const-string v${result.registerA}, \"false\"", "http_vpn_header")
        }
    }
    return edits
}

@Suppress("unused")
val spoofVpnTelemetryFieldPatch = bytecodePatch(
    name = "Spoof VPN telemetry field",
    description = "Guards proven VPN-key Map.put calls: only Boolean payloads become false. " +
        "Also masks two verified boolean HTTP VPN headers. Preserves schema objects and unrelated fields; " +
        "does not claim coverage of every serializer, native sender or server-side decision.",
    default = false,
) {
    dependsOn(vpnRuntimePatch)
    execute {
        val counts = mutableMapOf<String, Int>()
        classDefForEach { classDef ->
            val planned = classDef.methods.mapNotNull { method -> method.vpnTelemetryEdits().takeIf { it.isNotEmpty() }?.let { method to it } }
            if (planned.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            planned.forEach { (original, edits) ->
                val method = mutable.methods.single { it.name == original.name && it.parameterTypes == original.parameterTypes && it.returnType == original.returnType }
                edits.forEach { edit ->
                    method.replaceInstruction(edit.index, edit.replacement)
                    counts[edit.kind] = (counts[edit.kind] ?: 0) + 1
                }
            }
        }
        println("Spoof VPN telemetry field: " + if (counts.isEmpty()) "no proven sinks found" else counts.entries.joinToString { "${it.key}=${it.value}" })
    }
}
