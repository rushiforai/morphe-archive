package app.sjshb57.patches.batteryguru.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Changes local subscription plan flags and subscription state.",
    default = true
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Misc")
    execute {
        val plan = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            strings = listOf("SubscriptionPlan(productId=", ", isOneDay=", ", isFortyEightHour=", ", isPurchased="),
        ).matchAll().single().classDef
        val constructor = plan.methods.single {
            val parameters = it.parameterTypes.map { type -> type.toString() }
            it.name == "<init>" && parameters.size == 8 &&
                parameters.take(4) == listOf("Ljava/lang/String;", "I", "Ljava/lang/Integer;", "F") &&
                parameters[4].startsWith("L") && parameters.takeLast(3) == listOf("Z", "Z", "Z")
        }
        val code = constructor.implementation!!.instructions
        val stores = code.indices.filter { index ->
            val instruction = code[index]
            val field = instruction.getReference<FieldReference>()
            instruction.opcode == Opcode.IPUT_BOOLEAN && field != null && field.definingClass == plan.type && field.type == "Z"
        }
        check(stores.size == 3)
        stores.asReversed().forEach { index ->
            val register = code[index].registersUsed.first()
            constructor.addInstructions(index, "const/4 v$register, 0x1")
        }

        val subscriptions = Fingerprint(
            name = "<init>",
            strings = listOf("one_month_subscription", "one_year_subscription", "one_week_subscription"),
        ).matchAll().single().classDef
        val setter = subscriptions.methods.single { method ->
            val instructions = method.instructionsOrNull?.toList()
            val field = instructions?.getOrNull(0)?.getReference<FieldReference>()
            val call = instructions?.getOrNull(1)?.getReference<MethodReference>()
            method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Boolean;") &&
                instructions?.size == 3 && instructions[0].opcode == Opcode.IGET_OBJECT &&
                instructions[1].opcode == Opcode.INVOKE_VIRTUAL && instructions[2].opcode == Opcode.RETURN_VOID &&
                field != null && call != null && field.definingClass == subscriptions.type &&
                field.type == call.definingClass && call.returnType == "V" &&
                call.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;")
        }
        val callRegisters = setter.implementation!!.instructions[1].registersUsed
        check(callRegisters.size == 2)
        setter.addInstructions(0, "sget-object v${callRegisters[1]}, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
    }
}
