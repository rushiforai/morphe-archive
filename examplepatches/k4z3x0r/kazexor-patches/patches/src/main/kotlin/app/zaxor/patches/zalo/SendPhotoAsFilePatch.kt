/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PHOTO_ORIGINAL_NAME = "CHAT_PHOTO_ORIGINAL"
private const val PHOTO_HD_NAME = "CHAT_PHOTO_HD"
private const val PHOTO_QUALITY_ORIGINAL_NAME = "ORIGINAL"

/**
 * The native quality resolver downgrades ORIGINAL to HD when Zalo's entitlement/configuration
 * checks fail. Its existing picker and upload pipeline already support ORIGINAL, so the patch
 * unlocks both sides natively: the two static entitlement predicates called by this resolver
 * (feature enabled / subscription active, shared with the picker gate) are forced to true, and the
 * HD fallback is replaced with ORIGINAL. This keeps the native quality choices and avoids the
 * file-attachment path.
 */
private object NativePhotoQualityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("I", "L", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "Z"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = PHOTO_ORIGINAL_NAME),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Z", parameters = emptyList()),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "Ljava/lang/Object;"),
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "Z", parameters = emptyList()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = PHOTO_HD_NAME),
    ),
)

private object ShareViewOriginalPhotoFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/zviews/share/ShareView;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("bol_extra_photo_hd"),
        string("bol_extra_photo_original"),
        string("EXTRA_FROM_ACTION_LIST_MEDIA_PICKER"),
    ),
)

private object SendImageClipboardPasteFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z", "Ljava/lang/String;",
        "L", "L", "I", "L", "L",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "isEmpty"),
    ),
)

