package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.bin0culars.patches.reddit.layout.fullscreenreply.fail
import app.bin0culars.patches.reddit.layout.glassnav.orThrow
import app.bin0culars.patches.reddit.layout.navbareditor.hookCustomFeedsList
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_SIDEBAR
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/CustomFeedsDrawerRowPatch;"

internal fun Instruction.fieldReference(): FieldReference? =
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
    }.orThrow("Could not find Custom Feeds row field in $presenterType")
}

@Suppress("unused")
val customFeedsDrawerRowPatch =
    patch(
        name = "Custom Feeds sidebar row",
        description = "Adds an option to show Custom Feeds as its own collapsible section above Favorites in the sidebar, listing each of your custom feeds. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.NAVIGATION)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "custom_feeds_drawer_row",
                    section = NAVIGATION,
                    title = "Custom Feeds as its own section",
                    summary = "Moves Custom Feeds out of the Communities list into its own collapsible section above Favorites that lists each of your custom feeds. Open Custom Feeds once so the list can fill in.",
                    aiHint = "List your multireddits directly in the left drawer for one-tap access",
                    default = false,
                    group = NAV_SIDEBAR,
                ),
            )

            val rowField = findRowField()
            val presenterClass = CustomFeedsDrawerRowFingerprint.classDef
            val mutablePresenter = mutableClassDefBy(presenterClass)
            val builderMethod = mutablePresenter.methods.firstOrNull { method ->
                (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.returnType == "V" &&
                    method.parameterTypes.isEmpty() &&
                    findCommunityAddIndices(
                        method.implementation?.instructions?.toList().orEmpty(),
                        rowField,
                    ).isNotEmpty()
            }.orThrow("Could not find drawer list builder method in ${presenterClass.type}")

            val instructions = builderMethod.instructions.toList()
            val communityAddIndices = findCommunityAddIndices(instructions, rowField)
            if (communityAddIndices.isEmpty()) {
                fail("Could not find Communities List.add calls in ${builderMethod.name}")
            }

            val favoritesPrependIndex = (0 until instructions.size - 1).firstOrNull { i ->
                isRowFieldGet(instructions[i], rowField) && isCollectionsKtCall(instructions[i + 1])
            }.orThrow("Could not find Favorites prepend in ${builderMethod.name}")

            val favoritesCallIndex = (favoritesPrependIndex + 2 until instructions.size).firstOrNull { i ->
                isFavoritesSectionCall(instructions[i])
            }.orThrow("Could not find Favorites section call in ${builderMethod.name}")

            val favoritesCall = instructions[favoritesCallIndex].methodReference()
                .orThrow("Missing method reference at Favorites section call")

            val listReg = (instructions[favoritesCallIndex] as RegisterRangeInstruction).startRegister
            if (listReg <= 0 || listReg >= 16) {
                fail("Favorites list register out of range: v$listReg")
            }

            for (idx in communityAddIndices) {
                val regs = instructions[idx].registersUsed
                if (regs.size != 2 || regs[0] >= 16 || regs[1] >= 16) {
                    fail("Unexpected registers for List.add at $idx: $regs")
                }
                builderMethod.replaceInstruction(
                    idx,
                    "invoke-static { v${regs[0]}, v${regs[1]} }, $EXTENSION_CLASS->addToCommunities(Ljava/util/List;Ljava/lang/Object;)V",
                )
            }

            if (builderMethod.p0Register >= 16) {
                fail("Builder p0 register out of range: p0=${builderMethod.p0Register}")
            }
            val rowFieldRef = "${rowField.definingClass}->${rowField.name}:${rowField.type}"
            builderMethod.addInstructions(
                favoritesCallIndex,
                """
                    iget-object v0, p0, $rowFieldRef
                    invoke-static { v$listReg, v0, p0 }, $EXTENSION_CLASS->addSection(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V
                """.trimIndent(),
            )

            hookCustomFeedsList()
            installCustomFeedsSectionBridges(favoritesCall)
            hookClickMethod(mutablePresenter, builderMethod)
            hookCreateButton()
        }
    }
