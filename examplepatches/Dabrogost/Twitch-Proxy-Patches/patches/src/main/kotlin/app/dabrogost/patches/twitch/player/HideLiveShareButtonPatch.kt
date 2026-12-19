package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.ref
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideLiveShareButtonPatch = bytecodePatch(
    name = "Hide Live Share button",
    description = "Hides the Share button from the live player overlay.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch)

    execute {
        // 0. React Native Fabric player overlays (PlayerControlsOverlay & SkylineControlsOverlay)
        enableRnOverlayHideFlag("isHideRnShareButtonEnabled")

        val live = PlayerOverlayResolver.resolveLiveOverlay(this)

        // Hide share_button (Lgt6;->s) immediately during overlay initialization.
        addHelperMethod(
            targetClass = live.overlayClass,
            name = "morpheHideLiveShare",
            paramTypes = listOf(live.overlayClass.type),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 2,
            smaliBody = """
                iget-object v0, p0, ${live.bindingField.ref()}
                iget-object v0, v0, ${live.shareBindingField.definingClass}->${live.shareBindingField.name}:${live.shareBindingField.type}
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
            "invoke-static/range {p0 .. p0}, ${live.overlayClass.type}->morpheHideLiveShare(${live.overlayClass.type})V",
        )

        // Force Lnwt;->a (showShareButton) to false in Lbyx;->v() so share_button stays GONE.
        val shareFlagIdx = PlayerOverlayResolver.findVisibleBranchFlagIdx(
            live.renderMethod,
            live.shareBindingField,
        )
        val shareFlagReg = (live.renderMethod.instructions[shareFlagIdx] as TwoRegisterInstruction).registerA
        val zeroShareOp = if (shareFlagReg < 16) "const/4 v$shareFlagReg, 0x0" else "const/16 v$shareFlagReg, 0x0"
        live.renderMethod.addInstructions(shareFlagIdx + 1, zeroShareOp)
    }
}
