package app.terryblossom.shiftboard.patches.csvexport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.terryblossom.shiftboard.patches.shared.Constants.COMPATIBILITY_SHIFTBOARD

private const val EXTENSION_CLASS = "Lapp/terryblossom/shiftboard/extension/ShiftboardCsvExportPatch;"

@Suppress("unused")
val csvExportPatch = patch(
    name = "CSV export of shift history",
    description = "Adds a \"シフト履歴をCSVエクスポート\" row to the Settings screen. " +
        "Exports all locally stored shifts (transactions.db / TS_SHIFT_DATA) to Downloads/ShiftBoard/*.csv. " +
        "Login and existing features are not modified."
) {
    compatibleWith(COMPATIBILITY_SHIFTBOARD)

    extendWith("extensions/extension.mpe")

    execute {
        val insertIndex = PrivateSettingOnCreateFingerprint.instructionMatches.first().index + 1
        PrivateSettingOnCreateFingerprint.method.addInstructions(
            insertIndex,
            """
                invoke-static {p0}, $EXTENSION_CLASS->install(Landroid/app/Activity;)V
            """
        )
    }
}