internal val sendPhotoAsFilePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SEND_PHOTOS_IN_ORIGINAL_QUALITY)
        check(NativePhotoQualityFingerprint.matchAll(1..1).size == 1)
        val method = NativePhotoQualityFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        fun fieldNameAt(index: Int): String? =
            (instructions[index] as? ReferenceInstruction)?.takeIf { it.opcode == Opcode.SGET_OBJECT }
                ?.reference?.let { (it as? FieldReference)?.name }
        val hdIndex = instructions.indices.indexOfFirst { fieldNameAt(it) == PHOTO_HD_NAME }
        check(hdIndex > 0) { "Native original-photo fallback was not found" }
        val originalIndex = instructions.take(hdIndex).indices.indexOfFirst { fieldNameAt(it) == PHOTO_ORIGINAL_NAME }
        check(originalIndex >= 0) { "Native original-photo enum was not found before the fallback" }
        val originalRef = (instructions[originalIndex] as ReferenceInstruction).reference as FieldReference
        val register = (instructions[hdIndex] as OneRegisterInstruction).registerA

        // The two no-arg static boolean predicates evaluated before the fallback are the
        // entitlement gates; the picker UI and MediaItem flags consult the same methods.
        val gates = instructions.subList(originalIndex, hdIndex)
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
            .filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }
            .distinct()
        check(gates.size == 2) { "Expected 2 entitlement predicates but found ${gates.size}" }
        val gateMethods = gates.mapIndexed { idx, gate ->
            mutableClassDefBy(gate.definingClass).methods
                .single { it.name == gate.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
                .apply {
                    val first = implementation!!.instructions.first()
                    addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CHAT_OPTIONS->isOriginalOrHdPhotoEnabled()Z
                            move-result v0
                            if-eqz v0, :zaxor_photo_gate_orig_$idx
                            const/4 v0, 0x1
                            return v0
                        """.trimIndent(),
                        ExternalLabel("zaxor_photo_gate_orig_$idx", first),
                    )
                }
        }

        // The picker's default quality resolver (static ()I on the same class) is consumed per chat
        // thread on first open and cached, so the user can still change it afterwards. Make it
        // default to ORIGINAL instead of the remembered/HD value.
        val gateClass = mutableClassDefBy(gates.first().definingClass)
        fun originalRefs(method: com.android.tools.smali.dexlib2.iface.Method) =
            method.implementation?.instructions?.count { instruction ->
                (instruction as? ReferenceInstruction)?.reference.let { ref ->
                    ref is FieldReference && ref.name == PHOTO_QUALITY_ORIGINAL_NAME
                }
            } ?: 0
        // The default resolver references ORIGINAL in its clamp branches, more than the
        // saved-selection reader does.
        val candidates = gateClass.methods
            .filter {
                it.parameterTypes.isEmpty() && it.returnType == "I" &&
                    it.accessFlags and AccessFlags.STATIC.value != 0
            }
            .sortedByDescending { originalRefs(it) }
        check(candidates.size >= 2 && originalRefs(candidates[0]) > originalRefs(candidates[1])) {
            "Default photo quality resolver was not uniquely identified"
        }
        val defaultQuality = candidates.first()
        val defaultInstructions = defaultQuality.implementation!!.instructions.toList()
        val enumIndex = defaultInstructions.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                ((it as ReferenceInstruction).reference as? FieldReference)?.name == PHOTO_QUALITY_ORIGINAL_NAME
        }
        val enumRef = (defaultInstructions[enumIndex] as ReferenceInstruction).reference as FieldReference
        val valueRef = (defaultInstructions.drop(enumIndex + 1).first { it.opcode == Opcode.IGET } as ReferenceInstruction).reference as FieldReference
        val hdEnumField = app.morphe.patcher.patch.classDefBy(enumRef.definingClass).fields
            .single { it.name == "HD" && it.type == enumRef.type }
        val defaultFirst = defaultInstructions.first()
        defaultQuality.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $CHAT_OPTIONS->isOriginalPhotoQualityEnabled()Z
                move-result v0
                if-eqz v0, :zaxor_photo_check_hd
                sget-object v0, ${enumRef.definingClass}->${enumRef.name}:${enumRef.type}
                iget v0, v0, ${valueRef.definingClass}->${valueRef.name}:${valueRef.type}
                return v0
                :zaxor_photo_check_hd
                invoke-static {}, $CHAT_OPTIONS->isHdPhotoDefaultEnabled()Z
                move-result v0
                if-eqz v0, :zaxor_photo_default_orig
                sget-object v0, ${enumRef.definingClass}->${hdEnumField.name}:${hdEnumField.type}
                iget v0, v0, ${valueRef.definingClass}->${valueRef.name}:${valueRef.type}
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_photo_default_orig", defaultFirst),
        )

        val hdRef = (instructions[hdIndex] as ReferenceInstruction).reference as FieldReference
        check(hdIndex + 1 < instructions.size) { "Expected instruction after CHAT_PHOTO_HD fallback" }
        val afterHd = instructions[hdIndex + 1]
        // Replace instructions[hdIndex] in-place so incoming conditional branch labels from both
        // entitlement checks land directly on the runtime toggle guard instead of skipping past it.
        method.replaceInstruction(hdIndex, "invoke-static {}, $CHAT_OPTIONS->isOriginalPhotoQualityEnabled()Z")
        method.addInstructionsWithLabels(
            hdIndex + 1,
            """
                move-result v$register
                if-eqz v$register, :zaxor_photo_hd_fallback
                sget-object v$register, ${originalRef.definingClass}->${originalRef.name}:${originalRef.type}
                goto :zaxor_photo_after_hd
                :zaxor_photo_hd_fallback
                sget-object v$register, ${hdRef.definingClass}->${hdRef.name}:${hdRef.type}
            """.trimIndent(),
            ExternalLabel("zaxor_photo_after_hd", afterHd),
        )
        // Also upgrade ShareView's real incoming share parser (w7) so photos shared from
        // Android Gallery or external apps default to original quality when enabled.
        check(ShareViewOriginalPhotoFingerprint.matchAll(1..1).size == 1)
        val shareView = ShareViewOriginalPhotoFingerprint.method
        val shareInsns = shareView.implementation!!.instructions.toList()
        val liveKeyRegs = HashMap<Int, String>()
        val shareSites = mutableListOf<Triple<Int, Int, String>>()
        for (i in 0 until shareInsns.size - 1) {
            val insn = shareInsns[i]
            if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                val reg = (insn as OneRegisterInstruction).registerA
                val s = ((insn as ReferenceInstruction).reference as? StringReference)?.string
                if (s == "bol_extra_photo_hd" || s == "bol_extra_photo_original") {
                    liveKeyRegs[reg] = s
                } else {
                    liveKeyRegs.remove(reg)
                }
                continue
            }
            if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                val ref = (insn as ReferenceInstruction).reference as? MethodReference
                if (ref != null && ref.definingClass == "Landroid/os/BaseBundle;" && ref.name == "getBoolean"
                        && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")) {
                    val keyReg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerD
                        is RegisterRangeInstruction -> insn.startRegister + 1
                        else -> -1
                    }
                    val moveInsn = shareInsns[i + 1]
                    val keyName = liveKeyRegs[keyReg]
                    if (keyName != null && moveInsn.opcode == Opcode.MOVE_RESULT) {
                        shareSites += Triple(i + 1, (moveInsn as OneRegisterInstruction).registerA, keyName)
                    }
                }
                continue
            }
            if (insn.opcode.setsRegister() && insn is OneRegisterInstruction) {
                liveKeyRegs.remove(insn.registerA)
            }
        }
        check(shareSites.size in 2..4) { "Expected 2..4 ShareView incoming photo quality flags, found ${shareSites.size}" }
        for ((moveIdx, reg, keyName) in shareSites.sortedByDescending { it.first }) {
            val helper = if (keyName == "bol_extra_photo_hd") "preferHdPhotoFlag" else "preferOriginalPhotoFlag"
            shareView.addInstructions(
                moveIdx + 1,
                """
                    invoke-static/range {v$reg .. v$reg}, $CHAT_OPTIONS->$helper(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // In-app camera send helper (9-arg static method in ChatRichContentPhoto sender class):
        // force isHd=true & isOriginal=true when source == "chat_send".
        val richPhotoClasses = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { cls ->
            val hasMarker = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins as? ReferenceInstruction)?.reference.let { it as? StringReference }
                        ?.string == "invalid original rich content. Must be ChatRichContentPhoto"
                } == true
            }
            if (hasMarker) richPhotoClasses += cls
        }
        check(richPhotoClasses.size == 1) { "Expected 1 ChatRichContentPhoto sender class, found ${richPhotoClasses.size}" }
        val camSendMethod = mutableClassDefBy(richPhotoClasses.single().type).methods.single { m ->
            m.returnType == "V" &&
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.map(CharSequence::toString).let { p ->
                    p.size == 9 &&
                        p[0] == "Ljava/lang/String;" && p[1] == "Ljava/lang/String;" &&
                        p[2] == "Z" && p[3] == "Z" &&
                        p[4] == "Ljava/lang/String;" && p[5] == "Ljava/lang/String;" &&
                        p[6] == "I" && p[7] == "J"
                }
        }
        // Static 9-arg method with one J param occupies 10 parameter registers; reserve v0 and v1 for the local policy.
        check(camSendMethod.implementation!!.registerCount >= 12) {
            "Camera send helper requires free locals v0 and v1: regs=${camSendMethod.implementation!!.registerCount}"
        }
        val policy = "Lapp/zaxor/extension/zalo/settings/ChatPhotoPolicy;"
        val camSendFirst = camSendMethod.implementation!!.instructions.first()
        camSendMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p5
                invoke-static {v0, v1}, $policy->camera(Ljava/lang/String;Ljava/lang/String;)I
                move-result v0
                if-eqz v0, :camera_inherit
                const/4 v1, 0x1
                if-eq v0, v1, :zaxor_cam_send_orig
                const/16 p2, 0x1
                goto :zaxor_cam_send_orig
                :camera_inherit
                invoke-static/range {p5 .. p5}, $CHAT_OPTIONS->shouldForceHdCameraPhoto(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_cam_send_orig
                const/16 p2, 0x1
                invoke-static/range {p5 .. p5}, $CHAT_OPTIONS->shouldForceOriginalCameraPhoto(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_cam_send_orig
                const/16 p3, 0x1
            """.trimIndent(),
            ExternalLabel("zaxor_cam_send_orig", camSendFirst),
        )

        // Clipboard-pasted photo send (10-arg sendImg with src == 50): force isHd=true (and isOriginal=true in original mode).
        check(SendImageClipboardPasteFingerprint.matchAll(1..1).size == 1)
        val pasteSend = SendImageClipboardPasteFingerprint.method
        // Non-static 10-arg method occupies 11 parameter registers; reserve v0 and v1 for the local policy.
        check(pasteSend.implementation!!.registerCount >= 13) {
            "Clipboard paste send helper requires free locals v0 and v1: regs=${pasteSend.implementation!!.registerCount}"
        }
        // The first String can be empty. Read the sender's own ChatView, never the last active chat.
        val pasteCode = pasteSend.implementation!!.instructions.toList()
        val receiver = pasteSend.implementation!!.registerCount - 11
        val viewField = pasteCode.zipWithNext().mapNotNull { (load, cast) ->
            if (load.opcode != Opcode.IGET_OBJECT || cast.opcode != Opcode.CHECK_CAST ||
                (cast as? ReferenceInstruction)?.reference.toString() != ZALO_CHAT_VIEW ||
                (load as TwoRegisterInstruction).registerB != receiver ||
                load.registerA != (cast as OneRegisterInstruction).registerA
            ) return@mapNotNull null
            (load as ReferenceInstruction).reference as? FieldReference
        }.distinct().single()
        val pasteSendFirst = pasteSend.implementation!!.instructions.first()
        pasteSend.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, $viewField
                move/from16 v1, p8
                invoke-static {v0, v1}, $policy->paste(Ljava/lang/Object;I)I
                move-result v0
                if-eqz v0, :paste_inherit
                const/4 v1, 0x1
                if-eq v0, v1, :zaxor_paste_send_orig
                const/16 p3, 0x1
                goto :zaxor_paste_send_orig
                :paste_inherit
                invoke-static/range {p8 .. p8}, $CHAT_OPTIONS->shouldForceHdClipboardPhoto(I)Z
                move-result v0
                if-eqz v0, :zaxor_paste_send_orig
                const/16 p3, 0x1
                invoke-static/range {p8 .. p8}, $CHAT_OPTIONS->shouldForceOriginalClipboardPhoto(I)Z
                move-result v0
                if-eqz v0, :zaxor_paste_send_orig
                const/16 p4, 0x1
            """.trimIndent(),
            ExternalLabel("zaxor_paste_send_orig", pasteSendFirst),
        )

        registerHooks(
            PatchId.SEND_PHOTOS_IN_ORIGINAL_QUALITY,
            *gateMethods.toTypedArray(), defaultQuality, method, shareView, camSendMethod, pasteSend,
        )
        attachZaxorSettings("attachOriginalPhotos")
    }
}
