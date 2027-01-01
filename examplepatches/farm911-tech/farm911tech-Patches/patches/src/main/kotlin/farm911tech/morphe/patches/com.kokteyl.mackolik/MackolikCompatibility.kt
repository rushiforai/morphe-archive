package farm911tech.morphe.patches.com.kokteyl.mackolik

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MackolikCompatibility {
    val MACKOLIK = Compatibility(
        name = "Mackolik",
        packageName = "com.kokteyl.mackolik",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00B140,
        targets = listOf(
            AppTarget(version = "8.5.9"),
        )
    )
}
