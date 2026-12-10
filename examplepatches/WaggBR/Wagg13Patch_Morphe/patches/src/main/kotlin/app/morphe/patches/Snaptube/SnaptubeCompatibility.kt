package app.morphe.patches.snaptube

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Snaptube 7.63.0.76330810 (com.snaptube.premium, versionCode 76330810), APK único da
// APKPure (universal: arm64-v8a + armeabi-v7a, minSdk 21). A assinatura é a original da
// Wandoujia, então o APK não foi reassinado pela APKPure.
// O app é ofuscado pelo R8 só em parte: o SDK de anúncios próprio (com.snaptube.ads.*) e o
// Pubnative (net.pubnative.*) mantêm o nome; a lógica do app (o.ni, o.t74, o.p59, o.rx1...)
// não. Por isso os fingerprints ancoram em nomes de classe/método desta versão exata e os
// patches ficam presos a ela.
internal val SNAPTUBE_COMPATIBILITY = Compatibility(
    name = "Snaptube",
    packageName = "com.snaptube.premium",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF5722,
    targets = listOf(
        AppTarget(
            version = "7.63.0.76330810",
            versionCode = 76330810,
        ),
    ),
)
