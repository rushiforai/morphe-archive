package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAIN_ACTIVITY = "Lapp/jumpjumpvpn/jumpjumpvpn/MainActivity;"
private const val SPLASH_HELPER = "$EXTENSION_PACKAGE/ModChangelogSplash;"

@Suppress("unused")
val modChangelogSplashPatch = patch(
    name = "Mod info, changelog & updates",
    description = "Shows a concise localized overview of key patch changes on launch, adds a Home-only MOD pill, dynamic launcher shortcuts, and a GitHub Releases update checker that opens Morphe Manager.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        val maClass = mutableClassDefBy(MAIN_ACTIVITY)
        val onCreate = maClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: error("MainActivity.onCreate not found")

        val impl = onCreate.implementation ?: error("MainActivity.onCreate has no implementation")
        val insns = impl.instructions.toList()
        val superIdx = insns.indexOfFirst {
            val mr = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_SUPER && mr?.name == "onCreate"
        }
        check(superIdx >= 0) { "super.onCreate not found in MainActivity.onCreate" }

        // Insert right after super.onCreate so no early branch (e.g. if-eqz intent.getData()) skips it.
        onCreate.addInstructions(
            superIdx + 1,
            "invoke-static {p0}, $SPLASH_HELPER->showIfNeeded(Landroid/app/Activity;)V"
        )

        // Handle "Mod Info" dynamic shortcut when MainActivity is already running.
        val onNewIntent = maClass.methods.firstOrNull {
            it.name == "onNewIntent" && it.parameterTypes == listOf("Landroid/content/Intent;")
        }
        if (onNewIntent != null) {
            onNewIntent.addInstructions(
                0,
                "invoke-static {p0, p1}, $SPLASH_HELPER->handleNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
            )
        }
    }
}
