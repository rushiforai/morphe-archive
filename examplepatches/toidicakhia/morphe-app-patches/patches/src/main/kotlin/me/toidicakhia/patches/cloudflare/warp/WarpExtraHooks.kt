package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

internal const val WARP_EXTRA_RUNTIME = "Lme/toidicakhia/extension/warp/WarpExtraRuntime;"

private fun parameterRegisterCount(method: MutableMethod): Int {
    var words = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    for (type in method.parameterTypes) {
        words += if (type == "J" || type == "D") 2 else 1
    }
    return words
}

internal fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation
        ?: throw PatchException("${definingClass}->$name has no implementation")
    return impl.registerCount - parameterRegisterCount(this)
}

internal fun MutableMethod.requireLocalRegisters(count: Int, label: String) {
    val locals = localRegisterCount()
    if (locals < count) {
        throw PatchException(
            "$label: ${definingClass}->$name needs $count local register(s), found $locals",
        )
    }
}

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
