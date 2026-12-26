/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.fakh.patches.shared.gms.gmsCoreProviderOption
import app.fakh.patches.shared.gms.gmsCoreSupportResourcePatch
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** SHA-1 of APKPure's signing certificate, which GmsCore presents to Google in place of the patched app's. */
private const val APKPURE_SIGNATURE = "ec330db8c45c5cceb66797163779bf1d186aecaf"

/** Whether this calls the login plugin's Google sign-in, through the interface the app shares with the plugin. */
private fun Instruction.startsGoogleSignIn(): Boolean {
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.definingClass == "Lcom/apkpure/aegon/plugin/login/api/IGoogleAuth;" && call.name == "signIn"
}

/**
 * "Continue with Google" runs the legacy `GoogleSignIn` flow for an ID token, which Google only issues to the signing
 * certificate registered for the app. The code is in the login plugin the app downloads at runtime, so the Play services
 * strings in the APK are not the ones it uses; the app's calls into the plugin go to the extension instead, which asks
 * GmsCore.
 */
@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes \"Continue with Google\" work by signing in through Morphe MicroG (or legacy ReVanced MicroG) (GmsCore) instead of Google " +
        "Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Feature")
    availability(offOnMount)
    extendWith("extensions/extension.mpe")
    val provider = gmsCoreProviderOption()
    dependsOn(gmsCoreSupportResourcePatch("com.apkpure.aegon", APKPURE_SIGNATURE, provider))

    execute {
        val callers = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { method -> method.implementation?.instructions?.any { it.startsGoogleSignIn() } == true }) {
                callers += classDef
            }
        }
        // Tapping the button calls it directly, or from a broadcast once the plugin has finished loading.
        if (callers.isEmpty()) throw PatchException("APKPure: Google sign-in call not found.")
        callers.flatMap { mutableClassDefBy(it).methods }.forEach { method ->
            method.implementation?.instructions?.toList()?.forEachIndexed { index, instruction ->
                if (!instruction.startsGoogleSignIn()) return@forEachIndexed
                val call = instruction as FiveRegisterInstruction
                method.replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                        "Lapp/fakh/extension/apkpure/GmsCore;->signIn(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/Object;)V",
                )
            }
        }
    }
}
