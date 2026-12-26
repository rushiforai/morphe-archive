package app.jumpjump.patches.ui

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
    description = "Filters paid VIP groups (memberLevel > 0) out of the server picker so only the 13 free server groups are shown.",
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
    }
}
