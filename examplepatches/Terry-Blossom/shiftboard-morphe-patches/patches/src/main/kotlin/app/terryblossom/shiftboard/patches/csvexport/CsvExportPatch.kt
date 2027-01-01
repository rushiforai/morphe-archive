package app.terryblossom.shiftboard.patches.csvexport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.terryblossom.shiftboard.patches.shared.Constants.COMPATIBILITY_SHIFTBOARD

private const val EXTENSION_CLASS = "Lapp/terryblossom/shiftboard/extension/ShiftboardCsvExportPatch;"

@Suppress("unused")
val csvExportPatch = patch(
    name = "CSV export of shift history",
    description = "Adds a \"シフト履歴をCSVエクスポート\" row to the Settings screen. " +
        "Exports all locally stored shifts (transactions.db / TS_SHIFT_DATA) to " +
        "Downloads/ShiftBoard/shiftboard_shifts_*.csv and workplaces to " +
        "Downloads/ShiftBoard/shiftboard_workplaces_*.csv with the same timestamp. " +
        "Workplaces come from shop.db / WorkPlace, the in-memory GroupDto list and a " +
        "SharedPreferences salary-settings snapshot saved whenever the salary screen's group-list " +
        "API response arrives (resolved from the current salary term); " +
        "shift-history names are the last fallback. " +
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

        // v1.0.5 primary hook: Ly6/j.onSuccess builds SalaryCalculatorActivity.a0 from the
        // GroupListDto response, then calls Collections.reverse(groupList). `v1` still holds the
        // SalaryCalculatorActivity (a Context) there, and a0 is fully populated.
        val groupListSnapshotIndex =
            SalaryCalculatorGroupListOnSuccessFingerprint.instructionMatches.first().index + 1
        SalaryCalculatorGroupListOnSuccessFingerprint.method.addInstructions(
            groupListSnapshotIndex,
            """
                invoke-static {v1}, $EXTENSION_CLASS->snapshotWorkplaceSettings(Landroid/content/Context;)V
            """
        )

        // v1.0.4 secondary hook: SalaryCalculatorActivity$c.onSuccess right after the
        // ShiftboardApplication.h.addAll(...). p0 is the outer SalaryCalculatorActivity (Context)
        // at this point. This callback can run before the group list arrives (a0 == null, h stays
        // empty), so it is kept only as a second chance; the extension prefers the activity's a0.
        val snapshotIndex = SalaryCalculatorOnSuccessFingerprint.instructionMatches.first().index + 1
        SalaryCalculatorOnSuccessFingerprint.method.addInstructions(
            snapshotIndex,
            """
                invoke-static {p0}, $EXTENSION_CLASS->snapshotWorkplaceSettings(Landroid/content/Context;)V
            """
        )
    }
}
