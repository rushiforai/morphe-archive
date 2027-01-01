package app.hagiahaya.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_WYKOP = Compatibility(
        name = "Wykop.pl", // App name as it appears in the Android launcher.
        packageName = "pl.wykop.droid",
        apkFileType = ApkFileType.APK,
        // The launcher icon background is white, so use the Wykop brand blue instead.
        appIconColor = 0x3674A1,
        targets = listOf(
            // Version the patch was developed and verified against.
            AppTarget(
                version = "5.1.3"
            ),
            // The patch hooks the flutter_inappwebview plugin, whose class names are not
            // obfuscated, so it is expected to keep working with future app versions.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_PEPPER = Compatibility(
        name = "Pepper", // App name as it appears in the Android launcher.
        packageName = "com.tippingcanoe.pepperpl",
        // Not available on APKMirror or Uptodown, APKPure distributes it as a split XAPK.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF3400,
        targets = listOf(
            // Version the patches were developed and verified against.
            AppTarget(
                version = "8.23.02"
            )
        )
    )

    /**
     * Pepper and the other deal community apps of Atolls (formerly Pepper.com Group), one build of the same
     * code for each website. The Pepper patches find the code by fingerprints that do not depend on the
     * website, and each of these apps patches with them, but only Pepper was used on a device.
     */
    val COMPATIBILITY_PEPPER_SITES = arrayOf(
        COMPATIBILITY_PEPPER,
        pepperSiteCompatibility("Pepper.com", "com.tippingcanoe.peppernl", "nl.pepper.com, the Netherlands"),
        pepperSiteCompatibility("Dealabs", "com.dealabs.apps.android", "dealabs.com, France"),
        pepperSiteCompatibility("mydealz", "com.tippingcanoe.mydealz", "mydealz.de, Germany"),
        pepperSiteCompatibility("Hotukdeals", "com.tippingcanoe.hukd", "hotukdeals.com, the United Kingdom", minSdk = 29),
        pepperSiteCompatibility("Chollometro", "com.chollometro", "chollometro.com, Spain"),
        pepperSiteCompatibility("Preisjäger", "com.preisjaeger", "preisjaeger.at, Austria", minSdk = 29),
        pepperSiteCompatibility("PromoDescuentos", "com.tippingcanoe.promodescuentos", "promodescuentos.com, Mexico"),
        pepperSiteCompatibility("Pepper", "com.pepperdeals", "pepperdeals.com, the United States", minSdk = 32),
        pepperSiteCompatibility("Pepper", "se.pepperdeals", "pepperdeals.se, Sweden"),
    )

    private fun pepperSiteCompatibility(
        name: String,
        packageName: String,
        website: String,
        minSdk: Int? = null,
    ) = Compatibility(
        name = name, // App name as it appears in the Android launcher.
        packageName = packageName,
        description = "Deals community of $website.",
        // APKPure distributes it as a split XAPK.
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            // Same version as the one of Pepper the patches were verified against. Every patch that
            // supports the app applies to it, but the patched app was not tried on a device.
            AppTarget(
                version = "8.23.02",
                minSdk = minSdk,
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_SLACK = Compatibility(
        name = "Slack", // App name as it appears in the Android launcher.
        packageName = "com.Slack",
        // APKPure distributes it as a split XAPK.
        apkFileType = ApkFileType.XAPK,
        // The launcher icon background is white, so use the Slack brand aubergine instead.
        appIconColor = 0x4A154B,
        targets = listOf(
            // Version the patches were developed and verified against.
            AppTarget(
                version = "26.12.40.0",
                minSdk = 32
            ),
            // Slack is not obfuscated and the patches find its classes by name,
            // so they are expected to keep working with future app versions.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_JAKDOJADE = Compatibility(
        name = "Jakdojade",
        packageName = "com.citynav.jakdojade.pl.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A9F6A,
        targets = listOf(
            AppTarget(
                version = "7.3.12",
                minSdk = 28
            )
        )
    )

    val COMPATIBILITY_HAPPY_COLOR = Compatibility(
        name = "Happy Color", // App name as it appears in the Android launcher.
        packageName = "com.pixel.art.coloring.color.number",
        // Distributed as a split XAPK.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF7043,
        targets = listOf(
            // Version the patches were developed against. Unlimited hints edits the compiled
            // Dart code of this exact build, so other versions are not supported.
            AppTarget(
                version = "2.24.3",
                minSdk = 32,
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_PIXEL_ART = Compatibility(
        name = "Pixel Art", // App name as it appears in the Android launcher.
        packageName = "com.europosit.pixelcoloring",
        // APKMirror distributes it as a split APKM (base.apk plus one arm64-v8a config split);
        // APKPure's version is an armeabi-v7a XAPK. Both are supported by the Unlock premium patch.
        apkFileType = ApkFileType.APKM,
        // The launcher icon is a white cat on a dark background, use that same dark navy.
        appIconColor = 0x1B2447,
        targets = listOf(
            // Version the patches were developed against.
            AppTarget(
                version = "10.10.0"
            )
        )
    )

    val COMPATIBILITY_AETHRIC = Compatibility(
        name = "Hero of Aethric",
        packageName = "com.avalon.rpg",
        apkFileType = ApkFileType.XAPK,
        // The game icon has a dark fantasy theme, use a deep blue-purple.
        appIconColor = 0x1A1A2E,
        targets = listOf(
            // The game is a WebView app; its native shell (and PairIP VM) is unchanged across
            // 4.0.11 -> 4.0.12, only the JavaScript bundle moved. The GigaAethric chunks are the
            // ported 4.0.12 web build; the PairIP bypass reuses the 4.0.11-derived dex.
            AppTarget(
                version = "4.0.12"
            )
        )
    )
}
