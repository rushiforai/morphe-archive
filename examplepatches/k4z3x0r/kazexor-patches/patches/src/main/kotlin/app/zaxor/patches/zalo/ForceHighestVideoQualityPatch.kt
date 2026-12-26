/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ForceHighestVideoQualityPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor ZaloPolicyKernel video quality override

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val VIDEO_COMPRESS_CONFIG = "Lcom/zing/zalo/config/VideoNativeCompressConfig;"
private const val VIDEO_COMPRESS_ENCODER = "Lcom/zing/zalo/videoencode/VideoNativeCompressEncoder;"
private const val ZVIDEO_TRANSCODE = "Lcom/zing/zalo/zvideotranscode/ZVideoTranscode;"

private object VideoCompressEncoderRunFingerprint : Fingerprint(
    definingClass = VIDEO_COMPRESS_ENCODER,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("[VNCE] Start transcode"), string("104857600")),
)

private object VideoCompressResolutionFingerprint : Fingerprint(
    definingClass = VIDEO_COMPRESS_CONFIG,
    returnType = "F",
    parameters = emptyList(),
    filters = listOf(string("1080p"), string("720p")),
)

private object VideoCompressParseFingerprint : Fingerprint(
    definingClass = VIDEO_COMPRESS_CONFIG,
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(string("bitrate"), string("bitrateBlend")),
)

