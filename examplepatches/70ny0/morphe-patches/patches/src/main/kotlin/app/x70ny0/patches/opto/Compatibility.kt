package app.x70ny0.patches.opto

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Opto (SIC) is one unified app: A phone and tablet launcher (HomeActivity) and an Android TV
// launcher (TVBaseActivity) in the same package. The Play Store ships it as a split (base plus
// config APKs), hence APKM.
//
// The app's own packages are obfuscated (o1/g1, m2/n, e2/i and so on), so every patch that touches
// them is pinned to 4.6.3. The SDK classes (Didomi, Firebase, Gemius, Kaltura) keep their names.
val COMPATIBILITY_OPTO = Compatibility(
    name = "Opto SIC",
    packageName = "com.impresa.opta",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x101010,
    targets = listOf(
        AppTarget(version = "4.6.3"),
    ),
)
