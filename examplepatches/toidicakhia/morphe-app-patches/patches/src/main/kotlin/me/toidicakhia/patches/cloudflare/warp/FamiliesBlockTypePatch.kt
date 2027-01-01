package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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
    description = "Sets the initial 1.1.1.1 Families block type (none/malware/malware+adult) when no preference is stored, while leaving the DNS settings option switchable.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    val familiesBlockType by choiceOption(
        key = FAMILIES_OPTION_KEY,
        default = FAMILIES_MALWARE_ADULT,
        values = mapOf(
            "None" to FAMILIES_NONE,
            "Block malware" to FAMILIES_MALWARE,
            "Block malware + adult content" to FAMILIES_MALWARE_ADULT,
        ),
        title = "Families block type",
        description = "Initial value used when the Families block type preference is not stored yet; it can still be changed in DNS settings.",
        required = true,
    )

    execute {
        val enumField = FAMILIES_ENUM[familiesBlockType]
            ?: throw PatchException("$PATCH: unknown families block type $familiesBlockType")
        val enumType = "Lcom/cloudflare/app/domain/resolver/FamiliesBlockType;"
        val enumValue = "$enumType->$enumField:$enumType"

        // Seed the preference default from the constructor. The flowable lambda and
        // ResolverProvider reads stay untouched so DNS settings can switch the mode
        // and the resolver follows the stored preference.
        val storeClass = mutableClassDefBy("Lcom/cloudflare/app/domain/resolver/FamiliesBlockTypeStore;")
        val ctor = storeClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("$PATCH: FamiliesBlockTypeStore constructor not found")
        val instructions = ctor.implementation!!.instructions
        val defaultIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.opcode == Opcode.SGET_OBJECT &&
                instruction.reference.toString() == "$enumType->NONE:$enumType"
        }
        if (defaultIndex < 0) {
            throw PatchException("$PATCH: FamiliesBlockTypeStore default value not found")
        }
        val register = (instructions[defaultIndex] as OneRegisterInstruction).registerA
        ctor.replaceInstruction(defaultIndex, "sget-object v${register}, $enumValue")
    }
}
