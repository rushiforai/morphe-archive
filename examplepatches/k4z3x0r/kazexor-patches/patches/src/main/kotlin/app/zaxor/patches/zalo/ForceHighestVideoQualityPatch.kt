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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIDEO_COMPRESS_CONFIG = "Lcom/zing/zalo/config/VideoNativeCompressConfig;"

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

@Suppress("unused")
val forceHighestVideoQualityPatch = patch(
    name = "Force highest video quality",
    description = "Prefer 1080p, 8 Mbps, 60 fps when compressing outgoing videos instead of Zalo's lower defaults, toggleable in Zaxor Settings.",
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
        registerApplied(PatchId.FORCE_HIGHEST_VIDEO_QUALITY)
        check(VideoCompressResolutionFingerprint.matchAll(1..1).size == 1)
        check(VideoCompressParseFingerprint.matchAll(1..1).size == 1)

        // 1. b()F: return 1080.0f (IEEE 754 0x44870000) when enabled.
        val resMethod = VideoCompressResolutionFingerprint.method
        val resImpl = resMethod.implementation!!
        check(resImpl.registerCount - 1 >= 1) { "VideoNativeCompressConfig.b has no free local register" }
        val resFirst = resImpl.instructions.first()
        resMethod.addInstructionsWithLabels(0, """
            invoke-static {}, $ZAXOR_EXTRAS->isHighVideoQualityForced()Z
            move-result v0
            if-eqz v0, :zaxor_original_video_res
            const/high16 v0, 0x44870000
            return v0
        """.trimIndent(), ExternalLabel("zaxor_original_video_res", resFirst))

        // 2. g(JSONObject)V: upgrade a/b/c/d/e right AFTER c() so c()'s 3 Mbps clamp does not revert our 8 Mbps bitrate.
        val parseMethod = VideoCompressParseFingerprint.method
        val parseImpl = parseMethod.implementation!!
        val parseInstructions = parseImpl.instructions.toList()
        val applyIndex = parseInstructions.indices.single { i ->
            val ins = parseInstructions[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_VIRTUAL && ref != null &&
                ref.definingClass == VIDEO_COMPRESS_CONFIG &&
                ref.name == "c" &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == "V"
        }
        val selfReg = (parseInstructions[applyIndex] as FiveRegisterInstruction).registerC
        check(selfReg < 16) { "VideoNativeCompressConfig.g self register out of invoke range" }
        parseMethod.addInstructions(applyIndex + 1, """
            invoke-static {v$selfReg}, $ZAXOR_EXTRAS->applyHighVideoQuality(Ljava/lang/Object;)V
        """.trimIndent())

        // 3. Primary 6-arg <init>(6x String)V: also upgrade default-constructed instances (used when no server JSON arrived yet).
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

        registerHooks(PatchId.FORCE_HIGHEST_VIDEO_QUALITY, resMethod, parseMethod, primaryCtor)
        attachZaxorSettings("attachHighVideoQuality")
    }
}
