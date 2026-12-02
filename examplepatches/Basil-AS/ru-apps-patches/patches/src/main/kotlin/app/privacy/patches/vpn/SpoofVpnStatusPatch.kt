// Informed by Basil-AS/AppPrism's argument-aware evidence methodology.
package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

internal const val VPN_RUNTIME = "Lapp/privacy/morphe/VpnMask;"

internal val vpnRuntimePatch = bytecodePatch {
    extendWith("extensions/privacy.mpe")
}

internal enum class VpnEditKind { TRANSPORT, CAPABILITY, INTERFACE_COMPARISON, LEGACY_COMPARISON, LEGACY_CONNECTED }
internal data class VpnEdit(val index: Int, val kind: VpnEditKind, val replacement: String? = null, val takeBranch: Boolean = false)

/** Planning never mutates source instructions, so all evidence uses the original method. */
internal fun Method.vpnStatusEdits(): List<VpnEdit> {
    if (definingClass.startsWith("Lapp/privacy/morphe/")) return emptyList()
    val instructions = instructionsOrNull?.toList() ?: return emptyList()
    val hasLegacyType = instructions.any {
        it.methodReferenceOrNull()?.let { ref ->
            ref.definingClass == "Landroid/net/NetworkInfo;" && ref.name == "getType"
        } == true
    } && !definingClass.startsWith("Lorg/webrtc/") && !definingClass.startsWith("Lorg/chromium/")
    val flow by lazy { VpnInstructionFlow(this, instructions) }
    val edits = mutableListOf<VpnEdit>()
    instructions.forEachIndexed { index, instruction ->
        val reference = instruction.methodReferenceOrNull()
        if (reference != null) {
            if (reference.definingClass == "Landroid/net/NetworkCapabilities;" &&
                reference.parameterTypes.map { it.toString() } == listOf("I") && reference.returnType == "Z" &&
                reference.name in setOf("hasTransport", "hasCapability") &&
                instruction.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
            ) {
                // Same registers and invoke width. The wrapper checks the actual argument,
                // including dynamic values, and delegates every non-VPN value to Android.
                val target = "$VPN_RUNTIME->${reference.name}(Landroid/net/NetworkCapabilities;I)Z"
                edits += VpnEdit(index, if (reference.name == "hasTransport") VpnEditKind.TRANSPORT else VpnEditKind.CAPABILITY,
                    instruction.staticInvoke(target))
                return@forEachIndexed
            }
            val result = instructions.getOrNull(index + 1) as? OneRegisterInstruction
            if (result?.opcode != Opcode.MOVE_RESULT) return@forEachIndexed
            if (reference.definingClass !in setOf("Ljava/lang/String;", "Lkotlin/jvm/internal/Intrinsics;", "Landroid/net/NetworkInfo;")) return@forEachIndexed
            val args = instruction.invokeRegisters()
            if (isVpnNameComparison(reference, args.map { flow.valueBefore(index, it) })) {
                edits += VpnEdit(index + 1, VpnEditKind.INTERFACE_COMPARISON, intConstant(result.registerA))
            } else if (reference.definingClass == "Landroid/net/NetworkInfo;" &&
                reference.name in setOf("isConnected", "isConnectedOrConnecting", "isAvailable") &&
                reference.parameterTypes.isEmpty() && reference.returnType == "Z" &&
                args.size == 1 && flow.valueBefore(index, args.single()) == VpnValue.VpnNetworkInfo
            ) {
                edits += VpnEdit(index + 1, VpnEditKind.LEGACY_CONNECTED, intConstant(result.registerA))
            }
        } else if (hasLegacyType && instruction.opcode in setOf(Opcode.IF_EQ, Opcode.IF_NE) && instruction is TwoRegisterInstruction) {
            val left = flow.valueBefore(index, instruction.registerA)
            val right = flow.valueBefore(index, instruction.registerB)
            if ((left == VpnValue.NetworkType && right == VpnValue.Integer(17)) ||
                (right == VpnValue.NetworkType && left == VpnValue.Integer(17))
            ) {
                // Only the explicit TYPE_VPN test, not the object's type or its type switch.
                edits += VpnEdit(index, VpnEditKind.LEGACY_COMPARISON, takeBranch = instruction.opcode == Opcode.IF_NE)
            }
        }
    }
    return edits
}

internal fun MutableMethod.applyVpnStatusEdits(edits: List<VpnEdit>) {
    // Every edit replaces one instruction; no new registers or shifted indices.
    edits.forEach { edit ->
        when {
            edit.replacement != null -> replaceInstruction(edit.index, edit.replacement)
            edit.takeBranch -> {
                val branch = implementation!!.instructions.elementAt(edit.index) as BuilderOffsetInstruction
                replaceInstruction(edit.index, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
            }
            else -> replaceInstruction(edit.index, "nop")
        }
    }
}

@Suppress("unused")
val spoofVpnStatusPatch = bytecodePatch(
    name = "Spoof VPN status",
    description = "Masks TRANSPORT_VPN and NOT_VPN through typed runtime guards, plus proven " +
        "legacy/type and tunnel-name comparisons. Preserves other transports, DNS, routes, " +
        "interface enumeration and callbacks. Native, reflective and server-side detection is not covered.",
    default = false,
) {
    dependsOn(vpnRuntimePatch)
    execute {
        val counts = VpnEditKind.entries.associateWith { 0 }.toMutableMap()
        classDefForEach { classDef ->
            val planned = classDef.methods.mapNotNull { method ->
                method.vpnStatusEdits().takeIf { it.isNotEmpty() }?.let { method to it }
            }
            if (planned.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            planned.forEach { (original, edits) ->
                val method = mutable.methods.single {
                    it.name == original.name && it.parameterTypes == original.parameterTypes && it.returnType == original.returnType
                }
                method.applyVpnStatusEdits(edits)
                edits.forEach { counts[it.kind] = counts.getValue(it.kind) + 1 }
            }
        }
        println("Spoof VPN status: " + counts.entries.joinToString { "${it.key.name.lowercase()}=${it.value}" })
    }
}
