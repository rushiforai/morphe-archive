package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption

private const val PATCH = "Force Families block type"
private const val FAMILIES_OPTION_KEY = "familiesBlockType"
private const val FAMILIES_NONE = "none"
private const val FAMILIES_MALWARE = "block_malware"
private const val FAMILIES_MALWARE_ADULT = "block_malware_adult"

private val FAMILIES_ENUM = mapOf(
    FAMILIES_NONE to "NONE",
    FAMILIES_MALWARE to "BLOCK_MALWARE",
    FAMILIES_MALWARE_ADULT to "BLOCK_MALWARE_ADULT",
)

@Suppress("unused")
val familiesBlockTypePatch = patch(
    name = PATCH,
    description = "Forces the 1.1.1.1 Families block type (none/malware/malware+adult) across resolver routing and the stored preference.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)

    val familiesBlockType by choiceOption(
        key = FAMILIES_OPTION_KEY,
        default = FAMILIES_MALWARE_ADULT,
        values = mapOf(
            "None" to FAMILIES_NONE,
            "Block malware" to FAMILIES_MALWARE,
            "Block malware + adult content" to FAMILIES_MALWARE_ADULT,
        ),
        title = "Families block type",
        description = "Value emitted by the FamiliesBlockTypeStore flowable and used for resolver routing.",
        required = true,
    )

    execute {
        val enumField = FAMILIES_ENUM[familiesBlockType]
            ?: throw PatchException("$PATCH: unknown families block type $familiesBlockType")
        val enumType = "Lcom/cloudflare/app/domain/resolver/FamiliesBlockType;"
        val enumValue = "$enumType->$enumField:$enumType"

        // 1. Force the flowable lambda to report the chosen type.
        val storeClass = mutableClassDefBy("Lcom/cloudflare/app/domain/resolver/FamiliesBlockTypeStore;")
        val lambdaClass = mutableClassDefBy(
            "Lcom/cloudflare/app/domain/resolver/FamiliesBlockTypeStore\$familiesBlockTypeFlowable\$1;",
        )
        val flowableLambda = lambdaClass.methods.firstOrNull {
            it.name == "invoke" &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Ljava/lang/Object;"
        } ?: throw PatchException("$PATCH: FamiliesBlockTypeStore flowable lambda not found")
        flowableLambda.addInstructions(
            0,
            "sget-object p1, $enumValue\nreturn-object p1",
        )

        // 2. Force the preference default written in the constructor.
        val ctor = storeClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("$PATCH: FamiliesBlockTypeStore constructor not found")
        val defaultIndex = ctor.implementation!!.instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString() == enumValue
        }
        if (defaultIndex >= 0) {
            // Already the chosen value.
        } else {
            val noneValue = "$enumType->NONE:$enumType"
            val noneIndex = ctor.implementation!!.instructions.indexOfFirst { instruction ->
                instruction is ReferenceInstruction &&
                    instruction.reference.toString() == noneValue
            }
            if (noneIndex < 0) {
                throw PatchException("$PATCH: FamiliesBlockTypeStore default value not found")
            }
            ctor.replaceInstruction(noneIndex, "sget-object v0, $enumValue")
        }

        // 3. Force both resolver-routing reads in ResolverProvider.
        val providerClass = mutableClassDefBy("Lcom/cloudflare/app/domain/resolver/ResolverProvider;")
        val readIndices = mutableListOf<Pair<app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, Int>>()
        for (method in providerClass.methods) {
            val instructions = method.implementation?.instructions ?: continue
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.CHECK_CAST &&
                    instruction is ReferenceInstruction &&
                    instruction.reference.toString() == enumType
                ) {
                    readIndices += method to index
                }
            }
        }
        if (readIndices.isEmpty()) {
            throw PatchException("$PATCH: ResolverProvider FamiliesBlockType reads not found")
        }
        for ((method, index) in readIndices.sortedByDescending { it.second }) {
            method.addInstructions(index + 1, "sget-object v0, $enumValue")
        }
    }
}
