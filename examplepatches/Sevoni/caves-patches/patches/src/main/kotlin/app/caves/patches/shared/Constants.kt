package app.caves.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Caves (Roguelike) - `thirty.six.dev.underworld`, a single self-contained APK
     * (no split set, no native game library: the whole game is Java/Kotlin in classes8.dex).
     *
     * Compatibility is keyed on the package name. The `targets` entry below is the build the
     * offsets/class names were read from; the locators themselves decide whether a bundle can
     * be patched, so a newer build fails on a fingerprint rather than silently mis-patching.
     */
    val COMPATIBILITY_CAVES = Compatibility(
        name = "Caves (Roguelike)",
        packageName = "thirty.six.dev.underworld",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x8C5A2B,
        targets = listOf(
            AppTarget(
                version = "0.95.3.93",
            ),
        ),
    )
}
