package semicoloncolonel.mobilestream.patches.freedrama.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// FreeDrama (by Kuku Technologies Limited), a short-drama "reels" app built on
// Kuku's Aravali codebase (com.vlv.aravali), a native Kotlin/Compose app.
//
// It ships Google Play PairIP VM protection (libpairipcore.so in the arm64
// split, com.pairip.VMRunner / StartupLauncher). The native VM decrypts the
// app's string constants into holder classes AND materializes, at runtime, the
// real bodies of key lifecycle methods (including the launcher activity's
// onCreate) into generated "$c<date>" classes that are not in the static DEX.
// Any re-signed build makes the native VM self-destruct (SIGSEGV in
// libpairipcore before any UI).
//
// "Disable Pairip VM protection" (shared/pairip) restores all of that
// statically so the re-signed app runs without the VM, then "Skip ads" and
// "Block analytics & tracking" apply on top. Everything is pinned hard to this
// exact build: the recovered classes, the baked strings, and the holder field
// names are all specific to 6.2.0 / 6020000. A FreeDrama update invalidates it
// and needs a fresh recovery, so this app stays experimental and single-target.
object Constants {
    val COMPATIBILITY = Compatibility(
        name = "FreeDrama",
        packageName = "com.drama.free",
        description = "The FreeDrama short-drama app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE60029,
        targets = listOf(
            AppTarget("6.2.0", versionCode = 6020000, isExperimental = true),
        )
    )
}
