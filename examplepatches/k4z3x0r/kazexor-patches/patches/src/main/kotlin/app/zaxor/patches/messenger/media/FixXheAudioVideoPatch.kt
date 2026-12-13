/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/FixXheAudioVideoPatch.kt
// Kotlin / Morphe Patcher 2.7 / Fix videos with xHE-AAC audio that fail to send

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_TRANSCODER
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHARE_MEDIA_NAME = "orca_share_media"
private const val OPEN_COPY = "Ljava/io/FileOutputStream;-><init>(Ljava/io/File;Z)V"
private const val CLOSE_COPY = "Ljava/io/OutputStream;->close()V"
private const val FROM_FILE = "Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;"

@Suppress("unused")
val fixXheAudioVideoPatch = bytecodePatch(
    name = "Fix videos that won't send (xHE-AAC)",
    description = "Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.FIX_XHE_AUDIO_VIDEO)
        var hooked = 0

        // 1) Shared video copy site ("orca_share_media")
        val shareTargets = mutableListOf<Triple<String, String, Int>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Ljava/lang/Object;" || m.implementation == null) continue
                if (SHARE_MEDIA_NAME !in m.stringConstants()) continue
                val code = m.implementation!!.instructions.toList()
                val targets = m.jumpTargets()
                val sites = (3 until code.size).filter { at ->
                    val point = code[at] as? FiveRegisterInstruction ?: return@filter false
                    val close = code[at - 1] as? FiveRegisterInstruction ?: return@filter false
                    val copy = code[at - 2] as? FiveRegisterInstruction ?: return@filter false
                    val open = code[at - 3] as? FiveRegisterInstruction ?: return@filter false
                    val copier = (copy as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
                    point.opcode == Opcode.INVOKE_STATIC &&
                        (point as ReferenceInstruction).reference.toString() == FROM_FILE &&
                        close.opcode == Opcode.INVOKE_VIRTUAL &&
                        (close as ReferenceInstruction).reference.toString() == CLOSE_COPY &&
                        copy.opcode == Opcode.INVOKE_STATIC &&
                        copier.returnType in setOf("V", "J") &&
                        copier.parameterTypes.map { it.toString() } == listOf("Ljava/io/InputStream;", "Ljava/io/OutputStream;") &&
                        open.opcode == Opcode.INVOKE_DIRECT &&
                        (open as ReferenceInstruction).reference.toString() == OPEN_COPY &&
                        open.registerD == point.registerC &&
                        open.registerC == close.registerC &&
                        copy.registerD == close.registerC &&
                        at !in targets
                }
                val site = sites.singleOrNull()
                if (site != null) {
                    shareTargets.add(Triple(cls.type, m.hookId(), site))
                }
            }
        }
        for ((clsType, methodId, site) in shareTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val fileReg = (m.implementation!!.instructions.elementAt(site) as FiveRegisterInstruction).registerC
            m.addInstructions(site, "invoke-static/range {v$fileReg .. v$fileReg}, $MEDIA_CLASS->fixSharedVideoFile(Ljava/io/File;)V")
            hooked++
        }

        // 2) In-chat video transcoder source path (dynamically matched by VIDEO_WORKER_PARAMS + "mci_video_passthrough")
        mutableClassDefByOrNull(MEDIA_TRANSCODER)?.methods?.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == VIDEO_WORKER_PARAMS &&
                "mci_video_passthrough" in m.stringConstants()
        }?.let { worker ->
            val srcReg = worker.parameterRegister(3)
            worker.addInstructions(
                0,
                """
                    invoke-static/range {v$srcReg .. v$srcReg}, $MEDIA_CLASS->fixTranscodeSource(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$srcReg
                """.trimIndent(),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Messenger fixXheAudioVideo: Could not match share copy or video worker sites")
        }
    }
}
