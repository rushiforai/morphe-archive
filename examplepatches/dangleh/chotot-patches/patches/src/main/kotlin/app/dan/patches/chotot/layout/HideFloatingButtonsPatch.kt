package app.dan.patches.chotot.layout

import app.dan.patches.chotot.settings.SETTINGS_CLASS
import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

// Both are "has the user closed it today?" checks, each called from exactly one place
// (HomePageFragment and JobHomeFragment). Returning false makes the app take its own
// "hide" branch (entryPoint.setVisibility(GONE)). 14 registers / 2 ins.
private fun cacheUtilsCheck(name: String) = Fingerprint(
    definingClass = "Lcom/chotot/vn/utils/CacheUtils;",
    name = name,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val hideFloatingButtonsPatch = bytecodePatch(
    name = "Hide floating buttons",
    description = "Hides the floating 'Điểm danh nhận quà' rewards button on the home page and " +
        "the floating button on the Jobs home page. Switchable in 'Cài đặt patch'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        listOf("shouldShowRewardEntryPoint", "shouldShowJobFloatingEntryPoint").forEach { name ->
            val method = cacheUtilsCheck(name).method
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $SETTINGS_CLASS->hideFloatingButtons()Z
                    move-result v0
                    if-eqz v0, :original
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("original", method.getInstruction(0)),
            )
        }
    }
}
