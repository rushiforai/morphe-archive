package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// [Antigravity 2026-12-06] Ported from kazexor-patches HighQualityVoiceMessagesPatch
private const val CHANNEL_VOICE_KEY = "CHANNEL_VOICE_MSG"
private const val BIT_RATE_VOICE_KEY = "BIT_RATE_VOICE_MSG"
private const val SAMPLING_RATE_VOICE_KEY = "SAMPLING_RATE_VOICE_MSG"

private object VoiceRecorderAacAdtsFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string(CHANNEL_VOICE_KEY),
        string(BIT_RATE_VOICE_KEY),
        string(SAMPLING_RATE_VOICE_KEY),
    ),
)

private object VoiceRecorderMp4Fingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Landroid/os/Message;"),
    filters = listOf(
        string(CHANNEL_VOICE_KEY),
        string(BIT_RATE_VOICE_KEY),
        string(SAMPLING_RATE_VOICE_KEY),
    ),
)

private object VoiceMetadataJsonFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        string("rate"),
        string(SAMPLING_RATE_VOICE_KEY),
        string("channels"),
        string(CHANNEL_VOICE_KEY),
    ),
)

@Suppress("unused")
val highQualityVoiceMessagesPatch = bytecodePatch(
    name = "Tin nhắn thoại chất lượng cao",
    description = "Nâng chất lượng ghi âm tin nhắn thoại AAC từ 16 kHz / 64 kbps lên 44.1 kHz / 128 kbps.",
    default = true,
) {
    dependsOn(zenSupportPatch)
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
        check(VoiceRecorderAacAdtsFingerprint.matchAll(1..1).size == 1)
        check(VoiceRecorderMp4Fingerprint.matchAll(1..1).size == 1)
        check(VoiceMetadataJsonFingerprint.matchAll(1..1).size == 1)

        fun patchVoiceKeys(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, keysToHelpers: List<Pair<String, String>>) {
            val insns = method.implementation!!.instructions.toList()
            val sites = keysToHelpers.map { (key, helperName) ->
                val keyIdx = insns.indices.single { idx ->
                    ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
                }
                val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
                val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 12, insns.size - 1)).first { idx ->
                    val ins = insns[idx]
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    val secondArg = (ins as? FiveRegisterInstruction)?.registerD
                        ?: (ins as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
                    ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                        ref != null &&
                        ref.returnType == "I" &&
                        ref.parameterTypes.map { it.toString() } == listOf("I", "Ljava/lang/String;", "Z") &&
                        secondArg == keyReg &&
                        insns[idx + 1].opcode == Opcode.MOVE_RESULT
                }
                val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
                Triple(invokeIdx + 2, reg, helperName)
            }.sortedByDescending { it.first }

            sites.forEach { (insertAt, reg, helperName) ->
                method.addInstructions(
                    insertAt,
                    """
                        invoke-static/range {v$reg .. v$reg}, $ZEN_EXTRAS->$helperName(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }

        val adtsMethod = VoiceRecorderAacAdtsFingerprint.method
        val mp4Method = VoiceRecorderMp4Fingerprint.method
        val metaMethod = VoiceMetadataJsonFingerprint.method

        patchVoiceKeys(
            adtsMethod,
            listOf(
                BIT_RATE_VOICE_KEY to "overrideVoiceBitRate",
                SAMPLING_RATE_VOICE_KEY to "overrideVoiceSampleRate",
            ),
        )
        patchVoiceKeys(
            mp4Method,
            listOf(
                BIT_RATE_VOICE_KEY to "overrideVoiceBitRate",
                SAMPLING_RATE_VOICE_KEY to "overrideVoiceSampleRate",
            ),
        )
        patchVoiceKeys(
            metaMethod,
            listOf(SAMPLING_RATE_VOICE_KEY to "overrideVoiceSampleRate"),
        )

        registerHooks(PatchId.HIGH_QUALITY_VOICE_MESSAGES, adtsMethod, mp4Method, metaMethod)
        attachZenSettings("attachHighQualityVoice")
    }
}
