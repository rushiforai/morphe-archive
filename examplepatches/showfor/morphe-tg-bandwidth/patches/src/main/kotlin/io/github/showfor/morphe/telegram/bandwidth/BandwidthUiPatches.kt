package io.github.showfor.morphe.telegram.bandwidth

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.showfor.morphe.telegram.shared.Constants.COMPATIBILITY_TELEGRAM
import io.github.showfor.morphe.telegram.shared.Constants.COMPATIBILITY_TELEGRAM_WEB
import io.github.showfor.morphe.telegram.shared.Constants.EXTENSION_CLASS_UI
import java.util.logging.Logger

@Suppress("unused")
val settingsPanelPatch = patch(
    name = "Bandwidth Control Settings Panel",
    description = "Adds a non-destructive floating entry inside Telegram's Data & Storage settings to configure cellular/Wi-Fi speed caps, pre-buffer duration, media scope, and presets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM)
    compatibleWith(COMPATIBILITY_TELEGRAM_WEB)

    dependsOn(bidirectionalBandwidthPatch)

    execute {
        val log = Logger.getLogger("BandwidthSettingsPanelPatch")
        val method = DataSettingsCreateViewFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (retIdx < 0) {
            error("Could not find return-object in DataSettingsActivity.createView")
        }
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        method.addInstructions(
            retIdx,
            """
                invoke-static/range { v$retReg .. v$retReg }, $EXTENSION_CLASS_UI->attachDataSettingsEntry(Landroid/view/View;)V
            """
        )
        log.info("Hooked DataSettingsActivity.createView return register v$retReg")
    }
}

@Suppress("unused")
val videoPlayerHudPatch = patch(
    name = "Video Player Real-Time Speed HUD",
    description = "Displays a compact real-time speed and buffer HUD pill inside Telegram's video player with one-tap mode switching (Saver / Freeze Preload / Default / Boost).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM)
    compatibleWith(COMPATIBILITY_TELEGRAM_WEB)

    dependsOn(bidirectionalBandwidthPatch)

    execute {
        val log = Logger.getLogger("VideoPlayerHudPatch")

        // Support BOTH (boolean playWhenReady, int playbackState) [12.10.1] AND (int playbackState, boolean playWhenReady) [13.4.6]!
        val ziMethod = PhotoViewerUpdatePlayerStateZIFingerprint.methodOrNull
        val izMethod = if (ziMethod == null) PhotoViewerUpdatePlayerStateIZFingerprint.methodOrNull else null
        val method = ziMethod ?: izMethod
            ?: error("Could not locate PhotoViewer.updatePlayerState((Z,I) or (I,Z))")
        val isZI = ziMethod != null

        val insns = method.implementation!!.instructions.toList()
        var hookIdx = -1
        var viewReg = -1
        for (i in insns.indices) {
            val insn = insns[i]
            if (insn is ReferenceInstruction && insn.reference is MethodReference) {
                val mref = insn.reference as MethodReference
                if (mref.name == "setKeepScreenOn" && insn is FiveRegisterInstruction) {
                    hookIdx = i
                    viewReg = insn.registerC
                    break
                }
            }
        }

        if (hookIdx < 0 || viewReg < 0) {
            error("Could not locate setKeepScreenOn receiver in PhotoViewer player state method")
        }

        val playReg = if (isZI) "p1" else "p2"
        val stateReg = if (isZI) "p2" else "p1"

        // Locate the PhotoViewer field loaded into viewReg right before setKeepScreenOn (e.g., aspectRatioFrameLayout / z2)
        var viewField: FieldReference? = null
        for (j in hookIdx - 1 downTo maxOf(0, hookIdx - 15)) {
            val prev = insns[j]
            if (prev.opcode == Opcode.IGET_OBJECT && prev is ReferenceInstruction && prev is TwoRegisterInstruction) {
                val ref = prev.reference as FieldReference
                if (prev.registerA == viewReg && ref.definingClass == "Lorg/telegram/ui/PhotoViewer;") {
                    viewField = ref
                    break
                }
            }
        }

        // Inject cleanly at index 0 where v0..v2 are guaranteed free regardless of total register count!
        if (viewField != null) {
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    iget-object v0, v0, ${viewField.definingClass}->${viewField.name}:${viewField.type}
                    move/from16 v1, $playReg
                    move/from16 v2, $stateReg
                    invoke-static { v0, v1, v2 }, $EXTENSION_CLASS_UI->onVideoPlayerState(Landroid/view/View;ZI)V
                """
            )
            log.info("Hooked PhotoViewer.${method.name} (${if (isZI) "ZI" else "IZ"}) at entry with live viewField=${viewField.name}")
        } else {
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    move/from16 v1, $playReg
                    move/from16 v2, $stateReg
                    invoke-static { v0, v1, v2 }, $EXTENSION_CLASS_UI->onVideoPlayerState(Landroid/view/View;ZI)V
                """
            )
            log.warning("Hooked PhotoViewer.${method.name} (${if (isZI) "ZI" else "IZ"}) without viewField")
        }
    }
}
