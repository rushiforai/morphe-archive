package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/CustomFeedsDrawerRowPatch;"

private fun Instruction.fieldReference(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.methodReference(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun isRowFieldGet(
    instruction: Instruction,
    rowField: FieldReference,
): Boolean =
    instruction.opcode == Opcode.IGET_OBJECT &&
        instruction.fieldReference()?.let { ref ->
            ref.definingClass == rowField.definingClass &&
                ref.name == rowField.name &&
                ref.type == rowField.type
        } == true

private fun isListAdd(instruction: Instruction): Boolean =
    instruction.opcode == Opcode.INVOKE_INTERFACE &&
        instruction.methodReference()?.let { ref ->
            ref.definingClass == "Ljava/util/List;" &&
                ref.name == "add" &&
                ref.returnType == "Z" &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/Object;"
        } == true

private fun isCollectionsKtCall(instruction: Instruction): Boolean {
    if (instruction.opcode != Opcode.INVOKE_STATIC) return false
    return instruction.methodReference()?.definingClass == "Lkotlin/collections/CollectionsKt;"
}

private fun isFavoritesSectionCall(instruction: Instruction): Boolean =
    instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
        (instruction as? RegisterRangeInstruction)?.registerCount == 6 &&
        instruction.methodReference()?.let { ref ->
            ref.parameterTypes.size >= 2 &&
                ref.parameterTypes[0].toString() == "Ljava/util/List;" &&
                ref.parameterTypes[1].toString() == "Ljava/util/Collection;"
        } == true

private fun findCommunityAddIndices(
    instructions: List<Instruction>,
    rowField: FieldReference,
): List<Int> =
    (1 until instructions.size).filter { i ->
        isListAdd(instructions[i]) && isRowFieldGet(instructions[i - 1], rowField)
    }

private fun findRowField(): FieldReference {
    val presenterType = CustomFeedsDrawerRowFingerprint.classDef.type
    val matchIndex = CustomFeedsDrawerRowFingerprint.instructionMatches.first().index
    val instructions = CustomFeedsDrawerRowFingerprint.method.instructions

    return instructions.drop(matchIndex + 1).firstNotNullOfOrNull { instr ->
        if (instr.opcode == Opcode.IPUT_OBJECT) {
            instr.fieldReference()?.takeIf { it.definingClass == presenterType }
        } else {
            null
        }
    } ?: throw PatchException("Could not find Custom Feeds row field in $presenterType")
}

@Suppress("unused")
val customFeedsDrawerRowPatch =
    patch(
        name = "Custom Feeds sidebar row",
        description = "Adds an option to show Custom Feeds as its own row above Favorites in the sidebar instead of at the end of Communities. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "custom_feeds_drawer_row",
                    section = NAVIGATION,
                    title = "Custom Feeds as its own row",
                    summary = "Moves Custom Feeds out of the Communities list in the sidebar to its own row above Favorites, so you don't have to scroll past every community.",
                    default = false,
                ),
            )

            val rowField = findRowField()
            val presenterClass = CustomFeedsDrawerRowFingerprint.classDef
            val builderMethod = mutableClassDefBy(presenterClass).methods.firstOrNull { method ->
                (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.returnType == "V" &&
                    method.parameterTypes.isEmpty() &&
                    findCommunityAddIndices(
                        method.implementation?.instructions?.toList().orEmpty(),
                        rowField,
                    ).isNotEmpty()
            } ?: throw PatchException("Could not find drawer list builder method in ${presenterClass.type}")

            val instructions = builderMethod.instructions.toList()
            val communityAddIndices = findCommunityAddIndices(instructions, rowField)
            if (communityAddIndices.isEmpty()) {
                throw PatchException("Could not find Communities List.add calls in ${builderMethod.name}")
            }

            val favoritesPrependIndex = (0 until instructions.size - 1).firstOrNull { i ->
                isRowFieldGet(instructions[i], rowField) && isCollectionsKtCall(instructions[i + 1])
            } ?: throw PatchException("Could not find Favorites prepend in ${builderMethod.name}")

            val favoritesCallIndex = (favoritesPrependIndex + 2 until instructions.size).firstOrNull { i ->
                isFavoritesSectionCall(instructions[i])
            } ?: throw PatchException("Could not find Favorites section call in ${builderMethod.name}")

            val listReg = (instructions[favoritesCallIndex] as RegisterRangeInstruction).startRegister
            if (listReg <= 0 || listReg >= 16) {
                throw PatchException("Favorites list register out of range: v$listReg")
            }

            for (idx in communityAddIndices) {
                val regs = instructions[idx].registersUsed
                if (regs.size != 2 || regs[0] >= 16 || regs[1] >= 16) {
                    throw PatchException("Unexpected registers for List.add at $idx: $regs")
                }
                builderMethod.replaceInstruction(
                    idx,
                    "invoke-static { v${regs[0]}, v${regs[1]} }, $EXTENSION_CLASS->addToCommunities(Ljava/util/List;Ljava/lang/Object;)V",
                )
            }

            val rowFieldRef = "${rowField.definingClass}->${rowField.name}:${rowField.type}"
            builderMethod.addInstructions(
                favoritesCallIndex,
                """
                    iget-object v0, p0, $rowFieldRef
                    invoke-static { v$listReg, v0 }, $EXTENSION_CLASS->addStandaloneRow(Ljava/util/List;Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }
    }
