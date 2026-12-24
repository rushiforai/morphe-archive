package app.x70ny0.patches.rtp

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// RTP Play ships two different apps under the same package name pt.rtp.play:
//   - the Android TV build (version line 1.x, leanback, entry IntroActivity)
//   - the mobile build (version line 2.x, entry MainActivity)
// These patches target the TV build only, so the target list is limited to 1.0.70. The mobile
// build has a different obfuscated layout and would need its own patches and its own target.
//
// APKMirror lists the TV build as its own app (radio-e-televisao-de-portugal/rtp-play-android-tv),
// separate from the mobile app, so Morphe Manager can redirect users there. The TV build is a
// split (base plus config APKs), which APKMirror serves as an APK bundle, hence APKM.
val COMPATIBILITY_RTP_TV = Compatibility(
    // Base name only. The form factor below adds the "(Android TV)" suffix in the generated docs
    // and in Morphe Manager, so it must not be repeated here.
    name = "RTP Play",
    packageName = "pt.rtp.play",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1E9B4E,
    formFactor = FormFactor.TV,
    targets = listOf(
        AppTarget(version = "1.0.70", description = "Android TV"),
    ),
)
