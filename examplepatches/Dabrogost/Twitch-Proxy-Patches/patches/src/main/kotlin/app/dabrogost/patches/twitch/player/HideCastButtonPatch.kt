package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideCastButtonPatch = bytecodePatch(
    name = "Hide Cast button",
    description = "Hides the Cast button from live and VOD player overlays.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch)

    execute {
        // 0. React Native Fabric player overlays (PlayerControlsOverlay & SkylineControlsOverlay)
        enableRnOverlayHideFlag("isHideRnCastButtonEnabled")

        // 1. Live player overlay (Lbyx; + Lgt6;->i cast_button)
        val live = PlayerOverlayResolver.resolveLiveOverlay(this)

        // Force Lbyx;->h (castEnabled) to false in <init>, which both skips MediaRoute wiring
        // and keeps cast_button GONE in Lbyx;->v().
        val castFlagPutIdx = live.ctor.indexOfFirstInsn("castEnabled IPUT_BOOLEAN in Lbyx.<init>") { ins ->
            ins.opcode == Opcode.IPUT_BOOLEAN &&
                ins.fieldRef()?.let {
                    it.definingClass == live.overlayClass.type && it.name == live.castEnabledField.name
                } == true
        }
        val castFlagReg = (live.ctor.instructions[castFlagPutIdx] as TwoRegisterInstruction).registerA
        val zeroCastOp = if (castFlagReg < 16) "const/4 v$castFlagReg, 0x0" else "const/16 v$castFlagReg, 0x0"
        live.ctor.addInstructions(castFlagPutIdx, zeroCastOp)

        addHelperMethod(
            targetClass = live.overlayClass,
            name = "morpheHideLiveCast",
            paramTypes = listOf(live.overlayClass.type),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${live.bindingField.ref()}
                iget-object v0, v0, ${live.castBindingField.definingClass}->${live.castBindingField.name}:${live.castBindingField.type}
                check-cast v0, Landroidx/mediarouter/app/MediaRouteButton;
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroidx/mediarouter/app/MediaRouteButton;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )
        val liveCtorReturnIdx = live.ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (liveCtorReturnIdx < 0) {
            throw PatchException("RETURN_VOID missing in ${live.overlayClass.type}.<init>")
        }
        live.ctor.addInstructions(
            liveCtorReturnIdx,
            "invoke-static/range {p0 .. p0}, ${live.overlayClass.type}->morpheHideLiveCast(${live.overlayClass.type})V",
        )

        // 2. Seekable / VOD player overlay (Lpxt;->w()V -> Lpxt;->q MediaRouteButton)
        val seekable = PlayerOverlayResolver.resolveSeekableOverlay(this)
        replaceMethodBody(
            targetClass = seekable.viewDelegateClass,
            method = seekable.updateCastMethod,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${seekable.castField.definingClass}->${seekable.castField.name}:${seekable.castField.type}
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroidx/mediarouter/app/MediaRouteButton;->setVisibility(I)V
                return-void
            """.trimIndent(),
        )
    }
}
