package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

// RTP Play ships two different apps under the same package name pt.rtp.play:
//   - the mobile build (version line 2.x, phone and tablet, entry MainActivity)
//   - the Android TV build (version line 1.x), patched separately in the rtp package.
// These patches target the mobile build only, pinned to 2.0.75. Version keeps the two apart,
// so a mobile patch never lands on the TV build or the other way round, and the form factor
// lets Morphe Manager offer the right download on a phone.
//
// Both 2.0.75 and 2.0.76 take the same patches. The obfuscated names of the player data source
// (b7/w, then a7/w) and the two preroll ad gates (Y1/y1, then a2/A1) drift between the two, so
// those patches match on stable things instead of the names: the data source by its connection
// method signature, the gates by the ad unit field they read. Everything else keeps its name.
//
// APKMirror lists the mobile build at radio-e-televisao-de-portugal/rtp-play, served as an APK
// bundle (base plus config splits), hence APKM.
val COMPATIBILITY_RTP_MOBILE = Compatibility(
    name = "RTP Play",
    packageName = "pt.rtp.play",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1E9B4E,
    formFactor = FormFactor.MOBILE,
    targets = listOf(
        AppTarget(version = "2.0.75", description = "Phone and tablet"),
        AppTarget(version = "2.0.76", description = "Phone and tablet"),
    ),
)
