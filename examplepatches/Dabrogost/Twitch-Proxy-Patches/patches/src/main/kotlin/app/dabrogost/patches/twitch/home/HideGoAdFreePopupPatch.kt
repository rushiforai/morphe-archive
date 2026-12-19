package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideGoAdFreePopupPatch = bytecodePatch(
    name = "Hide Go Ad-Free popup",
    description = "Prevents Twitch's Go Ad-Free / Turbo startup upsell popup from appearing.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        // 1. Block the ViewerLandingActivity coroutine from navigating to TurboAppStartUpsell.
        val upsellRouteClass = findSingleClass("TurboAppStartUpsell route") { cls ->
            cls.hasToStringLiteral("TurboAppStartUpsell")
        }
        val upsellRouteType = upsellRouteClass.type

        val coroutineClass = findSingleClass("ViewerLandingActivity TurboAppStartUpsell launcher") { cls ->
            cls.methods.any { m ->
                m.name == "invokeSuspend" && "turboAppStartUpsellHelper" in m.constStrings()
            }
        }
        val invokeSuspend = coroutineClass.methods.first {
            it.name == "invokeSuspend" && "turboAppStartUpsellHelper" in it.constStrings()
        }

        val routeLoadIdx = invokeSuspend.indexOfFirstInsn("sget-object $upsellRouteType") { ins ->
            ins.opcode == Opcode.SGET_OBJECT &&
                ins.fieldRef()?.type == upsellRouteType
        }
        var branchIdx = -1
        for (i in routeLoadIdx - 1 downTo maxOf(0, routeLoadIdx - 8)) {
            if (invokeSuspend.instructions[i].opcode == Opcode.IF_EQZ) {
                branchIdx = i
                break
            }
        }
        if (branchIdx < 0) {
            throw PatchException("Guard if-eqz not found before TurboAppStartUpsell navigation")
        }
        val flagReg = (invokeSuspend.instructions[branchIdx] as OneRegisterInstruction).registerA
        val clearOp = if (flagReg < 16) "const/4 v$flagReg, 0x0" else "const/16 v$flagReg, 0x0"
        invokeSuspend.addInstructions(branchIdx, clearOp)

        // 2. Safety net: immediately dismiss TurboAppStartUpsellDialogFragment if ever instantiated.
        val dialogClass = mutableClassDefByOrNull(
            "Ltv/twitch/android/shared/turbo/appstartupsell/TurboAppStartUpsellDialogFragment;",
        ) ?: throw PatchException("TurboAppStartUpsellDialogFragment not found")
        val onCreate = dialogClass.methods.firstOrNull {
            it.name == "onCreate" &&
                it.parameters.size == 1 &&
                it.parameters[0].type == "Landroid/os/Bundle;"
        } ?: throw PatchException("TurboAppStartUpsellDialogFragment.onCreate not found")
        val superIdx = onCreate.indexOfFirstInsn("super.onCreate") { ins ->
            ins.opcode == Opcode.INVOKE_SUPER
        }
        onCreate.addInstructions(
            superIdx + 1,
            """
            invoke-virtual {p0}, Landroidx/fragment/app/DialogFragment;->dismissAllowingStateLoss()V
            return-void
            """.trimIndent(),
        )
    }
}
