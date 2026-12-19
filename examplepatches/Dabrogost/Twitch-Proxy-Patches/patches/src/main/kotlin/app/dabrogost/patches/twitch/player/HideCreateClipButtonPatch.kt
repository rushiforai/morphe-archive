package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.ref
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideCreateClipButtonPatch = bytecodePatch(
    name = "Hide Create Clip button",
    description = "Hides the Create Clip button from live and VOD player overlays.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch)

    execute {
        // 0. React Native Fabric player overlays (TheatreClipButton in PlayerControlsOverlay & SkylineControlsOverlay)
        enableRnOverlayHideFlag("isHideRnCreateClipButtonEnabled")

        // 1. Live player overlay (Lbyx; + Lgt6;->k create_clip_text_button)
        val live = PlayerOverlayResolver.resolveLiveOverlay(this)

        addHelperMethod(
            targetClass = live.overlayClass,
            name = "morpheHideLiveCreateClip",
            paramTypes = listOf(live.overlayClass.type),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${live.bindingField.ref()}
                iget-object v0, v0, ${live.createClipBindingField.definingClass}->${live.createClipBindingField.name}:${live.createClipBindingField.type}
                check-cast v0, Landroid/view/View;
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )
        val liveCtorReturnIdx = live.ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (liveCtorReturnIdx < 0) {
            throw PatchException("RETURN_VOID missing in ${live.overlayClass.type}.<init>")
        }
        live.ctor.addInstructions(
            liveCtorReturnIdx,
            "invoke-static/range {p0 .. p0}, ${live.overlayClass.type}->morpheHideLiveCreateClip(${live.overlayClass.type})V",
        )

        val clipFlagIdx = PlayerOverlayResolver.findVisibleBranchFlagIdx(
            live.renderMethod,
            live.createClipBindingField,
        )
        val clipFlagReg = (live.renderMethod.instructions[clipFlagIdx] as TwoRegisterInstruction).registerA
        val zeroClipOp = if (clipFlagReg < 16) "const/4 v$clipFlagReg, 0x0" else "const/16 v$clipFlagReg, 0x0"
        live.renderMethod.addInstructions(clipFlagIdx + 1, zeroClipOp)

        // 2. Seekable / VOD player overlay (Lpxt;->j + Lyvy;->C2 & D2)
        val seekable = PlayerOverlayResolver.resolveSeekableOverlay(this)

        addHelperMethod(
            targetClass = seekable.viewDelegateClass,
            name = "morpheHideVodCreateClip",
            paramTypes = listOf(seekable.viewDelegateClass.type),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${seekable.createClipField.definingClass}->${seekable.createClipField.name}:${seekable.createClipField.type}
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )
        val vodCtorReturnIdx = seekable.viewDelegateCtor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (vodCtorReturnIdx < 0) {
            throw PatchException("RETURN_VOID missing in ${seekable.viewDelegateClass.type}.<init>")
        }
        seekable.viewDelegateCtor.addInstructions(
            vodCtorReturnIdx,
            "invoke-static/range {p0 .. p0}, ${seekable.viewDelegateClass.type}->morpheHideVodCreateClip(${seekable.viewDelegateClass.type})V",
        )

        // Force Lpxt;->j visibility to GONE in Lyvy;->C2(VodModel).
        val bindVodMethod = seekable.presenterClass.methods.firstOrNull { m ->
            m.parameters.size == 1 &&
                m.parameters[0].type == "Ltv/twitch/android/models/videos/VodModel;" &&
                m.returnType == "V"
        } ?: throw PatchException("bindVod(VodModel) not found on ${seekable.presenterClass.type}")
        val vodClipReadIdx = bindVodMethod.indexOfFirstInsn("VOD create_clip read in C2") { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ins.fieldRef()?.let {
                    it.definingClass == seekable.createClipField.definingClass &&
                        it.name == seekable.createClipField.name
                } == true
        }
        val vodClipIfIdx = bindVodMethod.indexOfFirstInsn("VOD create_clip if-eqz", startIndex = vodClipReadIdx + 1) { ins ->
            ins.opcode == Opcode.IF_EQZ
        }
        val vodClipFlagReg = (bindVodMethod.instructions[vodClipIfIdx] as OneRegisterInstruction).registerA
        val zeroVodOp = if (vodClipFlagReg < 16) "const/4 v$vodClipFlagReg, 0x0" else "const/16 v$vodClipFlagReg, 0x0"
        bindVodMethod.addInstructions(vodClipIfIdx, zeroVodOp)
    }
}
