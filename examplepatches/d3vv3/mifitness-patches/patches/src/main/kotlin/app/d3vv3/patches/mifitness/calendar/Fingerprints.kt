package app.d3vv3.patches.mifitness.calendar

import app.morphe.patcher.Fingerprint

internal object IsCalendarSyncAndroidVersionFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/fitness/devicesettings/di/DeviceSettingsSyncHelperImpl;",
    name = "isCalendarSyncAndroidVersion",
    returnType = "Z",
    parameters = listOf(),
)
