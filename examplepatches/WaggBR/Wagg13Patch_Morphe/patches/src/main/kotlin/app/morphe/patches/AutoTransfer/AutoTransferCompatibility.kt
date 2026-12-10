package app.morphe.patches.autotransfer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Auto Transfer (Lite) 4.11.1 (net.noople.autotransfer.lite, versionCode 100),
// .xapk da APKPure (base + config.mdpi). O patch é aplicado no APK base.
// O app é todo ofuscado pelo R8 (n2.*, k2.*, p2.*...), então os fingerprints ancoram em
// nomes de classe/método desta versão exata.
internal val AUTO_TRANSFER_COMPATIBILITY = Compatibility(
    name = "Auto Transfer",
    packageName = "net.noople.autotransfer.lite",
    apkFileType = ApkFileType.XAPK,
    targets = listOf(
        AppTarget(
            version = "4.11.1",
            versionCode = 100,
        ),
    ),
)
