package com.nmnvan.patches.thescore.leagues

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.nmnvan.patches.thescore.settings.settingsPatch
import com.nmnvan.patches.thescore.shared.Constants.COMPATIBILITY_THESCORE
import com.nmnvan.patches.thescore.shared.Constants.EXTENSION_PACKAGE
import com.nmnvan.patches.thescore.shared.addInstructionsAtControlFlowLabel
import com.nmnvan.patches.thescore.shared.resourceReference
import com.nmnvan.patches.thescore.shared.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/patches/LeaguesScreenPatch;"

// theScore serves one of two league pickers, chosen by remote flag
// "com.thescore.leagues_menu_redesign_v2": the redesigned (Compose) one, or the old list.

// region Redesigned league picker.

/**
 * LeagueMenuLayout(sections=…): the sections the redesigned picker shows, in order.
 */
internal object LeagueMenuLayoutToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("LeagueMenuLayout(sections="),
)

/**
 * getId() of the Top Leagues section. The extension identifies sections by calling getId().
 */
internal object TopLeaguesSectionIdFingerprint : Fingerprint(
    name = "getId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("top_leagues"),
)

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isConstructorOf(type: String) = opcode == Opcode.INVOKE_DIRECT &&
    methodReference()?.let { it.name == "<init>" && it.definingClass == type } == true

/** toImmutableList(Iterable): the immutable list type is obfuscated. */
private fun Instruction.isToImmutableList(immutableListType: String) = opcode == Opcode.INVOKE_STATIC &&
    methodReference()?.let {
        it.returnType == immutableListType &&
            it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Iterable;")
    } == true

// endregion

/**
 * Old league picker, LeaguesMenuTransformer: builds the "Spotlight" header plus one row per
 * spotlight, or an empty list when there are none.
 */
internal object SpotlightSectionFingerprint : Fingerprint(
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Ljava/util/ArrayList;", "L"),
    filters = listOf(resourceReference(ResourceType.STRING, "spotlight_text_redesign")),
)

@Suppress("unused")
val leaguesTabPatch = bytecodePatch(
    name = "Hide Leagues tab sections",
    description = "Adds options in Morphe Settings to hide the Spotlight and Top Leagues sections on the Leagues tab.",
    default = true
) {
    compatibleWith(COMPATIBILITY_THESCORE)

    dependsOn(settingsPatch)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        // region Redesigned league picker.

        // Fails here if sections can no longer be identified by getId().
        TopLeaguesSectionIdFingerprint.method

        val layoutType = LeagueMenuLayoutToStringFingerprint.originalClassDef.type
        val sectionListType = LeagueMenuLayoutToStringFingerprint.originalClassDef.methods
            .single { it.name == "<init>" }.parameterTypes.single().toString()

        // Every method that builds a layout: the picker itself, and its search results.
        val builders = buildList {
            classDefForEach { classDef ->
                classDef.methods.forEach { method ->
                    if (method.implementation?.instructions?.any { it.isConstructorOf(layoutType) } == true) {
                        add(classDef.type to method)
                    }
                }
            }
        }
        if (builders.isEmpty()) throw PatchException("League picker layout builder not found")

        builders.forEach { (classType, original) ->
            mutableClassDefBy(classType).methods.single { method ->
                method.name == original.name &&
                    method.returnType == original.returnType &&
                    method.parameterTypes.map { it.toString() } == original.parameterTypes.map { it.toString() }
            }.apply {
                val instructions = implementation!!.instructions.toList()
                instructions.indices.filter { instructions[it].isConstructorOf(layoutType) }.asReversed().forEach { constructorIndex ->
                    // new LeagueMenuLayout(toImmutableList(sections)): filter the sections.
                    val convertIndex = (constructorIndex - 1 downTo 0)
                        .firstOrNull { instructions[it].isToImmutableList(sectionListType) }
                        ?: throw PatchException("League picker section list not found in $classType")
                    val sections = getInstruction<FiveRegisterInstruction>(convertIndex).registerC

                    addInstructionsAtControlFlowLabel(
                        convertIndex,
                        """
                            invoke-static/range { v$sections .. v$sections }, $EXTENSION_CLASS->filterSections(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$sections
                        """
                    )
                }
            }
        }

        // endregion

        // region Old league picker. An empty list is the app's own "nothing to show" result.

        SpotlightSectionFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->hideSpotlight()Z
                move-result v0
                if-eqz v0, :show
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                return-object v0
                :show
                nop
            """
        )

        // endregion
    }
}
