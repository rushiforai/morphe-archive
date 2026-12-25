/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.SupportedAbi
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CAMERA
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FILE = "Ljava/io/File;"
private const val URI = "Landroid/net/Uri;"
private const val MP4 = "video/mp4"
private val photoUpload = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("upload_photo", "/moments/thumbnails/", "image/webp"),
)
private val videoUpload = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("upload_video", "Video destination must be persisted before upload", MP4),
)

@Suppress("unused")
val locketVideoUploadSizePatch = bytecodePatch(
    name = "Locket Video Upload Size",
    description = "Show the local video size in bytes before a new upload.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(version = "2.6.2", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688), minSdk = 32)),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        val upload = videoUpload.method
        val (index, file) = localVideoUriCall(upload.implementation?.instructions?.toList().orEmpty())
            ?: throw PatchException("Expected one final MP4 file URI before native upload")
        upload.replaceInstruction(index, "invoke-static {v$file}, $HOOKS_CLASS->videoUploadUri($FILE)$URI")
        markLocketFeatureApplied(LocketFeatureId.VIDEO_UPLOAD_SIZE)
    }
}

@Suppress("unused")
val locketPhotoUploadSizePatch = bytecodePatch(
    name = "Locket Photo Upload Size",
    description = "Show the local photo size in bytes before a new upload.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(version = "2.6.2", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688), minSdk = 32)),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        val videoCode = videoUpload.method.implementation?.instructions?.toList().orEmpty()
        val videoTarget = videoUploadCall(videoCode, allowWrapped = true)?.target
            ?: throw PatchException("Missing Locket upload client contract")
        val photo = photoUpload.method
        val (index, file) = localPhotoUriCall(photo.implementation?.instructions?.toList().orEmpty(), videoTarget)
            ?: throw PatchException("Expected one final still-photo file URI before native upload")
        photo.replaceInstruction(index, "invoke-static {v$file}, $HOOKS_CLASS->photoUploadUri($FILE)$URI")
        markLocketFeatureApplied(LocketFeatureId.PHOTO_UPLOAD_SIZE)
    }
}

/** Require the file URI to flow directly into the MP4 enqueue call in the same basic block. */
internal fun localVideoUriCall(code: List<Instruction>): Pair<Int, Int>? {
    return videoUploadCall(code)?.let { it.index to it.file }
}

private data class VideoUploadCall(val index: Int, val file: Int, val target: MethodReference)

private fun videoUploadCall(code: List<Instruction>, allowWrapped: Boolean = false): VideoUploadCall? {
    return code.mapIndexedNotNull { i, insn ->
        val call = insn as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
        val target = insn.ref() as? MethodReference ?: return@mapIndexedNotNull null
        val stock = target.definingClass == URI && target.name == "fromFile"
        val wrapped = allowWrapped && target.definingClass == HOOKS_CLASS && target.name == "videoUploadUri"
        if (insn.opcode != Opcode.INVOKE_STATIC || call.registerCount != 1 || (!stock && !wrapped) ||
            target.parameterTypes != listOf(FILE) || target.returnType != URI
        ) return@mapIndexedNotNull null
        val uri = code.getOrNull(i + 1) as? OneRegisterInstruction ?: return@mapIndexedNotNull null
        if (uri.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapIndexedNotNull null
        var mp4 = false
        for (next in code.drop(i + 2).take(24)) {
            if (next is OffsetInstruction || !next.opcode.canContinue() ||
                (next.opcode.setsRegister() && (next as? OneRegisterInstruction)?.registerA == uri.registerA)
            ) break
            if ((next.ref() as? StringReference)?.string == MP4) mp4 = true
            val invoke = next as? FiveRegisterInstruction ?: continue
            val methodRef = next.ref() as? MethodReference ?: continue
            if (mp4 && next.opcode == Opcode.INVOKE_VIRTUAL && invoke.registerCount == 3 &&
                invoke.registerD == uri.registerA && methodRef.parameterTypes.size == 2 &&
                methodRef.parameterTypes.first() == URI && methodRef.parameterTypes.last().startsWith('L') &&
                methodRef.returnType.startsWith('L')
            ) return@mapIndexedNotNull VideoUploadCall(i, call.registerC, methodRef)
        }
        null
    }.singleOrNull()
}

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference

/** Validate the photo MIME branches and the same enqueue client used by the video route. */
internal fun localPhotoUriCall(code: List<Instruction>, enqueue: MethodReference): Pair<Int, Int>? {
    val offsets = IntArray(code.size)
    for (i in 1 until code.size) offsets[i] = offsets[i - 1] + code[i - 1].codeUnits
    val uploadIndex = code.indices.singleOrNull { i ->
        val op = code[i]
        op.opcode == Opcode.INVOKE_VIRTUAL && op.ref() == enqueue
    } ?: return null
    val upload = code[uploadIndex] as? FiveRegisterInstruction ?: return null
    if (upload.registerCount != 3) return null
    return (maxOf(0, uploadIndex - 36) until uploadIndex).mapNotNull { i ->
        val call = code[i] as? FiveRegisterInstruction ?: return@mapNotNull null
        val target = call.ref() as? MethodReference ?: return@mapNotNull null
        val result = code.getOrNull(i + 1) as? OneRegisterInstruction ?: return@mapNotNull null
        if (call.opcode != Opcode.INVOKE_STATIC || call.registerCount != 1 || target.definingClass != URI ||
            target.name != "fromFile" || target.parameterTypes != listOf(FILE) || target.returnType != URI ||
            result.opcode != Opcode.MOVE_RESULT_OBJECT || result.registerA != upload.registerD
        ) return@mapNotNull null
        val body = i + 2 until uploadIndex
        if (body.none { (code[it].ref() as? StringReference)?.string == "image/webp" } || body.any { j ->
                val step = code[j]
                val dest = (step as? OneRegisterInstruction)?.registerA
                val writesUri = step.opcode.setsRegister() &&
                    (dest == result.registerA || step.opcode.setsWideRegister() && dest == result.registerA - 1)
                val branch = step as? OffsetInstruction
                writesUri || if (branch == null) !step.opcode.canContinue() else
                    step.opcode !in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.GOTO, Opcode.GOTO_16) ||
                        branch.codeOffset <= 0 || offsets[j] + branch.codeOffset !in offsets[j + 1]..offsets[uploadIndex]
            }
        ) return@mapNotNull null
        i to call.registerC
    }.singleOrNull()
}
