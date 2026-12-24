package semicoloncolonel.mobilestream.patches.netflix.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    // Netflix ships its own native tamper guard, so every Netflix patch is
    // experimental: it only applies to a build that has been re-signed, and
    // the guard's self-kill is blocked in-process by the bundled native hook.
    // The targets are the builds the patches were checked against. The
    // Application class is read from the manifest, so it needs no update per
    // version.
    val COMPATIBILITY = Compatibility(
        name = "Netflix",
        packageName = "com.netflix.mediaclient",
        description = "The Netflix app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE50914,
        // Netflix embeds the build number and version code in its version
        // name, so the full string must match exactly: "9.94.0 build 2 74816".
        // 9.92.0 build 9, 9.93.0 build 8, and 9.94.0 build 2 are the public
        // builds. 9.96.0 build 14 is a staged rollout, so it is a dev target.
        targets = listOf(
            AppTarget("9.92.0 build 9 74772", versionCode = 74772),
            AppTarget("9.93.0 build 8 74808", versionCode = 74808),
            AppTarget("9.94.0 build 2 74816", versionCode = 74816),
            AppTarget("9.95.0 build 3 74836", versionCode = 74836),
            devTarget("9.96.0 build 14 74904", versionCode = 74904),
            devTarget("9.96.1 build 16 74920", versionCode = 74920),
        ),
    )
}
