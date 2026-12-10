package app.morphe.patches.bgeraserremovebg

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Background Eraser - Remove BG 2.381.110 (photoeditor.cutout.backgrounderaser, versionCode
// 110000), .xapk da APKPure (base + config.arm64_v8a). NÃO é o mesmo app da pasta Eraser
// (com.handycloset.android.eraser): este é da "collageteam" (Application =
// com.camerasideas.collagemaker.activity.CollageMakerApplication).
// O código é ofuscado (R8, pacote padrão: ly, du, vy4...), então os nomes valem só para
// esta versão exata; os fingerprints ancoram em classe + método + assinatura e o patch fica
// preso a 2.381.110. O versionCode vem do manifest.json do xapk.
internal val BGERASER_COMPATIBILITY = Compatibility(
    name = "Background Eraser - Remove BG",
    packageName = "photoeditor.cutout.backgrounderaser",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xAE07B4,
    targets = listOf(
        AppTarget(
            version = "2.381.110",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 110000),
        ),
    ),
)
