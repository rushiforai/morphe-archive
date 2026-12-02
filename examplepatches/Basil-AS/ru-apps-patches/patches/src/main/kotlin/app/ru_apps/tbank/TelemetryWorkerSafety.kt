package app.ru_apps.tbank

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal data class TelemetrySkipResult(val type: String, val constructorOwner: String)

/** Only reproduce an unambiguous terminal construction already present in the stock method. */
internal fun findTelemetrySkipResult(instructions: List<Instruction>): TelemetrySkipResult {
    val candidates = instructions.windowed(3).mapNotNull { (allocation, initialization, result) ->
        if (allocation.opcode != Opcode.NEW_INSTANCE || result.opcode != Opcode.RETURN_OBJECT ||
            initialization.opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)) {
            return@mapNotNull null
        }
        val type = ((allocation as? ReferenceInstruction)?.reference as? TypeReference)?.type
            ?: return@mapNotNull null
        val constructor = (initialization as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@mapNotNull null
        if (constructor.name != "<init>" || constructor.parameterTypes.isNotEmpty() || constructor.returnType != "V") {
            return@mapNotNull null
        }
        val register = (allocation as? OneRegisterInstruction)?.registerA ?: return@mapNotNull null
        val receiver = when (initialization) {
            is FiveRegisterInstruction -> initialization.registerC.takeIf { initialization.registerCount == 1 }
            is RegisterRangeInstruction -> initialization.startRegister.takeIf { initialization.registerCount == 1 }
            else -> null
        }
        if (receiver != register || (result as? OneRegisterInstruction)?.registerA != register) {
            return@mapNotNull null
        }
        TelemetrySkipResult(type, constructor.definingClass)
    }
    return candidates.singleOrNull() ?: throw PatchException(
        "Disable telemetry worker: expected one stock terminal skip-result construction, found ${candidates.size}; " +
            "refusing to guess an obfuscated Result class or constructor",
    )
}
