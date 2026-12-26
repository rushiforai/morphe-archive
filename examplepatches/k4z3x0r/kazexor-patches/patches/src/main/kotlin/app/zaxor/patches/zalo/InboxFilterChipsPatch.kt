/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val inboxFilterChipsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(inboxRowAnchorPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INBOX_FILTER_CHIPS)
        installSharedConversationMenuHook(PatchId.INBOX_FILTER_CHIPS)
        enableConversationMenuContributor("isChatTagsPatchApplied")

        // 1. Attach the horizontal filter bar right before MessagesView.onCreateView returns its root view.
        val createView = ZaloMessagesViewAnchor.hookCreateViewReturns(INBOX_FILTER, "attachFilterBar")

        // 2. Filter the Messages list according to the active chip (high-register-safe invoke-static/range).
        bindFilterRowAccess()
        val listMethod = ZaloMessagesViewAnchor.wrapMessagesListReturns(INBOX_FILTER, "filterList")

        registerHooks(PatchId.INBOX_FILTER_CHIPS, createView, listMethod, installInboxRowCallback())
        attachZaxorSettings("attachInboxFilterChips")
    }
}

/** Bind the conversation subclass, not the common row used for native placeholders. */
internal fun bindFilterRowAccess(requireBinding: Boolean = false) {
    val fingerprint = ZaloMessagesViewAnchor.MessagesListFilterFingerprint
    check(fingerprint.matchAll(1..1).size == 1)
    val code = fingerprint.originalMethod.implementation!!.instructions
    val testedTypes = code.mapNotNull { ins ->
        if (ins.opcode != Opcode.INSTANCE_OF) null
        else ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type
    }.distinct()
    val candidates = testedTypes.mapNotNull { type ->
        val row = classDefByOrNull(type) ?: return@mapNotNull null
        val fields = row.fields.filter {
            it.type == ZALO_CONVERSATION_MODEL && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
        val field = fields.singleOrNull() ?: return@mapNotNull null
        val ctor = row.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes == listOf(ZALO_CONVERSATION_MODEL)
        } ?: return@mapNotNull null
        val ctorBody = ctor.implementation ?: return@mapNotNull null
        val thisRegister = ctorBody.registerCount - 2
        val storesModel = ctorBody.instructions.count {
            it.opcode == Opcode.IPUT_OBJECT &&
                (it as? ReferenceInstruction)?.reference == field &&
                it is TwoRegisterInstruction && it.registerB == thisRegister &&
                it.registerA == thisRegister + 1
        } == 1
        if (!storesModel) return@mapNotNull null
        val getters = row.methods.filter {
            it.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val matchingGetters = getters.mapNotNull { method ->
            val implementation = method.implementation ?: return@mapNotNull null
            val body = implementation.instructions.toList()
            if (method.returnType != "Ljava/lang/String;" ||
                body.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT)
            ) return@mapNotNull null
            val modelRead = body[0] as TwoRegisterInstruction
            val idRead = body[1] as TwoRegisterInstruction
            val idField = (body[1] as ReferenceInstruction).reference as? FieldReference
            val valid = modelRead.registerB == implementation.registerCount - 1 &&
                idRead.registerB == modelRead.registerA &&
                (body[2] as OneRegisterInstruction).registerA == idRead.registerA &&
                (body[0] as ReferenceInstruction).reference == field &&
                idField != null && idField.definingClass == ZALO_CONVERSATION_MODEL &&
                idField.type == "Ljava/lang/String;"
            if (valid) method to idField else null
        }
        val uniqueIdField = matchingGetters.map { it.second.toString() }.distinct().singleOrNull()
            ?: return@mapNotNull null
        val id = matchingGetters.first { it.second.toString() == uniqueIdField }.first
        field to id
    }
    // The published stable target keeps its existing fallback until its own binding is established.
    if (requireBinding) check(candidates.size == 1) { "Cannot identify stock conversation rows uniquely" }
    val (field, id) = candidates.singleOrNull() ?: return
    bakeStringStub(INBOX_FILTER, "bakedFilterRowType", field.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.'))
    bakeStringStub(INBOX_FILTER, "bakedFilterRowModel", field.name)
    bakeStringStub(INBOX_FILTER, "bakedFilterRowId", id.name)
}
