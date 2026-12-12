/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.shared.register
import app.fakh.patches.github.shared.Constants.DOWNLOAD_ASSETS_NATIVELY
import app.fakh.patches.github.shared.Constants.DOWNLOAD_LOCATION
import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ASSETS_DOWNLOAD = "Lapp/fakh/extension/github/NativeAssetDownload;"

/**
 * The lambda that handles the release asset overflow menu ("download" and "share"). Both branches are in the same
 * method and are not obfuscated away because the action strings and Android intent actions are literals.
 */
private object NativeAssetDownloadFingerprint : Fingerprint(
    strings = listOf("download", "android.intent.action.VIEW", "android.intent.action.SEND"),
)

/** Whether the call hands an account's request over to be signed with its token. */
private fun MethodReference.signsFor(returnType: String) =
    this.returnType == returnType && parameterTypes.any { it.startsWith("Lcom/github/account/") }

/** The first two object fields the method reads. */
private fun Method.firstReads() = implementation?.instructions?.filter { it.opcode == Opcode.IGET_OBJECT }?.take(2)
    ?.map { (it as ReferenceInstruction).reference as FieldReference }.orEmpty()

/**
 * The OkHttp interceptor of an account. It starts by reading the request from the chain and the address from the
 * request, checks the host against the set of the account's own API hosts and has a shared method send the request
 * with `Authorization: Bearer <token>`.
 */
private object ApiHostInterceptorFingerprint : Fingerprint(
    custom = { method, _ ->
        val calls = method.implementation?.instructions
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.orEmpty()
        val reads = method.firstReads()
        method.parameterTypes.size == 1 && reads.size == 2 &&
            reads[0].definingClass == method.parameterTypes.single().toString() &&
            reads[1].definingClass == reads[0].type &&
            calls.any { it.definingClass == "Ljava/util/Set;" && it.name == "contains" } &&
            calls.any { it.signsFor(method.returnType) }
    },
)

/** Hands the extension the account's API token each time the app signs a request with it. */
internal val apiTokenPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val interceptor = ApiHostInterceptorFingerprint.method
        val reading = interceptor.implementation!!.instructions.toList()
        val reads = interceptor.firstReads()
        val call = reading.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .first { it.signsFor(interceptor.returnType) }
        val signer = mutableClassDefBy(call.definingClass).methods.single {
            it.name == call.name && it.returnType == call.returnType &&
                it.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString)
        }
        val instructions = signer.implementation!!.instructions.toList()
        val bearerAt = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Bearer "
        }
        val headerAt = (bearerAt + 1 until instructions.size).firstOrNull { index ->
            val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            instructions[index].opcode == Opcode.INVOKE_VIRTUAL && ref != null &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;")
        } ?: throw PatchException("Authorization header call not found")
        val token = instructions.subList(bearerAt, headerAt).firstOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "append"
        } as? FiveRegisterInstruction ?: throw PatchException("API token not found")
        // The register of the header's value is free once the header is set.
        val scratch = (instructions[headerAt] as FiveRegisterInstruction).registerE
        if (scratch == token.registerD) throw PatchException("No free register at the Authorization header")
        val request = signer.parameterTypes.indexOfFirst { it.toString() == reads[0].type }
        if (request < 0) throw PatchException("Signed request not found")
        signer.addInstructions(
            headerAt + 1,
            """
                iget-object v$scratch, p$request, ${reads[1].smali}
                invoke-static { v${token.registerD}, v$scratch }, $ASSETS_DOWNLOAD->captureAuth(Ljava/lang/String;Ljava/lang/Object;)V
            """,
        )
    }
}

@Suppress("unused")
val downloadAssetsNativelyPatch = patch(
    name = "Download assets natively",
    description = "Downloads release assets directly with the system download manager instead of opening the browser.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch, apiTokenPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(DOWNLOAD_ASSETS_NATIVELY, DOWNLOAD_LOCATION)

        // The installer checks the app that queued a download. Without this permission, tapping a finished APK's
        // notification closes the installer silently.
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.appendChild(
                manifest.createElement("uses-permission").apply {
                    setAttribute("android:name", "android.permission.REQUEST_INSTALL_PACKAGES")
                },
            )
        }

        val method = NativeAssetDownloadFingerprint.method
        val instructions = method.implementation!!.instructions

        val downloadAt = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "download"
        }
        if (downloadAt < 0) throw PatchException("Release asset download branch not found")

        val viewAt = (downloadAt until instructions.size).firstOrNull { index ->
            ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "android.intent.action.VIEW"
        } ?: throw PatchException("Release asset VIEW action not found")

        val assetUrlAt = (downloadAt until viewAt).lastOrNull { index ->
            val instruction = instructions[index]
            instruction.opcode == Opcode.IGET_OBJECT &&
                ((instruction as ReferenceInstruction).reference as? FieldReference)?.type == "Ljava/lang/String;"
        } ?: throw PatchException("Release asset URL field read not found")

        val createChooserAt = (viewAt until instructions.size).firstOrNull { index ->
            val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/content/Intent;" && ref.name == "createChooser"
        } ?: throw PatchException("Release asset createChooser call not found")

        val startActivityAt = (createChooserAt + 1 until instructions.size).firstOrNull { index ->
            val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;")
        } ?: throw PatchException("Release asset startActivity call not found")

        val assetRegister = (instructions[assetUrlAt] as TwoRegisterInstruction).registerB
        val chooserRegister = (instructions[startActivityAt] as FiveRegisterInstruction).registerD
        method.replaceInstruction(
            startActivityAt,
            "invoke-static { v$chooserRegister }, $ASSETS_DOWNLOAD->download(Landroid/content/Intent;)V",
        )
        method.addInstruction(
            assetUrlAt,
            "invoke-static { v$assetRegister }, $ASSETS_DOWNLOAD->prepare(Ljava/lang/Object;)V",
        )
    }
}
