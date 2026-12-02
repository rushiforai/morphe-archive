package app.privacy.patches.vpn

import app.morphe.patcher.patch.PatchException
import app.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.Locale

internal sealed interface VpnValue {
    data class Text(val value: String) : VpnValue
    data class Integer(val value: Int) : VpnValue
    data object InterfaceName : VpnValue
    data object NetworkType : VpnValue
    data object NetworkTypeName : VpnValue
    data object VpnNetworkInfo : VpnValue
    data object Unknown : VpnValue
}

internal fun Instruction.invokeRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/** Static wrappers consume exactly the original receiver and arguments, including /range. */
internal fun Instruction.staticInvoke(target: String): String = when (this) {
    is RegisterRangeInstruction -> {
        if (registerCount < 1) throw PatchException("VPN wrapper needs a receiver")
        "invoke-static/range {v$startRegister .. v${startRegister + registerCount - 1}}, $target"
    }
    is FiveRegisterInstruction -> "invoke-static {${invokeRegisters().joinToString { "v$it" }}}, $target"
    else -> throw PatchException("Unsupported VPN invoke encoding: $opcode")
}

/**
 * Conservative local reaching definitions, not a proximity/string heuristic.
 * Moves are followed; every register write (including wide overlap) kills an old
 * value. Branch joins, switch targets and exception handler entries are barriers.
 * Cross-block, interprocedural and computed values are explicitly Unknown.
 */
internal class VpnInstructionFlow(method: Method, private val code: List<Instruction>) {
    private val addresses = IntArray(code.size + 1)
    private val incoming = mutableSetOf<Int>()
    init {
        code.indices.forEach { addresses[it + 1] = addresses[it] + code[it].codeUnits }
        code.forEachIndexed { at, instruction ->
            if (instruction is OffsetInstruction) {
                val target = addresses[at] + instruction.codeOffset
                incoming += target
                if (instruction.opcode in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)) {
                    val payload = code.getOrNull(addresses.binarySearch(target)) as? SwitchPayload
                    payload?.switchElements?.forEach { incoming += addresses[at] + it.offset }
                }
            }
        }
        method.implementation?.tryBlocks?.forEach { block ->
            block.exceptionHandlers.forEach { incoming += it.handlerCodeAddress }
        }
    }

    fun valueBefore(index: Int, register: Int): VpnValue = valueBefore(index, register, 128)

    private fun valueBefore(index: Int, register: Int, budget: Int): VpnValue {
        if (budget <= 0 || index !in code.indices || addresses[index] in incoming) return VpnValue.Unknown
        for (at in index - 1 downTo maxOf(0, index - budget)) {
            val instruction = code[at]
            if (instruction is OffsetInstruction || instruction.opcode == Opcode.MOVE_EXCEPTION || !instruction.opcode.canContinue()) {
                return VpnValue.Unknown
            }
            if (instruction.writesToRegister(register)) {
                if (instruction !is OneRegisterInstruction || instruction.registerA != register) return VpnValue.Unknown
                return when (instruction.opcode) {
                    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO ->
                        instruction.stringReferenceOrNull()?.let { VpnValue.Text(it) } ?: VpnValue.Unknown
                    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 ->
                        VpnValue.Integer((instruction as NarrowLiteralInstruction).narrowLiteral)
                    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
                    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                        valueBefore(at, (instruction as TwoRegisterInstruction).registerB, budget - (index - at))
                    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> resultValue(at, budget - (index - at))
                    else -> VpnValue.Unknown
                }
            }
            if (addresses[at] in incoming) return VpnValue.Unknown
        }
        return VpnValue.Unknown
    }

    private fun resultValue(at: Int, budget: Int): VpnValue {
        if (at < 1 || addresses[at] in incoming) return VpnValue.Unknown
        val call = code[at - 1]
        val ref = call.methodReferenceOrNull() ?: return VpnValue.Unknown
        val args = call.invokeRegisters()
        if (ref.parameterTypes.isEmpty()) {
            if (ref.definingClass == "Ljava/net/NetworkInterface;" && ref.name in setOf("getName", "getDisplayName") && ref.returnType == "Ljava/lang/String;") return VpnValue.InterfaceName
            if (ref.definingClass == "Landroid/net/LinkProperties;" && ref.name == "getInterfaceName" && ref.returnType == "Ljava/lang/String;") return VpnValue.InterfaceName
            if (ref.definingClass == "Landroid/net/NetworkInfo;") {
                if (ref.name == "getType" && ref.returnType == "I") return VpnValue.NetworkType
                if (ref.name == "getTypeName" && ref.returnType == "Ljava/lang/String;") return VpnValue.NetworkTypeName
            }
        }
        if (ref.definingClass == "Landroid/net/ConnectivityManager;" && ref.name == "getNetworkInfo" &&
            ref.parameterTypes.map { it.toString() } == listOf("I") && ref.returnType == "Landroid/net/NetworkInfo;" && args.size == 2 &&
            valueBefore(at - 1, args[1], budget) == VpnValue.Integer(17)
        ) return VpnValue.VpnNetworkInfo
        if (ref.definingClass == "Ljava/lang/String;" && ref.name in setOf("toLowerCase", "toUpperCase") &&
            ref.returnType == "Ljava/lang/String;" && args.isNotEmpty()
        ) {
            return when (val input = valueBefore(at - 1, args[0], budget)) {
                VpnValue.InterfaceName, VpnValue.NetworkTypeName -> input
                else -> VpnValue.Unknown
            }
        }
        return VpnValue.Unknown
    }
}

private val tunnelToken = Regex("(?:tun|tap|ppp|wg|utun|ipsec|ip_vti|tailscale)[0-9]*")

internal fun isVpnNameComparison(ref: MethodReference, args: List<VpnValue>): Boolean {
    if (ref.returnType != "Z" || args.size < 2) return false
    val signature = ref.parameterTypes.map { it.toString() }
    val symmetric = (ref.definingClass == "Ljava/lang/String;" && ref.name in setOf("equals", "equalsIgnoreCase") &&
        signature.size == 1 && signature[0] in setOf("Ljava/lang/String;", "Ljava/lang/Object;")) ||
        (ref.definingClass == "Lkotlin/jvm/internal/Intrinsics;" && ref.name == "areEqual" && signature == listOf("Ljava/lang/Object;", "Ljava/lang/Object;"))
    val prefixOrContains = ref.definingClass == "Ljava/lang/String;" && ref.name in setOf("startsWith", "contains") &&
        signature.size == 1 && signature[0] in setOf("Ljava/lang/String;", "Ljava/lang/CharSequence;")
    if (!symmetric && !prefixOrContains) return false
    fun matches(source: VpnValue, token: VpnValue): Boolean {
        val text = (token as? VpnValue.Text)?.value?.lowercase(Locale.ROOT) ?: return false
        return when (source) {
            VpnValue.InterfaceName -> tunnelToken.matches(text)
            VpnValue.NetworkTypeName -> text == "vpn"
            else -> false
        }
    }
    return matches(args[0], args[1]) || (symmetric && matches(args[1], args[0]))
}
