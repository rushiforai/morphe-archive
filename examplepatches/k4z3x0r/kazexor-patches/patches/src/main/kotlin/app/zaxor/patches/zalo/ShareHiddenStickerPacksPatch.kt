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
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object StickerPackToJsonFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string(",\"isFree\":"),
        string(",\"iconPreview\":"),
        string(",\"is_hidden\":"),
    ),
)

private object StickerPackOptionsClickFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("tip.csc.sticker.promotion")),
)

private object ChatStickerBubbleShareFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Map;", name = "get"),
        literal(5L),
    ),
    custom = { method, _ ->
        val insns = method.implementation?.instructions?.toList()
        insns != null &&
            insns.any { it.opcode == Opcode.CMPL_DOUBLE } &&
            insns.any { it.opcode == Opcode.IGET }
    },
)

@Suppress("unused")
val shareHiddenStickerPacksPatch = patch(
    name = "Share hidden sticker packs",
    description = "Opt-in toggle in Zaxor Settings to bypass the hidden-pack share restriction in both the sticker panel and chat sticker bubbles.",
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
        registerApplied(PatchId.SHARE_HIDDEN_STICKER_PACKS)
        check(StickerPackToJsonFingerprint.matchAll(1..1).size == 1)
        check(StickerPackOptionsClickFingerprint.matchAll(1..1).size == 1)
        check(ChatStickerBubbleShareFingerprint.matchAll(1..1).size == 1)

        // Dynamically resolve the int `is_hidden` field on Zalo's sticker pack model via its JSON serializer.
        val toJsonMethod = StickerPackToJsonFingerprint.method
        val stickerClass = toJsonMethod.definingClass
        val toJsonInsns = toJsonMethod.implementation!!.instructions.toList()
        val hiddenStrIdx = toJsonInsns.indices.single { idx ->
            ((toJsonInsns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == ",\"is_hidden\":"
        }
        val hiddenFieldName = (hiddenStrIdx + 1 until minOf(hiddenStrIdx + 8, toJsonInsns.size))
            .mapNotNull { idx ->
                val ins = toJsonInsns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                if (ins.opcode == Opcode.IGET && ref != null && ref.definingClass == stickerClass && ref.type == "I") {
                    ref.name
                } else {
                    null
                }
            }
            .single()

        fun filterHiddenFieldRead(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
            val insns = method.implementation!!.instructions.toList()
            val hiddenReadIdx = insns.indices.single { idx ->
                val ins = insns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                ins.opcode == Opcode.IGET &&
                    ref != null &&
                    ref.definingClass == stickerClass &&
                    ref.name == hiddenFieldName &&
                    ref.type == "I"
            }
            val reg = (insns[hiddenReadIdx] as TwoRegisterInstruction).registerA
            method.addInstructions(
                hiddenReadIdx + 1,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterHiddenStickerPackFlag(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 1. Sticker panel options click handler (Lg3p;->y) + 2. Chat sticker bubble share gate (Lu4p;->o).
        val clickMethod = StickerPackOptionsClickFingerprint.method
        val bubbleShareMethod = ChatStickerBubbleShareFingerprint.method

        filterHiddenFieldRead(clickMethod)
        filterHiddenFieldRead(bubbleShareMethod)

        registerHooks(PatchId.SHARE_HIDDEN_STICKER_PACKS, clickMethod, bubbleShareMethod)
        attachZaxorSettings("attachShareHiddenStickerPacks")
    }
}
