package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object NotesAnchor

private const val MAIN_ACTIVITY = "Lapp/jumpjumpvpn/jumpjumpvpn/MainActivity;"
private const val SPLASH_HELPER = "$EXTENSION_PACKAGE/ModChangelogSplash;"

@Suppress("unused")
val modChangelogSplashPatch = patch(
    name = "Mod info, changelog & updates",
    description = "Open MOD for release notes, installed patches and updates. Show notes once per version unless you opt out.",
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

        onCreate.addInstructions(
            superIdx + 1,
            "invoke-static {p0}, $SPLASH_HELPER->showIfNeeded(Landroid/app/Activity;)V"
        )

        val onNewIntent = maClass.methods.firstOrNull {
            it.name == "onNewIntent" && it.parameterTypes == listOf("Landroid/content/Intent;")
        }
        if (onNewIntent != null) {
            onNewIntent.addInstructions(
                0,
                "invoke-static {p0, p1}, $SPLASH_HELPER->handleNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
            )
        }
        val notes = checkNotNull(NotesAnchor::class.java.classLoader?.getResourceAsStream("releases.json"))
        notes.use { stream ->
            resourceFile("assets/jj_releases.json", copy = false).apply {
                parentFile?.mkdirs()
                writeBytes(stream.readBytes())
            }
        }
        recordFeature("info")
    }
}
