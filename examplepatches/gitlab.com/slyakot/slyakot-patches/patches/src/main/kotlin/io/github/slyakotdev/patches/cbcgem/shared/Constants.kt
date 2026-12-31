package io.github.slyakotdev.patches.cbcgem.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    /**
     * Shown under the version in Morphe Manager's Expert mode. Manager lists a version once per
     * patch source, whatever builds share it, so both entries carry the same note.
     */
    private const val BUILDS_NOTE =
        "On Android TV, use the TV app's APK. The download link leads to the phone app."

    val COMPATIBILITY_CBCGEM = Compatibility(
        name = "CBC Gem: Movies, TV & Live",
        packageName = "ca.cbc.android.cbctv",
        apkFileType = ApkFileType.XAPK,
        // Centre colour of the app icon (the CBC red `ic_launcher_background`).
        appIconColor = 0xD81E05,
        targets = listOf(
            AppTarget(
                version = "11.56.0.253300",
                description = BUILDS_NOTE,
            ),
        ),
    )

    /** The Android TV app: another build with the same package and version name. */
    val COMPATIBILITY_CBCGEM_TV = Compatibility(
        name = "CBC Gem",
        packageName = "ca.cbc.android.cbctv",
        appIconColor = 0xD81E05,
        targets = listOf(
            AppTarget(
                version = "11.56.0.253300",
                description = BUILDS_NOTE,
            ),
        ),
        formFactor = FormFactor.TV,
    )
}
