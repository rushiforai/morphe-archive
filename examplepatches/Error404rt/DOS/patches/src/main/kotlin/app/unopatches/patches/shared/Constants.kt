package app.unopatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * UNO by Mattel.
     *
     * The patches were developed against the ad SDK of the game
     * (`com.mattel.ad` and `com.mattel.crosspromotion`).
     */
    val COMPATIBILITY_UNO = Compatibility(
        name = "UNO",
        packageName = "com.matteljv.uno",
        //
        // IMPORTANT: This declaration must match the file type on APKMirror/UpToDown.
        //
        // The 1.16.x releases of the game are published as a plain APK,
        // the 1.18.x releases are published as an app bundle (APKM).
        //
        apkFileType = ApkFileType.APK,
        // Background color of the app icon in Morphe Manager.
        appIconColor = 0xD0021B,
        targets = listOf(
            // A null version means that every version of the game is supported.
            //
            // Add the version that was used to develop the patches to make the support explicit:
            //
            // AppTarget(
            //     version = "1.18.4423"
            // ),
            AppTarget(
                version = null
            )
        )
    )
}
