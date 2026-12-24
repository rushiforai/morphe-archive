package semicoloncolonel.mobilestream.patches.yahoonews.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Yahoo News",
        packageName = "com.yahoo.mobile.client.android.yahoo",
        description = "The Yahoo News app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6001D2,
        targets = listOf(AppTarget("101.0.1", versionCode = 2003021877), devTarget("102.0.0", versionCode = 2003021879), devTarget("103.0.0", versionCode = 2003021880), AppTarget("100.1.1", versionCode = 2003021875), AppTarget("101.0.0", versionCode = 2003021876))
    )
}
