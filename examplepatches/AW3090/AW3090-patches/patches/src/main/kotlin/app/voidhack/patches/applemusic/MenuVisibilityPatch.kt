package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

private val menuStrings = settingsStrings("menus", "strings")

@Suppress("unused")
val bottomBarVisibilityPatch = bytecodePatch(
    name = "Hide bottom bar tabs",
    description = "Choose which tabs appear in the phone bottom bar and tablet navigation in Apple Music settings.",
    default = false,
) {
    dependsOn(recordApplied("Hide bottom bar tabs"))
    category("Navigation")

    compatibleWith(appleMusic703AndLaterCompatibility)
    dependsOn(appleMusicSettingsPatch, menuStrings, navigationMenuPatch)
    execute {
        AppleMusicAppOnCreate.method.apply {
            val superCall = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
            check(superCall >= 0) { "Missing AppleMusicApplication super.onCreate." }
            addInstruction(superCall + 1,
                "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/menus/MenuVisibility;->initialize(Landroid/content/Context;)V")
        }
        enableSettingsEntry("navigation")
    }
}
