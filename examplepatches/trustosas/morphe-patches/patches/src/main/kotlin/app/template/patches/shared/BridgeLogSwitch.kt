package app.template.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy

/**
 * Turns the bridge's debug log on. Every log call in the extension checks BridgeLog.enabled(),
 * which returns false in the compiled extension. Rewriting that one method makes the whole
 * log active in this app; without the debug log patch nothing is formatted or written.
 */
internal fun enableBridgeLog() {
    mutableClassDefBy("Lapp/template/extension/bridge/BridgeLog;")
        .methods.first { it.name == "enabled" }
        .addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
}
