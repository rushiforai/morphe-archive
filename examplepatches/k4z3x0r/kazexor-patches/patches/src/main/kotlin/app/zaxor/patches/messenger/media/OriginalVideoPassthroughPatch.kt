/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/OriginalVideoPassthroughPatch.kt
// Kotlin / Morphe Patcher 2.7 / Version-independent video passthrough (zero hardcoded A05 name)

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_TRANSCODER
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

internal val VIDEO_WORKER_PARAMS = listOf(
    "Lcom/facebook/msys/mci/TranscodeVideoCompletionCallback;",
    "Lcom/facebook/msys/mci/VideoEdits;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/util/Map;",
)

@Suppress("unused")
val originalVideoPassthroughPatch = bytecodePatch(
    name = "Lossless zero-reencode video passthrough",
    description = "Keeps original video quality via zero-reencode passthrough (safe 24.5 MB anti-drop ceiling) and forces IS_HD high-bitrate encoding for larger videos so uploads stay crisp without dropping. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ORIGINAL_VIDEO_PASSTHROUGH)

        val transcoder = mutableClassDefByOrNull(MEDIA_TRANSCODER)
            ?: throw PatchException("Messenger originalVideoPassthrough: Missing $MEDIA_TRANSCODER")

        // Dynamically locate video transcode worker by parameter signature + "mci_video_passthrough" (no hardcoded A05!)
        val worker = transcoder.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == VIDEO_WORKER_PARAMS &&
                "mci_video_passthrough" in m.stringConstants()
        } ?: throw PatchException("Messenger originalVideoPassthrough: Could not find mci_video_passthrough worker")

        val code = worker.implementation?.instructions?.toList()
            ?: throw PatchException("Messenger originalVideoPassthrough: Worker has no code")
        val targets = worker.jumpTargets()

        val cmpIdx = (9 until code.size - 1).singleOrNull { c ->
            if (code[c].opcode != Opcode.CMP_LONG) return@singleOrNull false
            val constantMargin = code[c + 1].opcode == Opcode.IF_GEZ &&
                code[c - 4].opcode == Opcode.CONST_WIDE_16 &&
                (code[c - 4] as? WideLiteralInstruction)?.wideLiteral == 8000L &&
                code[c - 2].opcode == Opcode.CONST_WIDE_32 &&
                (code[c - 2] as? WideLiteralInstruction)?.wideLiteral == 5_000_000L
            val configuredMargin = c >= 11 && code[c + 1].opcode == Opcode.IF_LTZ &&
                code[c - 6].opcode == Opcode.CONST_WIDE_16 &&
                (code[c - 6] as? WideLiteralInstruction)?.wideLiteral == 8000L &&
                (code[c - 3] as? NarrowLiteralInstruction)?.narrowLiteral == 1000 &&
                code[c - 2].opcode == Opcode.INT_TO_LONG
            (constantMargin || configuredMargin) && (c + 1) !in targets
        } ?: throw PatchException("Messenger originalVideoPassthrough: Could not match passthrough CMP_LONG check")

        val cmp = code[cmpIdx] as ThreeRegisterInstruction
        val resReg = cmp.registerA
        val sizeReg = cmp.registerB
        if (resReg > 15 || sizeReg + 1 > 15 || resReg == sizeReg || resReg == sizeReg + 1) {
            throw PatchException("Messenger originalVideoPassthrough: Registers out of 4-bit invoke range")
        }

        worker.addInstructions(
            cmpIdx + 1,
            """
                invoke-static {v$resReg, v$sizeReg, v${sizeReg + 1}}, $MEDIA_CLASS->videoPassthrough(IJ)I
                move-result v$resReg
            """.trimIndent(),
        )

        // Force IS_HD=true & clear unnecessary forceTranscode at worker entry (p5=Map, p2=VideoEdits, p3=sourceUrl)
        worker.addInstructions(
            0,
            "invoke-static {p5, p2, p3}, $MEDIA_CLASS->boostVideoTranscodeExtras(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/String;)V",
        )
    }
}
