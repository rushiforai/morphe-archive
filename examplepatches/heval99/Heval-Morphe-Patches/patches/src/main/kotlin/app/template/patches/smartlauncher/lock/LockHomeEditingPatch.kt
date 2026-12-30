package app.template.patches.smartlauncher.lock

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTLAUNCHER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.smartlauncher.controls.SmartLauncherControlsCategory
import app.template.patches.smartlauncher.controls.methodRef
import app.template.patches.smartlauncher.controls.smartLauncherControls
import app.template.patches.smartlauncher.misc.SettingsRegistryFingerprint
import app.template.patches.smartlauncher.misc.argumentRegisters
import app.template.patches.smartlauncher.misc.settingConstructor
import com.android.tools.smali.dexlib2.Opcode

private const val NAME = "Lock home screen editing again"
private const val HOME_LOCK = "Lapp/template/extension/smartlauncher/HomeLock;"

/** The ids and minutes are the ones HomeLock and LockRules read. */
internal val LOCK_HOME_EDITING_FEATURES: List<HevalFeature> = listOf(
    HevalFeature(
        id = "smartlauncher.lock_on_screen_off",
        name = "Lock editing when the screen turns off",
        description = "Locks home screen editing again whenever the screen turns off.",
        category = SmartLauncherControlsCategory.HOME_LOCK,
        default = false,
        icon = "lock",
        group = HevalGroup.NAVIGATION,
        keywords = "prevent changes layout automatic",
    ),
) + listOf(1, 5, 15, 30).map { minutes ->
    val time = if (minutes == 1) "1 minute" else "$minutes minutes"
    HevalFeature(
        id = "smartlauncher.lock_after_$minutes",
        name = time,
        description = "Locks home screen editing $time after you unlock it.",
        category = SmartLauncherControlsCategory.HOME_LOCK,
        default = false,
        icon = "lock",
        choice = "Lock editing again after",
        group = HevalGroup.NAVIGATION,
    )
}

/**
 * Locks home screen editing again when the screen turns off or some minutes after it was unlocked, both off until chosen in
 * Patch settings. The app only locks by hand (slider, or a "lock" action) and has no timer. The extension's HomeLock starts
 * right after Application.onCreate's super call and writes the app's own lock setting, so everything that reads the lock
 * follows it, and unlocking still asks for the PIN when the user wants that.
 */
@Suppress("unused")
val lockHomeEditingPatch = bytecodePatch(
    name = NAME,
    description = "Adds settings that lock home screen editing again when the screen turns off or after a while.",
) {
    compatibleWith(COMPATIBILITY_SMARTLAUNCHER)

    dependsOn(smartLauncherControls.patch)

    execute {
        classDefBy(HOME_LOCK)
        // HomeLock writes this setting by its key; stop here when the app no longer has it as an on/off setting.
        SettingsRegistryFingerprint.method.settingConstructor(LOCK_SETTING, "Z", NAME)

        val create = AppCreateFingerprint.method
        val code = create.instructions.toList()
        val superCall = code.indices.singleOrNull { code[it].opcode == Opcode.INVOKE_SUPER && code[it].methodRef()?.name == "onCreate" }
            ?: throw PatchException("$NAME: App.onCreate does not call super.onCreate once")
        create.requireNoBranchTargetAt(superCall + 1, NAME)
        val app = code[superCall].argumentRegisters().single()
        create.addInstructionsChecked(
            superCall + 1,
            "invoke-static {v$app}, $HOME_LOCK->start(Landroid/app/Application;)V",
        )

        LOCK_HOME_EDITING_FEATURES.forEach(smartLauncherControls::register)
    }
}
