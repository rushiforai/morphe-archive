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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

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
    definingClass = "Lecl;",
    name = "<init>",
    parameters = listOf("Lun1;", "Llvb;"),
    returnType = "V",
)

private object RecentContactBindingFingerprint : Fingerprint(
    definingClass = "Lwub;",
    name = "D",
    parameters = listOf("Landroidx/recyclerview/widget/o;", "I"),
    returnType = "V",
)

private object RecentContactTileFingerprint : Fingerprint(
    definingClass = "Lytb;",
    name = "F",
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    returnType = "Landroidx/recyclerview/widget/o;",
)

private fun Instruction.methodSignature(): String? {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})"
}

@Suppress("unused")
val searchRecentContactsGridPatch = patch(
    name = "Search recent contacts grid",
    description = "Shows up to 10 recent searched contacts in a 5x2 grid inside Global Search V3, toggleable in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.SEARCH_RECENT_CONTACTS_GRID)
        check(RecentContactsStorageLimitFingerprint.matchAll(1..1).size == 1)
        check(RecentContactsDisplayLimitFingerprint.matchAll(1..1).size == 1)
        check(RecentContactSectionFingerprint.matchAll(1..1).size == 1)
        check(RecentContactBindingFingerprint.matchAll(1..1).size == 1)
        check(RecentContactTileFingerprint.matchAll(1..1).size == 1)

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
        val takeIdx = (displayKey + 1 until displayCode.size).first {
            displayCode[it].methodSignature() == "Lpc5;->N0(Ljava/lang/Iterable;I)"
        }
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
                invoke-static {v$itemsReg, v$countReg}, Lpc5;->N0(Ljava/lang/Iterable;I)Ljava/util/List;
                move-result-object v$resultReg
            """.trimIndent(),
        )

        val section = RecentContactSectionFingerprint.method
        val setup = checkNotNull(section.implementation).instructions.toList()
        val decorIdx = setup.indices.single {
            setup[it].methodSignature() == "Landroidx/recyclerview/widget/RecyclerView;->C(Landroidx/recyclerview/widget/h;)"
        }
        val decorCall = setup[decorIdx] as FiveRegisterInstruction
        val adapterCall = setup.single {
            it.methodSignature() == "Landroidx/recyclerview/widget/RecyclerView;->setAdapter(Landroidx/recyclerview/widget/g;)"
        } as FiveRegisterInstruction
        check(decorCall.registerC == adapterCall.registerC)
        section.replaceInstruction(
            decorIdx,
            "invoke-static {v${decorCall.registerC}, v${decorCall.registerD}, v${adapterCall.registerD}}, " +
                "$SEARCH_RECENT_CONTACTS_GRID->install(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        val binding = RecentContactBindingFingerprint.method
        val binds = checkNotNull(binding.implementation).instructions.toList()
        val submitIdx = binds.indices.single { index ->
            binds[index].methodSignature() == "Lade;->Q(Ljava/util/List;)" &&
                (binds.getOrNull(index - 1) as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lw9b;->a:") == true
        }
        val submitCall = binds[submitIdx] as FiveRegisterInstruction
        val listReg = submitCall.registerD
        binding.replaceInstruction(
            submitIdx,
            "invoke-static {v$listReg}, $SEARCH_RECENT_CONTACTS_GRID->firstTen(Ljava/util/List;)Ljava/util/List;",
        )
        binding.addInstructions(
            submitIdx + 1,
            """
                move-result-object v$listReg
                invoke-virtual {v${submitCall.registerC}, v$listReg}, Lade;->Q(Ljava/util/List;)V
            """.trimIndent(),
        )

        val tile = RecentContactTileFingerprint.method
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
