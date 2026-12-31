package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// High quality voice messages (issue 117). Zalo records AAC with a bitrate and sampling rate from its server
// config, and tells the server the sampling rate when it uploads. All of them must change together.
private const val VOICE_QUALITY = "Lapp/template/extension/zalo/voice/VoiceQuality;"
private const val BIT_RATE_KEY = "BIT_RATE_VOICE_MSG"
private const val SAMPLING_RATE_KEY = "SAMPLING_RATE_VOICE_MSG"
private const val MEDIA_RECORDER = "Landroid/media/MediaRecorder;"

/** `ehj.g0()` (sends while recording) and `jvd.c(Message)` (records to a file first, the fallback). */
private object VoiceRecorderFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(BIT_RATE_KEY),
        methodCall(definingClass = MEDIA_RECORDER, name = "setAudioEncodingBitRate"),
        string(SAMPLING_RATE_KEY),
        methodCall(definingClass = MEDIA_RECORDER, name = "setAudioSamplingRate"),
    ),
)

/** `jx4.b()`: the JSON sent with each uploaded part. */
private object VoiceUploadInfoFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("rate"), string(SAMPLING_RATE_KEY), string("channels")),
)

/** Passes the config value read with [key] through [hook]. */
private fun MutableMethod.replaceConfigValue(key: String, hook: String) {
    val instructions = implementation!!.instructions.toList()
    val keyIndex = instructions.withIndex().single { (_, instruction) ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == key
    }.index
    val read = (keyIndex + 1 until instructions.size).first { instructions[it].opcode == Opcode.INVOKE_STATIC }
    val result = instructions[read + 1]
    check(result.opcode == Opcode.MOVE_RESULT) { "High quality voice: $definingClass->$name does not read $key" }
    val register = (result as OneRegisterInstruction).registerA
    addInstructions(read + 2, """
        invoke-static/range {v$register .. v$register}, $VOICE_QUALITY->$hook(I)I
        move-result v$register
    """.trimIndent())
}

@Suppress("unused")
val highQualityVoicePatch = patch(
    name = "High quality voice messages",
    description = "Adds a setting to record voice messages at 44.1 kHz and 128 kbps. Off by default.",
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
        registerApplied(PatchId.HIGH_QUALITY_VOICE_MESSAGES)

        val recorders = VoiceRecorderFingerprint.matchAll(2..2).map { it.method }
        check(VoiceUploadInfoFingerprint.matchAll(1..1).size == 1)
        val uploadInfo = VoiceUploadInfoFingerprint.method
        recorders.forEach {
            it.replaceConfigValue(BIT_RATE_KEY, "bitRate")
            it.replaceConfigValue(SAMPLING_RATE_KEY, "samplingRate")
        }
        uploadInfo.replaceConfigValue(SAMPLING_RATE_KEY, "samplingRate")

        registerHooks(PatchId.HIGH_QUALITY_VOICE_MESSAGES, *recorders.toTypedArray(), uploadInfo)
        attachNezumiSettings("attachHighQualityVoice")
    }
}
