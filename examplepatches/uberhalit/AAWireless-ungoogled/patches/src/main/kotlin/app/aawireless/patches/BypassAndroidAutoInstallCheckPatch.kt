package app.aawireless.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.aawireless.patches.shared.Constants.COMPATIBILITY_AAWIRELESS

@Suppress("unused")
val bypassAndroidAutoInstallCheckPatch = patch(
    name = "Bypass Android Auto installation check",
    description = "Bypasses the \"Android Auto not installed\" screen so AAWireless can be used without Android Auto installed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AAWIRELESS)

    execute {
        AndroidAutoInstallCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lq;->c:Lq;
                return-object v0
            """
        )
    }
}
