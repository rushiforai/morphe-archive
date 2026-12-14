// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.redgifs

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lio/github/joancomasfdz/extension/baconreader/FixRedgifsApiPatch;"

@Suppress("unused")
val fixRedgifsApiPatch = bytecodePatch(
    name = "Fix Redgifs API",
    description = "Fixes Redgifs media not loading by using temporary Redgifs API tokens.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch)

    execute {
        // Redirecting the call that adds BaconReader's interceptor, rather than the builder's build(), covers both
        // of the method's build paths, including the one taken when setting up SSL fails.
        GetOkHttpClientFingerprint.method.apply {
            val headerInterceptorIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.NEW_INSTANCE &&
                    getReference<TypeReference>()?.type ==
                    "Lcom/onelouder/baconreader/media/gfycat/RedGifsManager\$HeaderInterceptor;"
            }
            val addInterceptorIndex = indexOfFirstInstructionOrThrow(headerInterceptorIndex) {
                val reference = getReference<MethodReference>()
                reference?.name == "addInterceptor" &&
                    reference.definingClass == "Lokhttp3/OkHttpClient\$Builder;"
            }
            val instruction = getInstruction<FiveRegisterInstruction>(addInterceptorIndex)

            replaceInstruction(
                addInterceptorIndex,
                "invoke-static { v${instruction.registerC}, v${instruction.registerD} }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->replaceInterceptor(" +
                    "Lokhttp3/OkHttpClient\$Builder;Lokhttp3/Interceptor;)Lokhttp3/OkHttpClient\$Builder;",
            )
        }
    }
}
