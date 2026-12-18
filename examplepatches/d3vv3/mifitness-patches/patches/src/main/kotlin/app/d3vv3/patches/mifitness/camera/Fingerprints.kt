package app.d3vv3.patches.mifitness.camera

import app.morphe.patcher.Fingerprint

internal object IsCameraSettingItemVisibleFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/fitness/devicesettings/di/FeatureItemModule;",
    returnType = "Z",
    parameters = listOf("Lcom/xiaomi/fitness/device/manager/export/WearableDeviceModel;"),
    strings = listOf("take_photo"),
)
