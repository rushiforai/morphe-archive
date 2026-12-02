/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.gmscore

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.appGmsCoreSupportPatch
import app.loki.patches.universal.replaceStrings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Meta-data key the credentials library reads to find its Play services sign-in provider. */
private const val PROVIDER_KEY = "androidx.credentials.CREDENTIAL_PROVIDER_KEY"

/** Feature the provider picker checks first (TVs always use the Play services provider). */
private const val LEANBACK = "android.software.leanback"

/** Play services API the provider uses for "Sign in with Google"; MicroG-RE answers it under its own name. */
private const val IDENTITY_CREDENTIALS = "com.google.android.gms.identitycredentials.service.START"

private fun Method.loads(string: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == string
} == true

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

    // That provider asks for the Google account through Play services' identity-credentials service, which the shared
    // rename list does not cover, so the account sheet came from the real Play services (its one account) instead of
    // MicroG-RE (which offers this service since 7.x).
    val renamed = replaceStrings { if (it == IDENTITY_CREDENTIALS) "app.revanced.android.gms.identitycredentials.service.START" else null }
    if (renamed == 0) throw PatchException("ChatGPT: identity-credentials service not found")
}
