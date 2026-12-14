package app.adrianoowo.patches.creative.updates

import app.morphe.patcher.Fingerprint

internal val ShouldShowUpdateDialogFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    strings = listOf(
        "LAST_HIDE_FIRMWARE_DIALOG_TIME_KEY",
        "LAST_HIDE_SOFTWARE_DIALOG_TIME_KEY",
        "LAST_HIDE_FIRMWARE_INSTALL_DIALOG_TIME_KEY",
    ),
)
