package semicoloncolonel.mobilestream.patches.betamaniac.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Beta Maniac (it.mirko.beta), a native app for discovering Android apps in
// open and closed testing on Google Play.
//
// It ships Google Play PairIP, but only the bytecode license-check tier
// (com.pairip.licensecheck, no libpairipcore.so and no VMRunner): a re-signed
// build fails the on-device license check and LicenseActivity closes the app.
// "Disable Pairip license check" (betamaniac/pairip) lets it start again.
//
// It signs in with Google and uses Firebase Installations and Analytics, which
// answer only the app signed with Beta Maniac's Play key, so a re-signed copy
// needs GmsCore to sign in. See betamaniac/misc/GmsCoreSupportPatch.
object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Beta Maniac",
        packageName = "it.mirko.beta",
        description = "The Beta Maniac app-discovery app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5722,
        targets = listOf(
            AppTarget(version = "0.17.0", versionCode = 161),
        ),
    )
}
