package app.template.patches.hamrobazar.integrity

import app.morphe.patcher.Fingerprint

/*
 * OsData.toString() includes "isRooted=". The constructor stores the rooted flag as its
 * only boolean field, so forcing the parameter to false neutralizes the client-side check.
 */
object OsDataRootedFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(", isRooted="),
)

/*
 * DeviceData.toString() includes "isEmulator=". The constructor stores the emulator flag
 * as its boolean parameter (p7 in smali), so forcing it to false neutralizes the gate.
 */
object DeviceDataEmulatorFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(", isEmulator="),
)
