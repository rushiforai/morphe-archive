package app.jumpjump.patches.privacy

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val MAIN_ACTIVITY = "Lapp/jumpjumpvpn/jumpjumpvpn/MainActivity;"
private const val STARTUP_HELPER = "$EXTENSION_PACKAGE/StartupHelper;"

@Suppress("unused")
val irSplitTunnelingPatch = patch(
    name = "Preset Iran bypass list",
    description = "Preset Split Tunneling to send 48 Iranian apps outside the VPN and safely add missing defaults when upgrading in Bypass VPN mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        val maClass = mutableClassDefBy(MAIN_ACTIVITY)
        val onCreate = maClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: error("MainActivity.onCreate not found")

        onCreate.addInstructions(
            0,
            "invoke-static {p0}, $STARTUP_HELPER->initIrSplitTunneling(Landroid/content/Context;)V"
        )
        recordFeature("apps")
    }
}
