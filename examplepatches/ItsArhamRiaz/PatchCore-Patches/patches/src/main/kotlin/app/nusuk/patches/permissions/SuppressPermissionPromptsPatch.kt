package app.nusuk.patches.permissions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.nusuk.patches.shared.Constants.COMPATIBILITY_NUSUK
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableExactAlarmPromptPatch = bytecodePatch(
    name = "Disable exact alarm prompt",
    description = "Prevents Nusuk from redirecting to Android exact alarm or app info settings on every launch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        CanScheduleExactAlarmsCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}

@Suppress("unused")
val disableNotificationPromptPatch = bytecodePatch(
    name = "Disable notification permission prompt",
    description = "Prevents Nusuk from repeatedly prompting to enable notifications on launch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        AreNotificationsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        PostNotificationsCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}

@Suppress("unused")
val disableCalendarPermissionSheetPatch = bytecodePatch(
    name = "Disable calendar permission sheet",
    description = "Hides the in-app calendar permission bottom sheet prompt.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        AllowCalendarPermissionSheetFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private fun Fingerprint.forcePermissionSheetHidden() {
    val moveResultIndex = instructionMatches.last().index
    val register = method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
    method.replaceInstruction(moveResultIndex, "const/4 v$register, 0x0")
}

@Suppress("unused")
val disablePermissionRequiredSheetPatch = bytecodePatch(
    name = "Disable permission required sheet",
    description = "Hides the \"Permission Required\" bottom sheet prompting to open Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        RememberPermissionStateFingerprint.forcePermissionSheetHidden()
        RememberMultiplePermissionsStateFingerprint.forcePermissionSheetHidden()
    }
}
