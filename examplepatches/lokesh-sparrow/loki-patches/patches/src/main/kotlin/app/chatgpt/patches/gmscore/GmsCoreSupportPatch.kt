/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.gmscore

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.appGmsCoreSupportPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Meta-data key the credentials library reads to find its Play services sign-in provider. */
private const val PROVIDER_KEY = "androidx.credentials.CREDENTIAL_PROVIDER_KEY"

/** Feature the provider picker checks first (TVs always use the Play services provider). */
private const val LEANBACK = "android.software.leanback"

private fun Method.loads(string: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == string
} == true

private const val PLAY_SERVICES_PROVIDER = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;"

/** Play services under its own name or MicroG-RE's: the shared rename may run before or after this patch. */
private val GMS_PACKAGES = setOf("com.google.android.gms", "app.revanced.android.gms")

private fun Method.readsPlayServicesProvider() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == PLAY_SERVICES_PROVIDER
} == true

/** Indexes of `getPackageInfo(<Play services>, 0)` calls. */
private fun Method.gmsVersionReads(): List<Int> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.filter { i ->
        val call = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        call?.name == "getPackageInfo" && call.definingClass == "Landroid/content/pm/PackageManager;" &&
            call.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
            code[i] is FiveRegisterInstruction && i > 0 &&
            ((code[i - 1] as? ReferenceInstruction)?.reference as? StringReference)?.string in GMS_PACKAGES
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (ChatGPT)",
    description = "Notifications through MicroG-RE (installed and signed in) instead of Google Play services. " +
        "Google sign-in can't work in patched ChatGPT; use email.",
    compatibility = COMPATIBILITY_CHATGPT,
    category = "Privacy",
) {
    // "Continue with Google" goes through the androidx credentials library. On Android 14 and newer that library
    // hands the request to Android's own Credential Manager, which asks the real Google Play services directly:
    // the package rename never sees it, so Google's own sheet opens and fails for a re-signed app. On Android 13
    // and older the library uses its Play services provider, which the rename sends to MicroG-RE. Make every
    // Android version take that older route.
    var patched = 0
    classDefForEach { def ->
        if (def.type.startsWith("Lapp/")) return@classDefForEach
        val provider = def.methods.firstOrNull { it.parameterTypes.isEmpty() && it.loads(PROVIDER_KEY) }
            ?: return@classDefForEach
        val picker = def.methods.firstOrNull {
            it.parameterTypes == listOf("Z") && it.returnType == provider.returnType && it.loads(LEANBACK)
        } ?: return@classDefForEach
        val method = mutableClassDefBy(def).methods.first {
            it.name == picker.name && it.parameterTypes == picker.parameterTypes
        }
        method.addInstructions(
            0,
            """
                invoke-virtual {p0}, ${def.type}->${provider.name}()${provider.returnType}
                move-result-object v0
                return-object v0
            """,
        )
        patched++
    }
    if (patched != 1) throw PatchException("ChatGPT: credentials provider picker not found ($patched)")

    // That provider's identity-credentials service is renamed by the shared GmsCore patch for every app.

    // The older route reads the Play services version without expecting it to be missing, and ChatGPT 1.2026.349 asks
    // for a saved login as soon as it opens: without MicroG-RE that closed the app. A missing one now reads as version 0,
    // so the request fails the normal way and the login screen stays.
    var guarded = 0
    classDefForEach { def ->
        if (def.type.startsWith("Lapp/")) return@classDefForEach
        if (def.methods.none { it.readsPlayServicesProvider() && it.gmsVersionReads().isNotEmpty() }) return@classDefForEach
        mutableClassDefBy(def).methods.filter { it.readsPlayServicesProvider() }.forEach { method ->
            method.gmsVersionReads().forEach { index ->
                val call = method.getInstruction<FiveRegisterInstruction>(index)
                method.replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                        "Lapp/loki/extension/ChatGPTExtras;->gmsInfo(" +
                        "Landroid/content/pm/PackageManager;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;",
                )
                guarded++
            }
        }
    }
    if (guarded == 0) throw PatchException("ChatGPT: Play services version read not found")
}
