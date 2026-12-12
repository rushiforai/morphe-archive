package app.sjshb57.patches.vomic.privacy

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.replaceBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

@Suppress("unused")
val disableAdvertisingIdPatch = patch(
    name = "Disable Advertising ID",
    description = "Disables Huawei and Honor advertising ID access while preserving the original error callbacks.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Privacy")
    execute {
        val providers = setOf("Lcom/hihonor/ads/identifier/AdvertisingIdClient;", "Lcom/huawei/hms/ads/identifier/AdvertisingIdClient;")
        val matches = mutableMapOf<String, Pair<ClassDef, Method>>()
        classDefForEach { clazz ->
            clazz.methods.forEach methodLoop@ { method ->
                val instructions = method.instructionsOrNull ?: return@methodLoop
                val provider = instructions.mapNotNull { it.getReference<MethodReference>() }
                    .singleOrNull { it.name == "getAdvertisingIdInfo" && it.definingClass in providers } ?: return@methodLoop
                if (instructions.any { it.getReference<StringReference>()?.string ==
                        "User has disabled advertising identifier" }) {
                    check(matches.put(provider.definingClass, clazz to method) == null)
                }
            }
        }
        check(matches.keys == providers)
        matches.values.forEach { (classDef, originalMethod) ->
            val clazz = mutableClassDefBy(classDef)
            val method = clazz.methods.single {
                it.name == originalMethod.name && it.returnType == "V" && it.parameterTypes.size == 1 &&
                    it.parameterTypes.map { p -> p.toString() } == originalMethod.parameterTypes.map { p -> p.toString() }
            }
            val body = method.implementation!!
            val instructions = body.instructions
            val index = instructions.indices.single {
                instructions[it].getReference<StringReference>()?.string == "User has disabled advertising identifier"
            }
            val error = instructions.subList(index - 1, index + 4)
            check(error[0].opcode == Opcode.NEW_INSTANCE && error[1].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
                error[2].opcode == Opcode.INVOKE_DIRECT && error[4].opcode == Opcode.RETURN_VOID)
            check(error[3].opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_DIRECT))
            clazz.replaceBody(method, ImmutableMethodImplementation(body.registerCount, error, emptyList(), emptyList()))
            val supported = clazz.methods.single { it.name == "supported" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
            clazz.replaceBody(supported, ImmutableMethodImplementation(supported.implementation!!.registerCount,
                listOf(BuilderInstruction11n(Opcode.CONST_4, 0, 0), BuilderInstruction11x(Opcode.RETURN, 0)), emptyList(), emptyList()))
        }
    }
}
