package com.nth.patches.pitchtrainer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PitchTrainerConstants {
    val COMPATIBILITY_PITCH_TRAINER = Compatibility(
        name = "Pitch Trainer",
        packageName = "com.eartraining.pitchtrainer",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(
                version = "6.7.2",
                versionCode = 56
            )
        )
    )
}
