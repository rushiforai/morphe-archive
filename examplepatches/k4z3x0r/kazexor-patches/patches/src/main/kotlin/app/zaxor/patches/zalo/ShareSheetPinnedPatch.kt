/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ShareSheetPinnedPatch.kt
// Kotlin / Morphe Patcher 2.x / Share & Forward Sheet Pinned Chats hook on ShareView

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SHARE_VIEW_TYPE = "Lcom/zing/zalo/ui/zviews/share/ShareView;"
private const val CONTACT_PROFILE_TYPE = "Lcom/zing/zalo/control/ContactProfile;"

/** `ShareView.R7()V`: assembles the Share/Forward target list from `ArrayList<ContactProfile>` fields. */
private object ShareViewBuildListFingerprint : Fingerprint(
    definingClass = SHARE_VIEW_TYPE,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("-11"),
        string("-10"),
        string("-1"),
    ),
)

/** Share/Forward list builder plus the target-list and UID field names it reads. */
internal fun resolveShareTargetList(): Triple<MutableMethod, Set<String>, String> {
    check(ShareViewBuildListFingerprint.matchAll(1..1).size == 1)
    val buildList = ShareViewBuildListFingerprint.method
    val insns = buildList.implementation!!.instructions.toList()

    // Dynamically resolve the ArrayList fields read at the start of ShareView's target-list builder.
    val arrayListFields = LinkedHashSet<String>()
    for (ins in insns.take(40)) {
        if (ins.opcode != Opcode.IGET_OBJECT) continue
        val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
        if (ref.definingClass == SHARE_VIEW_TYPE && ref.type == "Ljava/util/ArrayList;") {
            arrayListFields += ref.name
        }
    }
    check(arrayListFields.isNotEmpty()) {
        "ShareSheetPinnedPatch: no ArrayList fields found at entry of ShareView.${buildList.name}"
    }

    // Dynamically resolve ContactProfile UID field (String field read before comparing with "-10" / "-1").
    val uidField = insns.indices.firstNotNullOfOrNull { i ->
        val ins = insns[i]
        if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
        val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == CONTACT_PROFILE_TYPE && ref.type == "Ljava/lang/String;") {
            val nextStr = insns.getOrNull(i + 1)?.let {
                ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
            }
            if (nextStr == "-10" || nextStr == "-1") ref.name else null
        } else null
    } ?: "c"
    return Triple(buildList, arrayListFields, uidField)
}

internal val shareSheetPinnedPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SHARE_SHEET_PINNED_CHATS)

        val (buildList, arrayListFields, uidField) = resolveShareTargetList()

        bakeStringStub(SHARE_SHEET_PINNED_CHATS, "bakedShareListFields", arrayListFields.joinToString(","))
        bakeStringStub(SHARE_SHEET_PINNED_CHATS, "bakedProfileUidField", uidField)

        // Entry-only 1-arg range invoke: 100% D8/VerifyError safe!
        buildList.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $SHARE_SHEET_PINNED_CHATS->promoteInShareView(Ljava/lang/Object;)V",
        )

        registerChatInfoRowFeature(PatchId.SHARE_SHEET_PINNED_CHATS, SHARE_SHEET_PINNED_CHATS)
        registerHooks(PatchId.SHARE_SHEET_PINNED_CHATS, buildList)
        attachZaxorSettings("attachShareSheetPinned")
    }
}
