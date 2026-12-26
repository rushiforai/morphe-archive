/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ExifPhotoUploadEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("I", "L", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "Z"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "CHAT_PHOTO_ORIGINAL"),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Z", parameters = emptyList()),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "Ljava/lang/Object;"),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Z", parameters = emptyList()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "CHAT_PHOTO_HD"),
    ),
)

internal val stripPhotoExifPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.STRIP_PHOTO_EXIF)
        check(ExifPhotoUploadEntryFingerprint.matchAll(1..1).size == 1)
        val upload = ExifPhotoUploadEntryFingerprint.method
        val impl = upload.implementation!!
        val params = upload.parameterTypes.map(CharSequence::toString)
        val paramStart = impl.registerCount - params.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val pathRegister = paramStart + 2
        check(pathRegister in 0..255) { "Photo source-path register cannot hold move-result-object" }
        val instructions = impl.instructions.toList()
        val constructor = instructions.filterIsInstance<RegisterRangeInstruction>().single { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_DIRECT_RANGE && ref != null && ref.name == "<init>" &&
                ref.definingClass == upload.returnType && ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(params[0], params[1]) + params.drop(1)
        }
        val constructorPath = constructor.startRegister + 4
        check(instructions.filterIsInstance<TwoRegisterInstruction>().any {
            it.opcode == Opcode.MOVE_OBJECT_FROM16 && it.registerB == pathRegister &&
                it.registerA == constructorPath
        }) { "Photo upload builder no longer passes p2 to the source-path slot" }
        upload.addInstructions(
            0,
            """
                invoke-static/range {p2 .. p2}, $EXIF_STRIPPER->sanitizePhotoPath(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )
        registerHooks(PatchId.STRIP_PHOTO_EXIF, upload)
        attachZaxorSettings("attachStripPhotoExif")
    }
}
