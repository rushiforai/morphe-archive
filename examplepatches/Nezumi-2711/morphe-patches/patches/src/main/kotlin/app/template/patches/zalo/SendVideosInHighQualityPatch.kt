package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Send videos in high quality (issue 117). Only the settings of the compression job itself are raised. Zalo's own
// config stays as it is, because the video picker uses it to decide how much of a long video has to be cut.
private const val SEND_VIDEO_QUALITY = "Lapp/template/extension/zalo/video/SendVideoQuality;"
private const val COMPRESS_CONFIG = "Lcom/zing/zalo/config/VideoNativeCompressConfig;"
private const val PROCESS_VIDEO_PARAM = "Lcom/zing/zalo/media/pojo/ProcessVideoParam;"

/** `b430.b(param, config, target)`: fills in the resolution, bitrate and frame rate of a compression job. */
private object FillVideoJobFingerprint : Fingerprint(
    returnType = PROCESS_VIDEO_PARAM,
    parameters = listOf(PROCESS_VIDEO_PARAM, "Lcom/zing/zalo/config/media/video/e;", "L"),
)

@Suppress("unused")
val sendVideosInHighQualityPatch = patch(
    name = "Send videos in high quality",
    description = "Adds a setting to send chat videos at up to 1080p, 8 Mbps and 60 fps. Longer videos get a lower " +
        "bitrate to stay within Zalo's size limit. Off by default.",
    default = true,
) {
    category("Media & files")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.SEND_VIDEOS_IN_HIGH_QUALITY)

        check(FillVideoJobFingerprint.matchAll(1..1).size == 1)
        val fillJob = FillVideoJobFingerprint.method
        val instructions = fillJob.implementation!!.instructions.toList()
        val read = instructions.withIndex().single { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.returnType == COMPRESS_CONFIG && it.parameterTypes.isEmpty()
            } == true
        }.index
        val result = instructions[read + 1]
        check(read == 0 && result.opcode == Opcode.MOVE_RESULT_OBJECT) { "Send videos in high quality: config read moved" }
        val config = (result as OneRegisterInstruction).registerA
        check(config < 16 && fillJob.implementation!!.registerCount <= 16) { "Send videos in high quality: too many registers" }
        fillJob.addInstructions(read + 2, """
            invoke-static {v$config, p0, p1, p2}, $SEND_VIDEO_QUALITY->raise(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$config
            check-cast v$config, $COMPRESS_CONFIG
        """.trimIndent())

        registerHooks(PatchId.SEND_VIDEOS_IN_HIGH_QUALITY, fillJob)
        attachNezumiSettings("attachSendVideosInHighQuality")
    }
}
