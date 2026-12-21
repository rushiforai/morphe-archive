/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.tizentube.patches.quality

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.tizentube.patches.shared.Constants.COMPATIBILITY_TIZENTUBE_COBALT
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HELPER = "Lapp/jigar/extension/TizenTube4k;"
private const val MEDIA_CODEC_UTIL = "Ldev/cobalt/media/MediaCodecUtil;"
private const val VIDEO_CAPS = "Landroid/media/MediaCodecInfo\$VideoCapabilities;"

private val getSystemDisplaySizeFingerprint = Fingerprint(
    definingClass = "Ldev/cobalt/util/DisplayUtil;",
    name = "getSystemDisplaySize",
    returnType = "Landroid/util/Size;",
    parameters = emptyList(),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val isSizeSupportedFingerprint = Fingerprint(
    definingClass = MEDIA_CODEC_UTIL,
    name = "isSizeSupported",
    returnType = "Z",
    parameters = listOf(VIDEO_CAPS, "I", "I"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val areSizeAndRateSupportedFingerprint = Fingerprint(
    definingClass = MEDIA_CODEC_UTIL,
    name = "areSizeAndRateSupported",
    returnType = "Z",
    parameters = listOf(VIDEO_CAPS, "I", "I", "D"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val getVideoWidthRangeFingerprint = Fingerprint(
    definingClass = MEDIA_CODEC_UTIL,
    name = "getVideoWidthRange",
    returnType = "Landroid/util/Range;",
    parameters = listOf(VIDEO_CAPS),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val getVideoHeightRangeFingerprint = Fingerprint(
    definingClass = MEDIA_CODEC_UTIL,
    name = "getVideoHeightRange",
    returnType = "Landroid/util/Range;",
    parameters = listOf(VIDEO_CAPS),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val getVideoBitrateRangeFingerprint = Fingerprint(
    definingClass = MEDIA_CODEC_UTIL,
    name = "getVideoBitrateRange",
    returnType = "Landroid/util/Range;",
    parameters = listOf(VIDEO_CAPS),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val getVideoFrameRateRangeFingerprint = Fingerprint(
    definingClass = MEDIA_CODEC_UTIL,
    name = "getVideoFrameRateRange",
    returnType = "Landroid/util/Range;",
    parameters = listOf(VIDEO_CAPS),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val createVideoMediaCodecBridgeFingerprint = Fingerprint(
    definingClass = "Ldev/cobalt/media/MediaCodecBridge;",
    name = "createVideoMediaCodecBridge",
    returnType = "V",
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private fun formatStaticInvoke(instruction: Instruction, target: String): String? = when (instruction) {
    is FiveRegisterInstruction -> {
        val regs = listOf(
            instruction.registerC,
            instruction.registerD,
            instruction.registerE,
            instruction.registerF,
            instruction.registerG,
        ).take(instruction.registerCount).joinToString(", ") { "v$it" }
        "invoke-static {$regs}, $target"
    }
    is RegisterRangeInstruction -> {
        val start = instruction.startRegister
        val end = start + instruction.registerCount - 1
        "invoke-static/range {v$start .. v$end}, $target"
    }
    else -> null
}

@Suppress("unused")
val unlockTrue4kPatch = bytecodePatch(
    name = "Unlock true 4K quality",
    description = "Reports 3840x2160 display and 4K60 decoder capability so YouTube TV serves 2160p quality options on 720p/1080p TVs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIZENTUBE_COBALT)
    extendWith("extensions/extension.mpe")

    execute {
        getSystemDisplaySizeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HELPER->getDisplaySize()Landroid/util/Size;
                move-result-object v0
                return-object v0
            """,
        )

        isSizeSupportedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $HELPER->isSizeSupported(${VIDEO_CAPS}II)Z
                move-result v0
                return v0
            """,
        )

        areSizeAndRateSupportedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2, p3, p4}, $HELPER->areSizeAndRateSupported(${VIDEO_CAPS}IID)Z
                move-result v0
                return v0
            """,
        )

        getVideoWidthRangeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HELPER->getVideoWidthRange()Landroid/util/Range;
                move-result-object v0
                return-object v0
            """,
        )

        getVideoHeightRangeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HELPER->getVideoHeightRange()Landroid/util/Range;
                move-result-object v0
                return-object v0
            """,
        )

        getVideoBitrateRangeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HELPER->getVideoBitrateRange()Landroid/util/Range;
                move-result-object v0
                return-object v0
            """,
        )

        getVideoFrameRateRangeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HELPER->getVideoFrameRateRange()Landroid/util/Range;
                move-result-object v0
                return-object v0
            """,
        )

        createVideoMediaCodecBridgeFingerprint.methodOrNull?.let { bridgeMethod ->
            val impl = bridgeMethod.implementation ?: return@let
            val rewrites = mutableListOf<Pair<Int, String>>()
            impl.instructions.forEachIndexed { index, insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    return@forEachIndexed
                }
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (ref.definingClass != VIDEO_CAPS) return@forEachIndexed
                val target = when (ref.name) {
                    "getSupportedWidths" -> "$MEDIA_CODEC_UTIL->getVideoWidthRange($VIDEO_CAPS)Landroid/util/Range;"
                    "getSupportedHeights" -> "$MEDIA_CODEC_UTIL->getVideoHeightRange($VIDEO_CAPS)Landroid/util/Range;"
                    "isSizeSupported" -> "$MEDIA_CODEC_UTIL->isSizeSupported(${VIDEO_CAPS}II)Z"
                    "areSizeAndRateSupported" -> "$MEDIA_CODEC_UTIL->areSizeAndRateSupported(${VIDEO_CAPS}IID)Z"
                    else -> null
                } ?: return@forEachIndexed
                formatStaticInvoke(insn, target)?.let { rewrites.add(index to it) }
            }
            for ((index, smali) in rewrites) {
                bridgeMethod.replaceInstruction(index, smali)
            }
        }
    }
}
