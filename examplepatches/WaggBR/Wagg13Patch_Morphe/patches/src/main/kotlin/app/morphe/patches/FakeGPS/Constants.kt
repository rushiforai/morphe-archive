package app.morphe.patches.fakegps

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Fake GPS Location (com.blogspot.newapphorizons.fakegps) 5.9.0, versionCode 98,
// APK único do APKMirror (universal, minSdk 24). O app é ofuscado (R8): as classes de
// negócio têm nomes como fb0, s5, hi, mk0. Só as classes do pacote do app (MainActivity,
// AnalyticsApplication...) mantêm o nome, por isso os fingerprints ancoram em strings.
// O APK NÃO traz SDK de anúncios (sem AdMob/AppLovin/etc.): o "incômodo" são os avisos
// de upgrade para o Pro, que somem quando o app se considera Pro.
internal const val FAKEGPS_MAIN_ACTIVITY = "Lcom/blogspot/newapphorizons/fakegps/MainActivity;"
internal const val FAKEGPS_SERVICE_V2 = "Lcom/blogspot/newapphorizons/fakegps/service/v2/FakeGPSServiceV2;"

internal val FAKEGPS_COMPATIBILITY = Compatibility(
    name = "Fake GPS Location",
    packageName = "com.blogspot.newapphorizons.fakegps",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(version = "5.9.0", versionCode = 98),
    ),
)
