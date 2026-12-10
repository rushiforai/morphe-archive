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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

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
val highQualityVoiceMessagesPatch = patch(
    name = "High-quality voice messages",
    description = "Opt-in toggle in Zaxor Settings to upgrade AAC voice note recording from 16 kHz / 64 kbps to studio 44.1 kHz / 128 kbps.",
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
                        invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->$helperName(I)I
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
        attachZaxorSettings("attachHighQualityVoice")
    }
}
