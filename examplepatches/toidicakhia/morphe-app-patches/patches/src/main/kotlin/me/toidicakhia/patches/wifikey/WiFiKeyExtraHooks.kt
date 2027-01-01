package me.toidicakhia.patches.wifikey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

internal const val WIFIKEY_EXTRA_RUNTIME = "Lme/toidicakhia/extension/wifikey/WiFiKeyExtraRuntime;"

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
 * Returns a constant (or false) early while the runtime switch is on, and lets
 * the stock method body run when the switch is off. The label must be unique
 * within the method.
 */
internal fun MutableMethod.addBoolSwitchGate(settingCall: String, value: Boolean, label: String) {
    requireLocalRegisters(1, label)
    addInstructions(
        0,
        """
            invoke-static {}, $WIFIKEY_EXTRA_RUNTIME->$settingCall()Z
            move-result v0
            if-eqz v0, :$label
            const/4 v0, ${if (value) "0x1" else "0x0"}
            return v0
            :$label
        """.trimIndent(),
    )
}

/** Inserts `if (switch) return;` at the start of a void method. */
internal fun MutableMethod.addVoidSwitchGate(settingCall: String, label: String) {
    requireLocalRegisters(1, label)
    addInstructions(
        0,
        """
            invoke-static {}, $WIFIKEY_EXTRA_RUNTIME->$settingCall()Z
            move-result v0
            if-eqz v0, :$label
            return-void
            :$label
        """.trimIndent(),
    )
}

/**
 * Wraps an early-return smali block so it runs only while the runtime switch
 * is on; when the switch is off execution falls through to the stock body.
 */
internal fun wrapEarlyReturnBlock(settingCall: String, block: String, label: String): String =
    """
        invoke-static {}, $WIFIKEY_EXTRA_RUNTIME->$settingCall()Z
        move-result v0
        if-eqz v0, :$label
        $block
        :$label
    """.trimIndent()
