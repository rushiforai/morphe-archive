package app.yair.patches.runcam.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Which app (and which versions of it) these patches are written for.
     * Morphe Manager uses this to show the patches only for the RunCam app,
     * and to warn if you pick a version that was never tested.
     */
    val COMPATIBILITY_RUNCAM = Compatibility(
        name = "RunCam",
        packageName = "com.runcam.runcam",
        // The Play Store delivers this app as a split bundle, so APKMirror/APKPure host it as a bundle too.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xD71920,
        targets = listOf(
            // The version these patches were written and tested against.
            AppTarget(version = "1.0.9"),
        ),
    )
}
