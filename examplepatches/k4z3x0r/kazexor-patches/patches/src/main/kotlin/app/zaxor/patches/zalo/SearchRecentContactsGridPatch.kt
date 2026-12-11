/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private object RecentContactsStorageLimitFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = "I",
    filters = listOf(string("features@globalsearch@globalsearch_v3@recent_search@max_recent_contact")),
)

private object RecentContactsDisplayLimitFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("features@globalsearch@globalsearch_v3@recent_search@contact_shown")),
)

private object RecentContactSectionFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        val insns = method.implementation?.instructions
        if (insns == null) {
            false
        } else {
            var hasPrestateContactTitle = false
            var hasSetAdapter = false
            for (ins in insns) {
                when (ins.opcode) {
                    Opcode.SGET -> {
                        val f = (ins as ReferenceInstruction).reference as? FieldReference
                        if (f?.name == "global_search_tab_contact_prestate_contact") hasPrestateContactTitle = true
                    }
                    Opcode.INVOKE_VIRTUAL -> {
                        val m = (ins as ReferenceInstruction).reference as? MethodReference
                        if (m?.definingClass == "Landroidx/recyclerview/widget/RecyclerView;" && m.name == "setAdapter") {
                            hasSetAdapter = true
                        }
                    }
                    else -> {}
                }
            }
            hasPrestateContactTitle && hasSetAdapter
        }
    },
)

private fun Instruction.methodSignature(): String? {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})"
}

