package app.brokenn.patches.oxford.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_OXFORD = Compatibility(
        name = "Oxford Dictionary of English",
        packageName = "com.mobisystems.msdict.embedded.wireless.oxford.dictionaryofenglish",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x002147,
        targets = listOf(
            AppTarget(version = "16.8.1")
        )
    )
}
