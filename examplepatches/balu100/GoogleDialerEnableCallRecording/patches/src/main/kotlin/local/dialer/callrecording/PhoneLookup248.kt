package local.dialer.callrecording

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val originalAuthority = "$ORIGINAL_PHONE_PACKAGE.phonelookuphistory"
private const val cloneAuthority = "$CLONED_PHONE_PACKAGE.phonelookuphistory"
private const val lookupProvider = "Lcom/android/dialer/phonelookup/database/PhoneLookupHistoryContentProvider;"

internal val phoneLookup248 = bytecodePatch(
    description = "Point the 248 comparison clone at its own private lookup history provider.",
    default = false,
) {
    execute {
        requireOriginalPhone248()
        val definitions = classDefByStrings(originalAuthority)
        val provider = definitions.single { it.type == lookupProvider }
        val contract = definitions.single { it.type != lookupProvider }
        val providerMethod = provider.methods.single {
            it.returnType == "I" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;")
        }
        val contractMethod = contract.methods.single { it.name == "<clinit>" }
        fun reference(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
            (instruction as? ReferenceInstruction)?.reference
        val expected = listOf(
            Triple(providerMethod, originalAuthority, "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"),
            Triple(contractMethod, "content://$originalAuthority", "Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;"),
            Triple(contractMethod, originalAuthority, "Lahga;-><init>(Ljava/lang/String;)V"),
        )
        val edits = expected.map { (method, literal, expectedUse) ->
            val instructions = method.implementation?.instructions?.toList()
                ?: throw PatchException("Missing Phone lookup URI implementation")
            val index = instructions.indices.single {
                (reference(instructions[it]) as? StringReference)?.string == literal
            }
            if ((instructions.getOrNull(index + 1)?.let(::reference) as? MethodReference)?.toString() != expectedUse) {
                throw PatchException("Unexpected lookup authority use")
            }
            val instruction = instructions[index]
            val register = (instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unexpected lookup authority register")
            val replacement = ImmutableStringReference(literal.replace(originalAuthority, cloneAuthority))
            val builder = when (instruction.opcode) {
                Opcode.CONST_STRING -> BuilderInstruction21c(Opcode.CONST_STRING, register, replacement)
                Opcode.CONST_STRING_JUMBO -> BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, replacement)
                else -> throw PatchException("Unexpected lookup authority instruction")
            }
            Triple(method, index, builder)
        }
        edits.forEach { (method, index, instruction) ->
            val mutable = mutableClassDefBy(method.definingClass).methods.single {
                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
            }
            mutable.replaceInstruction(index, instruction)
        }
    }
}
