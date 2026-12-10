/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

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

@Suppress("unused")
val stripPhotoExifPatch = patch(
    name = "Strip photo EXIF",
    description = "Losslessly strips GPS coordinates, camera model, and timestamps from outgoing photos before upload while keeping orientation and pixel quality intact, toggleable in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.STRIP_PHOTO_EXIF)
        check(ExifPhotoUploadEntryFingerprint.matchAll(1..1).size == 1)
        val upload = ExifPhotoUploadEntryFingerprint.method
        val impl = upload.implementation!!
        // Static 8-param method (with one wide J = 9 param regs) requires at least 1 free local (v0).
        check(impl.registerCount >= 10) { "Photo upload builder lacks free local register v0" }
        // p2 is the source local image file path passed into Lifa.n(String) and Ln4s.<init>.
        upload.addInstructions(
            0,
            """
                move-object/from16 v0, p2
                invoke-static {v0}, $EXIF_STRIPPER->sanitizePhotoPath(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                move-object/from16 p2, v0
            """.trimIndent(),
        )
        registerHooks(PatchId.STRIP_PHOTO_EXIF, upload)
        attachZaxorSettings("attachStripPhotoExif")
    }
}
