package app.template.patches.esewa.theme

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.registersUsed
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val forceDarkThemePatch = patch(
    name = "Force dark theme",
    description = "Forces the app into night mode regardless of the selected theme.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        ThemeUtilSetThemeFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches.last()
            // Static call: the first register is the night-mode argument.
            val register = match.instruction.registersUsed.first()
            // The call is a branch target, so the override must run before the label.
            fingerprint.method.addInstructionsAtControlFlowLabel(
                match.index,
                "const/4 v$register, 0x2",
            )
        }
    }
}
