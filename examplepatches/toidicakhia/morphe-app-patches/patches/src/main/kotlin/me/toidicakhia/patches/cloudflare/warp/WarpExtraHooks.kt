package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import me.toidicakhia.patches.util.requireLocalRegisters

internal const val WARP_EXTRA_RUNTIME = "Lme/toidicakhia/extension/warp/WarpExtraRuntime;"

/**
 * Inserts a runtime gate at the start of a void method: when [settingCall]
 * returns true the method returns early (applying the patch), and when it
 * returns false the stock method body runs unchanged.
 */
internal fun MutableMethod.addVoidSwitchGate(settingCall: String, label: String) {
    requireLocalRegisters(1, label)
    addInstructions(
        0,
        """
            invoke-static {}, $WARP_EXTRA_RUNTIME->$settingCall()Z
            move-result v0
            if-eqz v0, :$label
            return-void
            :$label
        """.trimIndent(),
    )
}
