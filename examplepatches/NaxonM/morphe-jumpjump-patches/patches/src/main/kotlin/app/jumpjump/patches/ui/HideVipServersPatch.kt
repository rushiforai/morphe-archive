package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.unlock.bypassLimitsAndUnlocksPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val MAIN_ACTIVITY = "Lapp/jumpjumpvpn/jumpjumpvpn/MainActivity;"
private const val REWRITER_CLASS = "$EXTENSION_PACKAGE/ResponseRewriter;"

@Suppress("unused")
val hideVipServersPatch = patch(
    name = "Hide locked VIP servers",
    description = "Hide locked VIP groups in the server picker. Requires Unlock features & strip prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    dependsOn(bypassLimitsAndUnlocksPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val maClass = mutableClassDefBy(MAIN_ACTIVITY)
        val onCreate = maClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: error("MainActivity.onCreate not found")

        onCreate.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $REWRITER_CLASS->hideVipServers:Z
            """
        )
        recordFeature("servers")
    }
}
