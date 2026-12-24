package app.x70ny0.patches.pressreader

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.firstMethod
import app.x70ny0.patches.shared.method

// The registration service refuses emulator device names, so an anonymous account cannot register
// on one. The app's own GeneralInfo class fills its device fields from Build.*; the patch runs
// those three reads through the Device extension, which reports a real phone on an emulator only.
// A real device is left untouched.
//
// GeneralInfo is obfuscated per version line: zl.m (TSF 7.4), am.u (Jornal de Notícias and
// O Jogo 7.3). Whichever constructor is present is resolved.
@Suppress("unused")
val emulatorDevicePatch = patch(
    name = "Allow emulator registration",
    description = "Reports a real phone's device details when running on an emulator, so the " +
        "anonymous account can register. A real device is left untouched.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_PRESSREADER)

    extendWith("extensions/pressreader.mpe")

    execute {
        val init = firstMethod(
            { method("Lzl/m;", "<init>", "V", "Landroid/content/Context;") },
            { method("Lam/u;", "<init>", "V", "Landroid/content/Context;") },
        )
        patchDeviceInfo(init.definingClass)
    }
}
