/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Wave V Verified Non-Root Hardening Patches

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.appearance.enableChatHeadsAndSplitScreenPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_TRANSCODER
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE_V_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// ── 1. Mini Chat Rotation & Detach Bounds Guard ─────────────────────────────

@Suppress("unused")
val miniChatBoundsRotationGuardPatch = bytecodePatch(
    name = "Mini Chat rotation & detach guard",
    description = "Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch, enableChatHeadsAndSplitScreenPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MINICHAT_BOUNDS_ROTATION_GUARD)
    }
}

// ── 2. Pre-Send Photo GPS & EXIF Scrubber ───────────────────────────────────

@Suppress("unused")
val preSendExifScrubberPatch = bytecodePatch(
    name = "Strip photo GPS & EXIF before send",
    description = "Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PRE_SEND_EXIF_SCRUBBER)

        // Hook DefaultMediaTranscoder.transcodeImage return-object so even stock-transcoded JPEGs are scrubbed.
        val transcoder = mutableClassDefByOrNull(MEDIA_TRANSCODER)
            ?: throw PatchException("Messenger preSendExifScrubber: Missing $MEDIA_TRANSCODER")
        var hooked = 0
        for (method in transcoder.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) continue
            if (method.name == "transcodeImage" && method.returnType == "[B") {
                val code = method.implementation!!.instructions.toList()
                val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
                for (retIdx in rets.sortedDescending()) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    method.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$reg .. v$reg}, $WAVE_V_CLASS->scrubJpegBytesIfEnabled([B)[B",
                    )
                    method.addInstructions(
                        retIdx + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger preSendExifScrubber: Could not find transcodeImage([B) return sites")
        }
    }
}
