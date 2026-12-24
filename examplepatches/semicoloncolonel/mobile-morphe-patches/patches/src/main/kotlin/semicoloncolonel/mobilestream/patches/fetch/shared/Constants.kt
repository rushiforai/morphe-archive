package semicoloncolonel.mobilestream.patches.fetch.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Fetch Rewards",
        packageName = "com.fetchrewards.fetchrewards.hop",
        description = "The Fetch Rewards receipt-scanning app. Only a privacy patch is offered, and it is off by " +
            "default. Fetch runs Google Play Integrity, reCAPTCHA Enterprise, FingerprintJS, and Adjoe Protection, " +
            "all of which report to its servers, so a re-signed copy can get the account and its points banned. " +
            "Use a test or secondary account, not your main one. " +
            "Install it from Google Play and patch it with \"Use installed app\".",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFCB05,
        targets = listOf(devTarget("4.73.0", versionCode = 158576)),
    )
}
