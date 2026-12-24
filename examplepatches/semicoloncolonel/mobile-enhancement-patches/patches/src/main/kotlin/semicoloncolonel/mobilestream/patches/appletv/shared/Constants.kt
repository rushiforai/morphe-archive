package semicoloncolonel.mobilestream.patches.appletv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

// Apple TV ships two different apps under one package name: the phone app
// (a Java and Media3 app, 3.x) and the Android TV app (Apple's native engine,
// libluna, 17.x). This source patches the phone app; the Android TV app is
// patched from the TV patch source.
object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Apple TV",
        packageName = "com.apple.atve.androidtv.appletv",
        description = "The phone app. The package name says androidtv, but this is the phone build.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget(version = "3.0.0"),
            // No version code: Apple ships 3.2.0 under more than one code, such
            // as 3020049 and 3020050.
            devTarget("3.2.0"),
        )
    )
}
