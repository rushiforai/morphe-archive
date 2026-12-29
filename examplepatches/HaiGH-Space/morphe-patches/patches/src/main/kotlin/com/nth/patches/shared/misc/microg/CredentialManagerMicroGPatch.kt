/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (GetCredentialGmsCoreSupportPatch.kt, GmsCoreSupport.kt).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.shared.misc.microg

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GMS_PACKAGE_NAME = "com.google.android.gms"
private const val GMS_CORE_SIGN_IN_CLASS = "Lcom/nth/patches/extension/microg/GmsCoreSignIn;"

private val GOTO_OPCODES = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

private val CLOUD_MESSAGING_NAMES: List<String> =
    (MicroGRoutes.PERMISSIONS + MicroGRoutes.ACTIONS + MicroGRoutes.AUTHORITIES).filter { name ->
        name.startsWith("com.google.android.c2dm.") ||
            name.startsWith("com.google.android.gcm.") ||
            name.startsWith("com.google.iid.")
    }

private fun String.toJavaClassName(): String =
    removePrefix("L").removeSuffix(";").replace('/', '.')

private fun Instruction.isString(value: String): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        getReference<StringReference>()?.string == value

private fun MutableMethod.replaceStringConstant(oldValue: String, newValue: String) {
    val instructions = implementation?.instructions ?: return
    instructions.forEachIndexed { index, instruction ->
        if (instruction.isString(oldValue)) {
            val reg = (instruction as OneRegisterInstruction).registerA
            replaceInstruction(index, "const-string v$reg, \"$newValue\"")
        }
    }
}

private fun bindGmsCoreSignInTypes() {
    val resultClass = ObfuscatedResultToStringFingerprint.matchAllOrNull()
        ?.map { it.classDef.type }
        ?.distinct()
        ?.let { types -> types.singleOrNull() ?: throw PatchException("Found several Result classes: $types") }
        ?: KOTLIN_RESULT_CLASS

    val placeholderTypes = mapOf(
        "<success-class>" to GetCredentialSuccessToStringFingerprint.match().classDef.type,
        "<failure-class>" to GetCredentialFailureToStringFingerprint.match().classDef.type,
        "<result-class>" to resultClass,
    ).mapValues { (_, type) -> type.toJavaClassName() }

    val signInClass = mutableClassDefBy(GMS_CORE_SIGN_IN_CLASS)
    placeholderTypes.forEach { (placeholder, className) ->
        signInClass.methods
            .single { method -> method.implementation?.instructions?.any { it.isString(placeholder) } == true }
            .replaceStringConstant(placeholder, className)
    }
}

private fun renameCloudMessagingToGmsCore() {
    val microG = selectedMicroG
    replaceStrings(
        CLOUD_MESSAGING_NAMES.map { name ->
            string(name) to name.replaceFirst("com.google", microG.vendorGroupId)
        } + (string(FIREBASE_TOKEN_STORE) to microG.pushTokenStore),
    )
}

private fun redirectGmsPackageToGmsCore() {
    replaceStrings(string(GMS_PACKAGE_NAME) to selectedMicroG.packageName)
}

private fun requireInlinedSignInSafe(
    match: Match,
    serverClientIdRegister: Int,
    activityRegister: Int,
    callbackRegister: Int,
) {
    val (clientIdCheck, activityLoad, activityCheck, _, callbackCall) = match.instructionMatches.map { it.index }
    val method = match.method
    if (method.getInstruction<TwoRegisterInstruction>(activityLoad).registerA != activityRegister) {
        throw PatchException("Credential sign-in activity register does not match the activity check")
    }
    val instructions = method.implementation!!.instructions
    fun returnsDirectly(call: Int): Boolean {
        val next = instructions.getOrNull(call + 1) as? BuilderOffsetInstruction
        return next?.opcode in GOTO_OPCODES &&
            next?.target?.location?.instruction?.opcode == Opcode.RETURN_VOID
    }
    val credentialRequestCall = match.instructionMatches.single {
        it.instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE
    }.index
    if (!returnsDirectly(callbackCall) || !returnsDirectly(credentialRequestCall)) {
        throw PatchException("Credential sign-in call does not return directly")
    }
    fun isOverwritten(register: Int, start: Int, end: Int) = instructions.subList(start + 1, end).any {
        it.opcode.setsRegister() && (it as OneRegisterInstruction).registerA.let { target ->
            target == register || it.opcode.setsWideRegister() && target + 1 == register
        }
    }
    if (isOverwritten(serverClientIdRegister, clientIdCheck, activityCheck) ||
        isOverwritten(callbackRegister, activityCheck, callbackCall)
    ) {
        throw PatchException("Credential sign-in argument register is overwritten")
    }
}

internal val getCredentialGmsCoreSignInPatch = patch {
    dependsOn(microGManifestSpoofPatch)

    execute {
        bindGmsCoreSignInTypes()
        renameCloudMessagingToGmsCore()

        val originalMatch = GetCredentialHandlerFingerprint.matchAllOrNull()?.let {
            GetCredentialHandlerFingerprint.match()
        }
        val match = originalMatch ?: InlinedGetCredentialHandlerFingerprint.match()
        val indices = match.instructionMatches.map { it.index }
        val (clientIdCheck, activityCheck, callbackCall) = if (originalMatch != null) {
            val (clientId, activity, _, _, callback) = indices
            Triple(clientId, activity, callback)
        } else {
            val (clientId, _, activity, _, callback) = indices
            Triple(clientId, activity, callback)
        }
        val method = match.method
        val serverClientIdRegister = method.getInstruction<FiveRegisterInstruction>(clientIdCheck).registerC
        val activityRegister = method.getInstruction<OneRegisterInstruction>(activityCheck).registerA
        val callbackRegister = method.getInstruction<FiveRegisterInstruction>(callbackCall).registerC
        if (originalMatch == null) {
            requireInlinedSignInSafe(match, serverClientIdRegister, activityRegister, callbackRegister)
        }

        method.addInstructions(
            activityCheck,
            """
                invoke-static { v$activityRegister, v$serverClientIdRegister, v$callbackRegister }, $GMS_CORE_SIGN_IN_CLASS->getCredential(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/Object;)V
                return-void
            """,
        )
    }

    finalize {
        redirectGmsPackageToGmsCore()
    }
}

/**
 * Factory function for apps using androidx.credentials Google Sign-In instead of
 * the legacy full Play Services client.
 */
@Suppress("unused")
fun credentialManagerMicroGSupportPatch(
    compatibility: Compatibility,
    name: String = "GmsCore support",
    description: String = MICROG_SIGN_IN_DESCRIPTION,
    default: Boolean = true,
): Patch = patch(
    name = name,
    description = description,
    default = default,
) {
    compatibleWith(compatibility)
    microGVersionOption()
    dependsOn(getCredentialGmsCoreSignInPatch)
}
