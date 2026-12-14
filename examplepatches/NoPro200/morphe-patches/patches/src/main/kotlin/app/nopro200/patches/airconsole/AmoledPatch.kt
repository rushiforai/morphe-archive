package app.nopro200.patches.airconsole

import app.morphe.patcher.patch.patch
import app.nopro200.patches.shared.COMPATIBILITY_AIRCONSOLE

@Suppress("unused")
val airConsoleAmoledPatch = patch(
    name = "AMOLED dark theme",
    description = "Turns the black and grey surfaces of the controller into pure black, so they " +
        "use less power on OLED screens. Text, the green accent and the red error banner stay as " +
        "they are.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AIRCONSOLE)

    extendWith("extensions/extension.mpe")

    execute {
        injectInterception(SystemWebViewClientRequestFingerprint)
    }
}
