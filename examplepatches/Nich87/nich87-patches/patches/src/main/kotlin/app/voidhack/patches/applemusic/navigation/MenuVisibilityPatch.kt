package app.voidhack.patches.applemusic.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.voidhack.patches.applemusic.audio.AppleMusicAppOnCreate
import app.voidhack.patches.applemusic.shared.appleMusic703AndLaterCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicNavigationExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.settingsStrings
import com.android.tools.smali.dexlib2.Opcode

private val menuStrings = settingsStrings("menus", "strings")

@Suppress("unused")
val bottomBarVisibilityPatch = appleMusicBytecodePatch(
    name = "Hide bottom bar tabs",
    description = "Choose which tabs appear in the phone bottom bar and tablet navigation in Apple Music settings.",
    default = false,
) {
    category("Navigation")
    dependsOn(appleMusicNavigationExtension)

    compatibleWith(appleMusic703AndLaterCompatibility)
    dependsOn(menuStrings, navigationMenuPatch)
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
