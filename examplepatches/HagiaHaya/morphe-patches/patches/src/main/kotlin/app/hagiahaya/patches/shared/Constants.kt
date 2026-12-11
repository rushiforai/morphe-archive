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
                version = "8.22.05"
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
        pepperSiteCompatibility("Hotukdeals", "com.tippingcanoe.hukd", "hotukdeals.com, the United Kingdom"),
        pepperSiteCompatibility("Chollometro", "com.chollometro", "chollometro.com, Spain"),
        pepperSiteCompatibility("Preisjäger", "com.preisjaeger", "preisjaeger.at, Austria"),
        pepperSiteCompatibility("PromoDescuentos", "com.tippingcanoe.promodescuentos", "promodescuentos.com, Mexico"),
        pepperSiteCompatibility("Pepper", "com.pepperdeals", "pepperdeals.com, the United States"),
        pepperSiteCompatibility("Pepper", "se.pepperdeals", "pepperdeals.se, Sweden"),
    )

    private fun pepperSiteCompatibility(name: String, packageName: String, website: String) = Compatibility(
        name = name, // App name as it appears in the Android launcher.
        packageName = packageName,
        description = "Deals community of $website.",
        // APKPure distributes it as a split XAPK.
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            // Same version as the one of Pepper the patches were verified against. Every patch that
            // supports the app applies to it, but the patched app was not tried on a device.
            AppTarget(
                version = "8.22.05",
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
                version = "26.12.20.0"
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
                version = "7.3.11"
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
                version = "2.24.2",
                isExperimental = true
            )
        )
    )
}