internal val searchRecentContactsGridPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SEARCH_RECENT_CONTACTS_GRID)
        check(RecentContactsStorageLimitFingerprint.matchAll(1..1).size == 1)
        check(RecentContactsDisplayLimitFingerprint.matchAll(1..1).size == 1)
        check(RecentContactSectionFingerprint.matchAll(1..1).size == 1)

        val storageLimit = RecentContactsStorageLimitFingerprint.method
        val storageCode = checkNotNull(storageLimit.implementation).instructions.toList()
        val returns = storageCode.indices.filter { storageCode[it].opcode == Opcode.RETURN }
        check(returns.isNotEmpty())
        for (index in returns.asReversed()) {
            val reg = (storageCode[index] as OneRegisterInstruction).registerA
            storageLimit.replaceInstruction(
                index,
                "invoke-static/range {v$reg .. v$reg}, $SEARCH_RECENT_CONTACTS_GRID->contactLimit(I)I",
            )
            storageLimit.addInstructions(index + 1, "move-result v$reg\nreturn v$reg")
        }

        val displayLimit = RecentContactsDisplayLimitFingerprint.method
        val displayCode = checkNotNull(displayLimit.implementation).instructions.toList()
        val displayKey = displayCode.indices.single {
            ((displayCode[it] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "features@globalsearch@globalsearch_v3@recent_search@contact_shown"
        }
        // Structurally resolve CollectionsKt.take(Iterable, int) -> List (zero hardcoded Kotlin stdlib class name).
        val takeIdx = (displayKey + 1 until displayCode.size).first { idx ->
            if (displayCode[idx].opcode != Opcode.INVOKE_STATIC) return@first false
            val ref = (displayCode[idx] as ReferenceInstruction).reference as? MethodReference ?: return@first false
            ref.returnType == "Ljava/util/List;" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;", "I")
        }
        val takeRef = (displayCode[takeIdx] as ReferenceInstruction).reference as MethodReference
        val takeCall = displayCode[takeIdx] as FiveRegisterInstruction
        val itemsReg = takeCall.registerC
        val countReg = takeCall.registerD
        check(itemsReg != countReg && displayCode[takeIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val resultReg = (displayCode[takeIdx + 1] as OneRegisterInstruction).registerA
        displayLimit.replaceInstruction(
            takeIdx,
            "invoke-static/range {v$countReg .. v$countReg}, $SEARCH_RECENT_CONTACTS_GRID->contactLimit(I)I",
        )
        displayLimit.replaceInstruction(takeIdx + 1, "move-result v$countReg")
        displayLimit.addInstructions(
            takeIdx + 2,
            """
                invoke-static {v$itemsReg, v$countReg}, $takeRef
                move-result-object v$resultReg
            """.trimIndent(),
        )

        val rvCls = classDefBy("Landroidx/recyclerview/widget/RecyclerView;")
        val layoutManagerDesc = rvCls.methods.single {
            it.name == "setLayoutManager" && it.parameterTypes.size == 1 && it.returnType == "V"
        }.parameterTypes.single().toString()
        bakeStringStub(
            SEARCH_RECENT_CONTACTS_GRID,
            "bakedLayoutManagerClassName",
            layoutManagerDesc.removePrefix("L").removeSuffix(";").replace('/', '.'),
        )

        val section = RecentContactSectionFingerprint.method
        val sectionType = section.definingClass
        val setup = checkNotNull(section.implementation).instructions.toList()
        val adapterCall = setup.single { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@single false
            ref.definingClass == "Landroidx/recyclerview/widget/RecyclerView;" &&
                ref.name == "setAdapter" &&
                ref.parameterTypes.size == 1 &&
                ref.returnType == "V"
        } as FiveRegisterInstruction
        val decorIdx = setup.indices.single { idx ->
            val ref = (setup[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@single false
            ref.definingClass == "Landroidx/recyclerview/widget/RecyclerView;" &&
                ref.name != "setAdapter" &&
                ref.name != "setLayoutManager" &&
                ref.returnType == "V" &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString().startsWith("Landroidx/recyclerview/widget/") &&
                (setup[idx] as? FiveRegisterInstruction)?.registerC == adapterCall.registerC
        }
        val decorRef = (setup[decorIdx] as ReferenceInstruction).reference as MethodReference
        bakeStringStub(
            SEARCH_RECENT_CONTACTS_GRID,
            "bakedDecorationClassName",
            decorRef.parameterTypes.single().toString().removePrefix("L").removeSuffix(";").replace('/', '.'),
        )
        bakeStringStub(SEARCH_RECENT_CONTACTS_GRID, "bakedDecorationMethodName", decorRef.name)
        val decorCall = setup[decorIdx] as FiveRegisterInstruction
        check(decorCall.registerC == adapterCall.registerC)
        section.replaceInstruction(
            decorIdx,
            "invoke-static {v${decorCall.registerC}, v${decorCall.registerD}, v${adapterCall.registerD}}, " +
                "$SEARCH_RECENT_CONTACTS_GRID->install(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // Structurally resolve tile adapter field on sectionType and its onCreateViewHolder (zero R8 pins).
        val sectionClassDef = classDefBy(sectionType)
        val (sectionAdapterField, tileAdapterType, tileMethodName, tileReturnType) = sectionClassDef.fields.mapNotNull { field ->
            val cls = classDefByOrNull(field.type) ?: return@mapNotNull null
            val creator = cls.methods.singleOrNull { m ->
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/ViewGroup;", "I") &&
                    m.returnType.startsWith("Landroidx/recyclerview/widget/") &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.SGET &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.name ==
                            "layout_global_search_contact_horizontal_item"
                    } == true
            } ?: return@mapNotNull null
            listOf(field.name, cls.type, creator.name, creator.returnType)
        }.single()

        // Structurally resolve the outer RecyclerView.Adapter onBindViewHolder handling sectionType.
        val bindingMatches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { cls ->
            for (m in cls.methods) {
                if (m.returnType != "V" || m.parameterTypes.size != 2) continue
                if (!m.parameterTypes[0].toString().startsWith("Landroidx/recyclerview/widget/")) continue
                if (m.parameterTypes[1].toString() != "I") continue
                val insns = m.implementation?.instructions ?: continue
                val castsSection = insns.any { ins ->
                    ins.opcode == Opcode.CHECK_CAST &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == sectionType
                }
                val readsSectionAdapter = insns.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                            f.definingClass == sectionType &&
                                f.name == sectionAdapterField &&
                                f.type == tileAdapterType
                        } == true
                }
                if (castsSection && readsSectionAdapter) {
                    bindingMatches += Triple(cls.type, m.name, m.parameterTypes.map(CharSequence::toString))
                }
            }
        }
        val (bindingClassType, bindingMethodName, bindingParamTypes) = bindingMatches.single()
        val binding = mutableClassDefBy(bindingClassType).methods.single {
            it.name == bindingMethodName &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == bindingParamTypes
        }
        val binds = checkNotNull(binding.implementation).instructions.toList()
        // Scope strictly to the sectionType branch so sibling ViewHolder submitList() calls never collide.
        val castIdx = binds.indices.single { idx ->
            binds[idx].opcode == Opcode.CHECK_CAST &&
                ((binds[idx] as ReferenceInstruction).reference as? TypeReference)?.type == sectionType
        }
        val branchEndIdx = (castIdx + 1 until binds.size).first { binds[it].opcode == Opcode.RETURN_VOID }
        val adapterLoadIdx = (castIdx + 1 until branchEndIdx).single { idx ->
            binds[idx].opcode == Opcode.IGET_OBJECT &&
                ((binds[idx] as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                    f.definingClass == sectionType &&
                        f.name == sectionAdapterField &&
                        f.type == tileAdapterType
                } == true
        }
        val adapterReg = (binds[adapterLoadIdx] as TwoRegisterInstruction).registerA
        val submitIdx = (adapterLoadIdx + 1 until branchEndIdx).single { index ->
            if (binds[index].opcode != Opcode.INVOKE_VIRTUAL) return@single false
            val call = binds[index] as? FiveRegisterInstruction ?: return@single false
            if (call.registerC != adapterReg) return@single false
            val ref = (binds[index] as ReferenceInstruction).reference as? MethodReference ?: return@single false
            val prevField = (binds.getOrNull(index - 1) as? ReferenceInstruction)?.reference as? FieldReference
            ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                binds.getOrNull(index - 1)?.opcode == Opcode.IGET_OBJECT &&
                prevField?.type == "Ljava/util/List;"
        }
        val submitRef = (binds[submitIdx] as ReferenceInstruction).reference as MethodReference
        val submitCall = binds[submitIdx] as FiveRegisterInstruction
        val listReg = submitCall.registerD
        binding.replaceInstruction(
            submitIdx,
            "invoke-static/range {v$listReg .. v$listReg}, $SEARCH_RECENT_CONTACTS_GRID->firstTen(Ljava/util/List;)Ljava/util/List;",
        )
        binding.addInstructions(
            submitIdx + 1,
            """
                move-result-object v$listReg
                invoke-virtual {v${submitCall.registerC}, v$listReg}, $submitRef
            """.trimIndent(),
        )

        val tile = mutableClassDefBy(tileAdapterType).methods.single {
            it.name == tileMethodName &&
                it.returnType == tileReturnType &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/ViewGroup;", "I")
        }
        val tiles = checkNotNull(tile.implementation).instructions.toList()
        val inflateIdx = tiles.indices.single {
            tiles[it].methodSignature() == "Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)"
        }
        check(tiles[inflateIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val viewReg = (tiles[inflateIdx + 1] as OneRegisterInstruction).registerA
        check(tile.implementation!!.registerCount <= 16)
        tile.addInstructions(
            inflateIdx + 2,
            "invoke-static {p0, v$viewReg}, $SEARCH_RECENT_CONTACTS_GRID->fitTile(Ljava/lang/Object;Landroid/view/View;)V",
        )

        registerHooks(PatchId.SEARCH_RECENT_CONTACTS_GRID, storageLimit, displayLimit, section, binding, tile)
        attachZaxorSettings("attachSearchContactsGrid")
    }
}
