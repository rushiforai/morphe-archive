/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.sjshb57.patches.shared.misc.signature

import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.security.MessageDigest
import java.util.Base64

internal const val SIGNATURE_EXTENSION = "extensions/shared/signature.mpe"
internal const val SIGNATURE_CLASS = "Lapp/sjshb57/extension/shared/signature/SpoofSignature;"

internal fun prepareSignatureCompatibility(expectedSha256: String) {
    val certificate = packageMetadata.signingCertificates[ApkSignatureScheme.V2]?.firstOrNull()
        ?: throw PatchException("No original V2 signing certificate found")
    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    if (!sha256.equals(expectedSha256, ignoreCase = true)) {
        throw PatchException("Unexpected signing certificate ($sha256). Use an original APK.")
    }
    val method = mutableClassDefBy(SIGNATURE_CLASS).methods.single {
        it.name == "certificate" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    val instructions = method.implementation!!.instructions
    val index = instructions.indices.single {
        val instruction = instructions[it]
        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "<certificate>"
    }
    val register = (instructions[index] as OneRegisterInstruction).registerA
    val encoded = Base64.getEncoder().encodeToString(certificate.encoded)
    method.replaceInstruction(index, "const-string v$register, \"$encoded\"")
}
