/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.locket.locketMarkerPatch

private const val QR_CONFIG_KEY = "android_qr_code_config"
private const val CONFIG_GET_STRING = "Lla5;->b(Ljava/lang/String;)Ljava/lang/String;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

private object LocketQrConfigFingerprint : Fingerprint(
    parameters = listOf("Lla5;"),
    returnType = "Lbg6;",
    filters = listOf(string(QR_CONFIG_KEY), string("profile_enabled"), string("scanning_enabled")),
)

private val locketQrConfigReaderPatch = patch {
    execute {
        hookQrConfigRead(LocketQrConfigFingerprint.matchSingle().method)
    }
}

@Suppress("unused")
val locketQrScannerPatch = locketMarkerPatch(
    name = "QR code scanner",
    description = "Enables Locket's built-in QR scanner and profile QR share sheet. " +
        "Scan a Locket invite QR from the camera to add that friend. Applies after restart.",
    category = LocketCategories.FRIENDS,
    markMethod = "markQrScannerPatchApplied",
    extraDependencies = listOf(locketQrConfigReaderPatch),
)

// This reader is shared by the native profile sheet and camera analyzer. It also
// consumes snapshots restored from disk, which bypass the snapshot builder.
internal fun hookQrConfigRead(method: MutableMethod) {
    val body = method.instructions.toList()
    val keyIndex = body.indices.singleOrNull { index ->
        ((body[index] as? ReferenceInstruction)?.reference as? StringReference)?.string == QR_CONFIG_KEY
    } ?: throw PatchException("Could not uniquely locate Locket's QR configuration key.")

    val key = body[keyIndex] as OneRegisterInstruction
    val read = body.getOrNull(keyIndex + 1)
    val result = body.getOrNull(keyIndex + 2)
    if (read !is ReferenceInstruction ||
        (read.opcode != Opcode.INVOKE_VIRTUAL && read.opcode != Opcode.INVOKE_VIRTUAL_RANGE) ||
        read.reference.toString() != CONFIG_GET_STRING ||
        extractArgRegister(read, 1, CONFIG_GET_STRING) != key.registerA ||
        result?.opcode != Opcode.MOVE_RESULT_OBJECT
    ) {
        throw PatchException("Could not locate the native QR configuration read.")
    }

    val register = (result as OneRegisterInstruction).registerA
    method.addInstructions(
        keyIndex + 3,
        """
            invoke-static/range {v$register .. v$register}, $RUNTIME->resolveQrScannerConfig(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$register
        """.trimIndent(),
    )
}
