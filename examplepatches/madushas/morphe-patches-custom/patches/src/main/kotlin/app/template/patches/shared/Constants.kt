// Multi-app Compatibility declarations for the merged patch bundle.
package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {

    val PDB_COMPATIBILITY = Compatibility(
        name = "Pdb",
        packageName = "pdb.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6C5CE7,
        targets = listOf(
            AppTarget(version = "2.135.1", versionCode = 2709),
            // 2.143.0 (versionCode 2785) — re-anchored: the app-scoped base
            // activity moved Lez0; → Ljd1;, and the profile ⋮ menu row model,
            // menu host, click dispatcher and chat icon id were all re-resolved
            // (see patches/pdb/soul/ProfileChatAnchors.kt and PdbReanchorTest).
            AppTarget(version = "2.143.0", versionCode = 2785)
        )
    )

    val SKILLSHARE_COMPATIBILITY = Compatibility(
        name = "Skillshare",
        packageName = "com.skillshare.Skillshare",
        // Single signed APK (no split splits), minSdk 21 / targetSdk 36.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00C06F,
        // Signer of the analyzed 5.4.81 build (CN=fuze.cc).
        signatures = setOf("da27959206fe1efefc8cbeb8922f6ff3a88f615135e663afef9fdfd82b83aaf4"),
        targets = listOf(
            AppTarget(version = "5.4.81", versionCode = 7706, minSdk = 21)
        )
    )


    val PLURALSIGHT_COMPATIBILITY = Compatibility(
        name = "Pluralsight",
        packageName = "com.pluralsight",
        // Split bundle (.apks) extracted from the Play store.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF05A28,
        // Signer of the analyzed 2026.11.05 base APK (CN=Android, O=Google Inc.).
        signatures = setOf("8f7fc4fb327d54d6669dad0715f792fded4d353ffc6055b9750524b76ae31bcf"),
        targets = listOf(
            AppTarget(version = "2026.11.05", versionCode = 903935, minSdk = 32)
        )
    )

    val WE_LOVE_DEALS_COMPATIBILITY = Compatibility(
        name = "We Love Deals",
        packageName = "com.thina.welovedeals",
        // Split bundle (.apks): base + 30 config splits (languages/densities).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE4002B,
        // Signer of the analyzed 1.2.0 base APK (CN=Android, O=Google Inc.).
        signatures = setOf("eb7eaf29abbe462c70dddc9e6ddead80a9ee53fbbbb32a0e02bd4c7c2836953a"),
        targets = listOf(
            AppTarget(version = "1.2.0", versionCode = 87, minSdk = 24)
        )
    )

    val MYDIALOG_COMPATIBILITY = Compatibility(
        name = "MyDialog",
        packageName = "test.omobio.dialogsc",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF26522,
        // Same Dialog Selfcare cert across 18.6.5 and 18.7.0 (verified).
        // 18.7.3: rebuilt-native layout unchanged from 18.7.2 (smali diff is a
        // version bump only; RN bundle rehashed but anchors byte-identical).
        targets = listOf(
            AppTarget(version = "18.7.3", versionCode = 1130100235),
            AppTarget(version = "18.7.2", versionCode = 1130100233),
            AppTarget(version = "18.7.0", versionCode = 1130100232),
            AppTarget(version = "18.6.5", versionCode = 1130100213)
        )
    )

    val MYDIALOG_COMPATIBILITY_PROD = Compatibility(
        name = "MyDialog",
        packageName = "net.omobio.dialogsc",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF26522,
        targets = listOf(
            AppTarget(version = "18.7.3", versionCode = 1130100235),
            AppTarget(version = "18.7.2", versionCode = 1130100233),
            AppTarget(version = "18.7.0", versionCode = 1130100232),
            AppTarget(version = "18.6.5", versionCode = 1130100213)
        )
    )

    val HUTCH_COMPATIBILITY = Compatibility(
        name = "Hutch",
        packageName = "com.omobio.etisalatone",
        // 5.0.0 ships only as a split bundle (base + config.<abi>/<density>/<locale>);
        // 4.4.1 was a universal APK. The signer is the vendor key across both.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xEE1C25,
        // CN=EtISaLaToMoBiO — R8-shrunk RN build by Omobio.
        signatures = setOf("76700e2a20bf441efba368d36e1cfc186c2ef30053e1c5ecb3fec6e32233459d"),
        targets = listOf(
            // 5.0.0: RN build re-shrank the R8 survivor packages (j4/i4/h4/g4/f4 →
            // I4/H4/G4/F4/E4) and swapped react-native-ssl-pinning for
            // react-native-ssl-public-key-pinning. Re-audited 2026-12-18.
            AppTarget(version = "5.0.0", versionCode = 400520001, minSdk = 24),
            AppTarget(version = "4.4.1", versionCode = 400426001, minSdk = 24)
        )
    )

    val MATERIAL_CAPSULE_COMPATIBILITY = Compatibility(
        name = "Material Capsule",
        packageName = "com.pryshedko.mtisland",
        // Split-APK XAPK: base + config.<abi>/<density>/<locale>.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6750A4,
        // Play-signing certificate of the base APK ("CN=Android, O=Google Inc.").
        signatures = setOf("63e05db5ac02a4147a134b5209edca396cce8c46a9edb09b3173d3d5c821341e"),
        targets = listOf(
            AppTarget(
                version = "17.3",
                // The 17.3 XAPK ships only config.arm64_v8a native code.
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 173),
                minSdk = 32,
            ),
            AppTarget(
                version = "20.5",
                // The 20.5 XAPK ships config.arm64_v8a + config.armeabi_v7a
                // native code (four androidx .so files each, no pairipcore).
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 205,
                    SupportedAbi.ARMEABI_V7A to 205,
                ),
                minSdk = 32,
            )
        )
    )

    val NIKE_RUN_CLUB_COMPATIBILITY = Compatibility(
        name = "Nike Run Club",
        packageName = "com.nike.plusgps",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x111111,
        // Universal APK (arm64-v8a + armeabi-v7a + x86 + x86_64).
        signatures = setOf("25512576dacc619bd925d1ea05a3e140311d31b0b853183abe1d9da8fd3f240f"),
        targets = listOf(
            AppTarget(version = "4.80.0", versionCode = 1717895889, minSdk = 29),
            // 4.80.1 ships in multiple repacks with different versionCodes but the
            // same versionName and signer: APKMirror (…628 / …629) and APKCube (…625).
            // A universal APK is matched by any value in versionCodes; listing all
            // three lets either repack patch without duplicate (package, version) rows.
            AppTarget(
                version = "4.80.1",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 1717921625,
                    SupportedAbi.ARMEABI_V7A to 1717921628,
                    SupportedAbi.X86 to 1717921629,
                ),
                minSdk = 29,
            )
        )
    )

    val JOOBLE_COMPATIBILITY = Compatibility(
        name = "Jooble",
        packageName = "jooble.org",
        // XAPK bundle: base + config.arm64_v8a / mdpi / en splits (Flutter AOT in the abi split).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x00A0DC,
        signatures = setOf("b04f1f3ee9399ec2a19a4d5dfe2d9bfe708726d1a0ad20ab3dd8464d0d66fd5f"),
        targets = listOf(
            // Same Jooble cert across 1.47.0 and 1.49.0 (verified).
            AppTarget(version = "1.49.0", versionCode = 264064, minSdk = 24),
            AppTarget(version = "1.47.0", versionCode = 247611, minSdk = 24)
        )
    )

    val GLASSDOOR_COMPATIBILITY = Compatibility(
        name = "Glassdoor",
        packageName = "com.glassdoor.app",
        // XAPK bundle: base + config.arm64_v8a / mdpi / en splits.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0CAA41,
        signatures = setOf("417fbc259ee23a858641efaed3229cdca31cd9b514086c91fbe041b5c15fa952"),
        targets = listOf(
            // Same Glassdoor cert across 13.15.1 and 13.16.0 (verified).
            AppTarget(version = "13.16.0", versionCode = 125340, minSdk = 32),
            AppTarget(version = "13.15.1", versionCode = 125125, minSdk = 32)
        )
    )

    val SHIMA_COMPATIBILITY = Compatibility(
        name = "Shima+ Dynamic Island",
        packageName = "com.piyush.island",
        // XAPK bundle: base + config.mdpi (no ABI splits — no native libs at all).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        signatures = setOf("eebb863d29141f9157d3c50b47d05d1eb8a734d0c46781b9e3d015b71b751d1d"),
        targets = listOf(
            AppTarget(version = "0.5.1", versionCode = 9, minSdk = 32)
        )
    )

    // Proton VPN was removed from the bundle (2026-11-13): hxReborn's community patch is
    // a better implementation, so shipping a second, narrower unlock would only confuse
    // users. The git history keeps our version (three patches with toggles) if it is ever
    // wanted back.

    val STRAVA_COMPATIBILITY = Compatibility(
        name = "Strava",
        packageName = "com.strava",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFC4C02,
        targets = listOf(
            AppTarget(version = "486.9", versionCode = 12400193),
            AppTarget(version = "486.11", versionCode = 12400195),
            AppTarget(version = "490.15", versionCode = 12400619),
            AppTarget(version = "494.14", versionCode = 12401045),
        )
    )
}
