package app.mrcool.patches.smartlauncher.autolock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.mrcool.patches.smartlauncher.shared.references
import app.mrcool.patches.smartlauncher.smartLauncherUiPatch
import com.android.tools.smali.dexlib2.Opcode

internal const val AUTO_LOCK_EXTENSION = "Lapp/mrcool/extension/smartlauncher/HomeScreenAutoLock;"
private const val INSTALL = "$AUTO_LOCK_EXTENSION->install(Landroid/content/Context;IZ)V"

private object LauncherApplicationCreateFingerprint : Fingerprint(
    definingClass = "Lginlemon/flowerfree/SLApp;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V"
)

@Suppress("unused")
val autoLockHomeScreenPatch = smartLauncherUiPatch(
    name = "Auto-lock home screen editing",
    description = "Re-locks editing after 15 minutes or when the screen turns off by default. Change these options in Smart Launcher under Settings → Home screen.",
    default = false
) {
    val timeoutMinutes by intOption(
        key = "timeoutMinutes",
        default = 15,
        title = "Re-lock after (minutes)",
        description = "Initial time after editing is unlocked. Set to 0 to turn off the timer. You can change this in Smart Launcher settings.",
        validator = { it != null && it >= 0 }
    )
    val lockOnScreenOff by booleanOption(
        key = "lockOnScreenOff",
        default = true,
        title = "Re-lock when the screen turns off",
        description = "Initial screen-off setting. You can change this in Smart Launcher settings."
    )

    execute {
        val timeout = timeoutMinutes ?: 15
        val screenOff = lockOnScreenOff ?: true

        val method = LauncherApplicationCreateFingerprint.method
        val returnIndex = method.instructions.lastIndex
        if (method.instructions[returnIndex].opcode != Opcode.RETURN_VOID ||
            method.implementation!!.registerCount !in 3..16
        ) {
            throw PatchException("Unexpected Smart Launcher application onCreate instructions")
        }
        val defaults = """
            const v0, $timeout
            const/4 v1, ${if (screenOff) 1 else 0}
        """.trimIndent()
        val installIndex = method.instructions.indexOfFirst { it.references(INSTALL) }
        if (installIndex < 0) {
            method.addInstructions(returnIndex, "$defaults\ninvoke-static {p0, v0, v1}, $INSTALL")
        } else {
            if (installIndex != returnIndex - 1 ||
                method.instructions.getOrNull(installIndex - 2)?.opcode != Opcode.CONST ||
                method.instructions[installIndex - 1].opcode != Opcode.CONST_4
            ) {
                throw PatchException("Unexpected existing auto-lock initialization")
            }
            method.replaceInstructions(installIndex - 2, defaults)
        }
        addAutoLockSettingsRow()
        addLockedAppMenus()
    }
}
