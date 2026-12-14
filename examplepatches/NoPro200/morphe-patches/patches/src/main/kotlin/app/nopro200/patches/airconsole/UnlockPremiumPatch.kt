package app.nopro200.patches.airconsole

import app.morphe.patcher.patch.patch
import app.nopro200.patches.shared.COMPATIBILITY_AIRCONSOLE

@SuppressWarnings("unused")
val airConsoleUnlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Reports the controller as an AirConsole Hero device, so premium-only games " +
        "start, more than two players can join and the session has no ad breaks. The flag is " +
        "shared through the game console, so it also applies to everyone in the lobby and the " +
        "screen, for as long as this device is connected. No Play purchase is involved, so the " +
        "account itself stays free.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AIRCONSOLE)

    extendWith("extensions/extension.mpe")

    execute {
        injectInterception(SystemWebViewClientRequestFingerprint)
    }
}