internal val forceHighestVideoQualityPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.FORCE_HIGHEST_VIDEO_QUALITY)
        check(VideoCompressResolutionFingerprint.matchAll(1..1).size == 1)
        check(VideoCompressParseFingerprint.matchAll(1..1).size == 1)

        // 1. Resolution cap getter -> 1080.0f when forced high quality is enabled.
        val resMethod = VideoCompressResolutionFingerprint.method
        ZaloPolicyKernel.bindFloatOverrideEntry(
            method = resMethod,
            helperClass = ZAXOR_EXTRAS,
            predicateMethod = "isHighVideoQualityForced",
            overrideValue = 1080.0f,
            labelName = "zaxor_original_video_res",
        )

        // 2. JSON parse method: apply 8 Mbps / 60 fps override immediately after internal clamp helper.
        val parseMethod = VideoCompressParseFingerprint.method
        val parseInstructions = parseMethod.implementation!!.instructions.toList()
        val zeroArgSelfCalls = parseInstructions.indices.filter { i ->
            val ins = parseInstructions[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ref != null &&
                ref.definingClass == VIDEO_COMPRESS_CONFIG &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == "V"
        }
        val applyIndex = zeroArgSelfCalls.single()
        check(parseInstructions[applyIndex + 1].opcode == Opcode.RETURN_VOID)
        val selfReg = when (val ins = parseInstructions[applyIndex]) {
            is FiveRegisterInstruction -> ins.registerC
            is RegisterRangeInstruction -> ins.startRegister
            else -> error("Unexpected invoke form at VideoNativeCompressConfig parse clamp site")
        }
        val jsonRegister = parseMethod.implementation!!.registerCount - 1
        check(selfReg == jsonRegister - 1)
        val fields = listOf("resolution", "bitrate", "bitrateBlend", "frameRate", "profile", "preset").map { key ->
            val read = (1 until applyIndex - 2).single { index ->
                val invoke = parseInstructions[index] as? FiveRegisterInstruction ?: return@single false
                val ref = (invoke as? ReferenceInstruction)?.reference as? MethodReference ?: return@single false
                if (invoke.opcode != Opcode.INVOKE_STATIC || invoke.registerCount != 3 ||
                    invoke.registerE != jsonRegister || ref.definingClass != VIDEO_COMPRESS_CONFIG ||
                    ref.parameterTypes.map(CharSequence::toString) !=
                        listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lorg/json/JSONObject;") ||
                    ref.returnType != "Ljava/lang/String;"
                ) return@single false
                val keyLoad = parseInstructions.subList(maxOf(0, index - 2), index).lastOrNull {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        (it as OneRegisterInstruction).registerA == invoke.registerC
                } as? ReferenceInstruction
                (keyLoad?.reference as? StringReference)?.string == key
            }
            val result = parseInstructions[read + 1] as OneRegisterInstruction
            val store = parseInstructions[read + 2] as TwoRegisterInstruction
            val field = (store as ReferenceInstruction).reference as FieldReference
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT && store.opcode == Opcode.IPUT_OBJECT &&
                store.registerA == result.registerA && store.registerB == selfReg &&
                field.definingClass == VIDEO_COMPRESS_CONFIG && field.type == "Ljava/lang/String;")
            field.name
        }
        check(fields.distinct().size == fields.size)
        bakeStringStub(ZAXOR_EXTRAS, "bakedVideoConfigFields", fields.joinToString(","))
        parseMethod.addInstructions(
            applyIndex + 1,
            "invoke-static/range {v$selfReg .. v$selfReg}, $ZAXOR_EXTRAS->applyHighVideoQuality(Ljava/lang/Object;)V",
        )

        // 3. Primary 6-arg <init>(6x String)V: also upgrade default-constructed instances.
        val configClass = mutableClassDefBy(VIDEO_COMPRESS_CONFIG)
        val primaryCtor = configClass.methods.single {
            it.name == "<init>" && it.parameterTypes.size == 6 &&
                it.parameterTypes.all { t -> t.toString() == "Ljava/lang/String;" }
        }
        val ctorInstructions = primaryCtor.implementation!!.instructions.toList()
        check(ctorInstructions.last().opcode == Opcode.RETURN_VOID) {
            "Expected VideoNativeCompressConfig.<init>(6x String) to end with return-void"
        }
        app.zaxor.patches.shared.insertSafeReturnVoidHook(
            primaryCtor,
            "invoke-static/range {p0 .. p0}, $ZAXOR_EXTRAS->applyHighVideoQuality(Ljava/lang/Object;)V",
            "Zalo/VideoCompressConfigCtor",
            0,
        )

        // 4. Native transcode runner: lift 100 MB maxSize clamp, bitrate cap, and preset when Skip Re-Encode is ON.
        check(VideoCompressEncoderRunFingerprint.matchAll(1..1).size == 1)
        val encoderRun = VideoCompressEncoderRunFingerprint.method
        val encInsns = checkNotNull(encoderRun.implementation).instructions.toList()
        val edits = mutableListOf<Pair<Int, () -> Unit>>()
        for (i in encInsns.indices) {
            val ins = encInsns[i]
            if (ins.opcode == Opcode.CONST_STRING &&
                ((ins as ReferenceInstruction).reference as? StringReference)?.string == "104857600"
            ) {
                val reg = (ins as OneRegisterInstruction).registerA
                edits.add((i + 1) to {
                    ZaloPolicyKernel.bindSingleObjectFilter(
                        encoderRun, i + 1, reg, ZAXOR_EXTRAS, "videoMaxSizeLimitString", "Ljava/lang/String;",
                    )
                })
                continue
            }
            if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
            val mRef = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (mRef.definingClass != ZVIDEO_TRANSCODE) continue
            val argReg = when (ins) {
                is FiveRegisterInstruction -> ins.registerC
                is RegisterRangeInstruction -> ins.startRegister
                else -> continue
            }
            when (mRef.name) {
                "setMaxSize" -> edits.add(i to {
                    ZaloPolicyKernel.bindSingleIntFilter(encoderRun, i, argReg, ZAXOR_EXTRAS, "videoMaxSizeLimitBytes")
                })
                "setBitrate" -> edits.add(i to {
                    ZaloPolicyKernel.bindSingleIntFilter(encoderRun, i, argReg, ZAXOR_EXTRAS, "videoBitrateCap")
                })
                "setPreset" -> edits.add(i to {
                    ZaloPolicyKernel.bindSingleObjectFilter(
                        encoderRun, i, argReg, ZAXOR_EXTRAS, "videoPresetOverride", "Ljava/lang/String;",
                    )
                })
            }
        }
        check(edits.size >= 4) {
            "Expected >=4 ZVideoTranscode filter sites in VideoNativeCompressEncoder, found ${edits.size}"
        }
        edits.sortedByDescending { it.first }.forEach { it.second() }

        registerHooks(PatchId.FORCE_HIGHEST_VIDEO_QUALITY, resMethod, parseMethod, primaryCtor, encoderRun)
        attachZaxorSettings("attachHighVideoQuality")
    }
}
