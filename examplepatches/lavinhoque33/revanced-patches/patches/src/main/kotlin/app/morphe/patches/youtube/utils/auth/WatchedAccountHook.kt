/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.auth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.util.findFieldFromToString
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ATOMIC_REFERENCE = "Ljava/util/concurrent/atomic/AtomicReference;"
private const val OBJECT = "Ljava/lang/Object;"
private const val PUBLISH_IDENTITY = "patch_publishWatchedIdentity"
private const val PUBLISH_STATE = "patch_publishWatchedAccountState"
private const val COMMIT_STATE = "patch_commitWatchedAccountState"
private val PUBLIC_STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

/** Observe the active selection, not getters on an arbitrary identity or cached headers. */
context(context: BytecodePatchContext)
internal fun hookWatchedAccount(extension: String, pageId: FieldReference, incognito: FieldReference): Boolean {
    val identity = AccountIdentityToStringFingerprint.classDef
    val managers = Fingerprint(returnType = "Z", parameters = emptyList(), strings = listOf("user_signed_out"))
        .matchAllOrNull().orEmpty().map { it.classDef }.distinctBy { it.type }
        .filter { manager -> manager.instanceFields.any { it.type == identity.type || it.type == ATOMIC_REFERENCE } }
    val identityCallback = "${identity.type}->$PUBLISH_IDENTITY($OBJECT)V"
    val identityTypes = setOfNotNull(identity.type, identity.superclass?.takeUnless { it == OBJECT })
    // Newer builds ship both managers and choose at runtime. Older builds have only the atomic one.
    val installed = managers.count { manager ->
        val field = manager.instanceFields.singleOrNull { it.type == identity.type }
        if (field != null) {
            hookSelectedField(manager, field, identityCallback)
        } else {
            hookAtomicState(manager, identityTypes, identityCallback)
        }
    }
    if (installed == 0) return false

    val id = AccountIdentityToStringFingerprint.originalMethod.findFieldFromToString("AccountIdentity{getId=")
    identity.addBridge(PUBLISH_IDENTITY, listOf(OBJECT), "V", 3, """
        instance-of v0, p0, ${identity.type}
        if-eqz v0, :signed_out
        check-cast p0, ${identity.type}
        iget-object v0, p0, $id
        iget-object v1, p0, $pageId
        iget-boolean v2, p0, $incognito
        goto :publish
        :signed_out
        const/4 v0, 0x0
        const/4 v1, 0x0
        const/4 v2, 0x0
        :publish
        invoke-static {v0, v1, v2}, $extension->setWatchedAccount(Ljava/lang/String;Ljava/lang/String;Z)V
        return-void
    """, PUBLIC_STATIC)
    return installed == managers.size
}

private fun hookSelectedField(manager: MutableClass, field: FieldReference, callback: String): Boolean {
    var hooked = false
    for (method in manager.methods) {
        if (method.implementation == null) continue
        val writes = method.findInstructionIndicesReversed {
            opcode == Opcode.IPUT_OBJECT && getReference<FieldReference>() == field
        }
        for (index in writes) {
            val register = method.getInstruction<TwoRegisterInstruction>(index).registerA
            method.addInstruction(index + 1, "invoke-static {v$register}, $callback")
            hooked = true
        }
    }
    return hooked
}

context(context: BytecodePatchContext)
private fun hookAtomicState(manager: MutableClass, identityTypes: Set<String>, callback: String): Boolean {
    val selectedIdentity = manager.methods.asSequence().filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }
        .flatMap { it.implementation?.instructions?.asSequence().orEmpty() }
        .filter { it.opcode == Opcode.CHECK_CAST }
        .mapNotNull { it.getReference<TypeReference>()?.type }
        .distinct()
        .mapNotNull {
            context.mutableClassDefBy(it).instanceFields.singleOrNull { field -> field.type in identityTypes }
        }
        .singleOrNull() ?: return false
    val initializer = manager.methods.mapNotNull { method ->
        if (method.implementation == null) return@mapNotNull null
        val index = method.findInstructionIndicesReversed {
            getReference<MethodReference>()?.let {
                it.definingClass == ATOMIC_REFERENCE && it.name == "set" && it.returnType == "V"
            } == true
        }.singleOrNull() ?: return@mapNotNull null
        method to index
    }.singleOrNull() ?: return false
    val update = manager.methods.mapNotNull { method ->
        if (method.implementation == null) return@mapNotNull null
        val index = method.findInstructionIndicesReversed {
            opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>()?.let {
                it.returnType == "Z" && it.parameterTypes == listOf(ATOMIC_REFERENCE, OBJECT, OBJECT)
            } == true
        }.singleOrNull() ?: return@mapNotNull null
        if (method.getInstruction<Instruction>(index + 1).opcode != Opcode.MOVE_RESULT) return@mapNotNull null
        method to index
    }.singleOrNull() ?: return false

    val publish = "${manager.type}->$PUBLISH_STATE($ATOMIC_REFERENCE)V"
    manager.addBridge(PUBLISH_STATE, listOf(ATOMIC_REFERENCE), "V", 2, """
        invoke-virtual {p0}, $ATOMIC_REFERENCE->get()$OBJECT
        move-result-object v0
        if-eqz v0, :publish
        check-cast v0, ${selectedIdentity.definingClass}
        iget-object v0, v0, $selectedIdentity
        :publish
        invoke-static {v0}, $callback
        return-void
    """, PUBLIC_STATIC)
    val (initMethod, initIndex) = initializer
    val initReference = initMethod.getInstruction<FiveRegisterInstruction>(initIndex).registerC
    initMethod.addInstruction(initIndex + 1, "invoke-static {v$initReference}, $publish")

    // Keep the AtomicReference in a parameter of the bridge. Some stock callers put the boolean
    // result in the same register as the reference and cannot read the reference after move-result.
    val (updateMethod, updateIndex) = update
    val call = updateMethod.getInstruction<FiveRegisterInstruction>(updateIndex)
    val original = requireNotNull(call.getReference<MethodReference>())
    manager.addBridge(COMMIT_STATE, listOf(ATOMIC_REFERENCE, OBJECT, OBJECT), "Z", 4, """
        invoke-static {p0, p1, p2}, $original
        move-result v0
        if-eqz v0, :done
        invoke-static {p0}, $publish
        :done
        return v0
    """, PUBLIC_STATIC)
    val arguments = "v${call.registerC}, v${call.registerD}, v${call.registerE}"
    val commit = "${manager.type}->$COMMIT_STATE($ATOMIC_REFERENCE$OBJECT$OBJECT)Z"
    updateMethod.replaceInstruction(updateIndex, "invoke-static {$arguments}, $commit")
    return true
}
