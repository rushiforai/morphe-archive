package app.x70ny0.patches.pressreader

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// TSF, Jornal de Notícias and O Jogo are three Portuguese news apps built on the same
// PressReader / NewspaperDirect base (the com.newspaperdirect.pressreader.android core is shared
// across them), so one patch set matched on those shared classes covers all three. Each app is
// its own package, hence three Compatibility blocks, and the common patches are compatibleWith
// all of them via COMPATIBILITY_PRESSREADER. The patches cover three areas: privacy (ads,
// analytics, tracking), articles (the access-mode gate) and, for O Jogo, print editions. Line
// specific patches pin to the 7.4 line (TSF) or the 7.3 line (Jornal de Notícias, O Jogo).
//
// The apps ship as split bundles (base plus config splits), so the file type is APKS.
val COMPATIBILITY_TSF = Compatibility(
    name = "TSF",
    packageName = "com.newspaperdirect.tsf.android",
    apkFileType = ApkFileType.APKS,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "7.4.260629", versionCode = 64701, minSdk = 24)),
)

val COMPATIBILITY_JN = Compatibility(
    name = "Jornal de Notícias",
    packageName = "com.newspaperdirect.jn.android",
    apkFileType = ApkFileType.APKS,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "7.3.260501", versionCode = 64641, minSdk = 24)),
)

val COMPATIBILITY_OJOGO = Compatibility(
    name = "O Jogo",
    packageName = "com.newspaperdirect.ojogo.android",
    apkFileType = ApkFileType.APKS,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = "7.3.260501", versionCode = 64641, minSdk = 24)),
)

// Every PressReader patch targets the shared base, so it applies to all three apps.
internal val COMPATIBILITY_PRESSREADER = arrayOf(COMPATIBILITY_TSF, COMPATIBILITY_JN, COMPATIBILITY_OJOGO)

// Common no-op method body for silencing SDK init and tracking calls.
internal const val RETURN_VOID = "return-void"
