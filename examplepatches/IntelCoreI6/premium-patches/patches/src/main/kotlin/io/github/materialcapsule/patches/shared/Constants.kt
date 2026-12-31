package io.github.materialcapsule.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MATERIAL_CAPSULE = Compatibility(
        name = "Material Capsule",
        packageName = "com.pryshedko.mtisland",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F1F1F,
        targets = listOf(
            AppTarget(
                // Deliberately not pinned: this is an internal test patch that
                // should be offered for new Material Capsule builds.
                version = null,
            ),
        ),
    )
}
