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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ChatPresenter.C9(StickerModel, int, StickerEvent) — central sticker send dispatcher.
private object SendStickerFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "I", "L"),
    filters = listOf(
        string("showStickerTip"),
        fieldAccess(opcode = Opcode.SGET, name = "str_sticker_preview_tip"),
    ),
)

@Suppress("unused")
val confirmStickerSendPatch = patch(
    name = "Confirm before sending stickers",
    description = "Opt-in double-tap protection in Zaxor Settings to prevent accidentally sending stickers on a single tap.",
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
        registerApplied(PatchId.CONFIRM_BEFORE_SENDING_STICKERS)
        check(SendStickerFingerprint.matchAll(1..1).size == 1)
        val method = SendStickerFingerprint.method
        val stickerType = method.parameterTypes[0].toString()

        // Dynamically resolve the sticker id ("id") and category id ("catId") int fields from StickerModel.<init>(JSONObject).
        val jsonCtor = classDefBy(stickerType).methods.single {
            it.name == "<init>" && it.parameterTypes == listOf("Lorg/json/JSONObject;")
        }
        val ctorInsns = jsonCtor.implementation!!.instructions.toList()

        fun findIntFieldAfterString(key: String): FieldReference {
            val keyIdx = ctorInsns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == key
            }
            check(keyIdx >= 0) { "StickerModel.<init>(JSONObject) missing key \"$key\"" }
            return ctorInsns.drop(keyIdx + 1).take(10)
                .filter { it.opcode == Opcode.IPUT || it.opcode == Opcode.IGET }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .first { it.definingClass == stickerType && it.type == "I" }
        }

        val idField = findIntFieldAfterString("id")
        val catField = findIntFieldAfterString("catId")

        val impl = method.implementation!!
        check(impl.registerCount - 4 >= 3) { "SendSticker method has fewer than 3 free local registers" }
        val first = impl.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v2, p1
                if-eqz v2, :zaxor_send_sticker
                iget v0, v2, $stickerType->${idField.name}:I
                iget v1, v2, $stickerType->${catField.name}:I
                invoke-static {v0, v1}, $STICKER_SEND_GUARD->shouldAllowSend(II)Z
                move-result v0
                if-nez v0, :zaxor_send_sticker
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_send_sticker", first),
        )

        registerHooks(PatchId.CONFIRM_BEFORE_SENDING_STICKERS, method)
        attachZaxorSettings("attachConfirmStickerSend")
    }
}
