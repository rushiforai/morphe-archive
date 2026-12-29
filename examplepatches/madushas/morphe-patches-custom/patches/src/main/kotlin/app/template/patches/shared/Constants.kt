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
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6C5CE7,
        // Signer of the analyzed 2.145.0 base APK (CN=pdb, OU=16songs).
        signatures = setOf("1343aefb759cd892c9c84523d34544cae6881e6c01d2f7b162837b43c73723df"),
        targets = listOf(
            // 2.145.0 (versionCode 2800), minSdk 29, APKS: base + config.arm64_v8a
            // + density/locale splits. From-scratch anchor set in patches/pdb/.
            AppTarget(version = "2.145.0", versionCode = 2800, minSdk = 29)
        )
    )

    val SKILLSHARE_COMPATIBILITY = Compatibility(
        name = "Skillshare",
        packageName = "com.skillshare.Skillshare",
        // Single signed APK (no split splits); 5.5.0 is minSdk 23 / targetSdk 36.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00C06F,
        // Signer of the analyzed 5.4.81 and 5.5.0 builds (CN=fuze.cc).
        signatures = setOf("da27959206fe1efefc8cbeb8922f6ff3a88f615135e663afef9fdfd82b83aaf4"),
        targets = listOf(
            // 5.5.0 (versionCode 7711), minSdk 23; signer unchanged. Sentry was
            // removed from this build, so the tracker patch skips that optional anchor.
            AppTarget(version = "5.5.0", versionCode = 7711, minSdk = 23),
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
            AppTarget(version = "4.4.1", versionCode = 400426001, minSdk = 24),
            // 5.1.0 (versionCode 400540001), minSdk 24; signer unchanged.
            AppTarget(version = "5.1.0", versionCode = 400540001, minSdk = 24)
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
            ),
            // 20.9 (versionCode 209), minSdk 32; XAPK ships config.arm64_v8a +
            // config.armeabi_v7a like 20.5; signer unchanged.
            AppTarget(
                version = "20.9",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 209,
                    SupportedAbi.ARMEABI_V7A to 209,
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
            // 1.51.0 (versionCode 295879), minSdk 24; signer unchanged.
            AppTarget(version = "1.51.0", versionCode = 295879, minSdk = 24),
            // Same Jooble cert across 1.47.0, 1.49.0 and 1.51.0 (verified).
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
            // 13.18.1 (versionCode 125682), minSdk 32; signer unchanged.
            AppTarget(version = "13.18.1", versionCode = 125682, minSdk = 32),
            // Same Glassdoor cert across 13.15.1, 13.16.0 and 13.18.1 (verified).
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
        // One signer, no rotation: the v3.0 app certificate is identical on 0.5.1 and
        // 0.7.0. 0.7.0 also carries Android 17 v3.2 hybrid classical/PQC signers, but
        // those are the same two certificates on both APKPure builds, so they identify
        // the distribution pipeline rather than the app and are deliberately not pinned.
        signatures = setOf("eebb863d29141f9157d3c50b47d05d1eb8a734d0c46781b9e3d015b71b751d1d"),
        targets = listOf(
            AppTarget(version = "0.7.0", versionCode = 18, minSdk = 32),
            AppTarget(version = "0.5.1", versionCode = 9, minSdk = 32)
        )
    )

    // Proton VPN was removed from the bundle (2026-11-13): hxReborn's community patch is
    // a better implementation, so shipping a second, narrower unlock would only confuse
    // users. The git history keeps our version (three patches with toggles) if it is ever
    // wanted back.

    val BING_COMPATIBILITY = Compatibility(
        name = "Bing / Copilot",
        packageName = "com.microsoft.bing",
        // Play split bundle: base + ABI/density splits.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0078D4,
        // CN=Microsoft Bing for Android, O=Microsoft Corporation.
        signatures = setOf("7af48ee50f6e3a5419a89b8234080c37a6b9848c6f8e4de7ec71c5794d1184e2"),
        targets = listOf(
            AppTarget(
                version = "34.7.441217022",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 441217022),
                minSdk = 30,
            ),
            // 34.7.441218006 (versionCode 441218006), minSdk 30; signer
            // unchanged (CN=Microsoft Bing for Android).
            AppTarget(
                version = "34.7.441218006",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 441218006),
                minSdk = 30,
            )
        )
    )

    val PIXEL_STUDIO_COMPATIBILITY = Compatibility(
        name = "Pixel Studio",
        packageName = "com.google.android.apps.pixel.creativeassistant",
        // APKM split bundle, minSdk 34 / targetSdk 36.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x8AB4F8,
        // CN=Android, OU=Android, O=Google Inc. (analyzed base APK).
        signatures = setOf("f53ab353fb0042ba9905bab50e838a549ba4a8f25df9d56c8a759277a158fd7d"),
        targets = listOf(
            AppTarget(
                version = "2.3.001.1014772875.01-release",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 192741),
                minSdk = 34,
            )
        )
    )

    val DEEPSEEK_COMPATIBILITY = Compatibility(
        name = "DeepSeek",
        packageName = "com.deepseek.chat",
        // APKS bundle: base + ABI/density/language splits, minSdk 24 (2.10.4+ is 29).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x3D5AFE,
        signatures = setOf(
            // Current v3.1 signer (minSdk 33+), CN=DeepSeek, verified on 2.10.4.
            "c6893c5368f7b5122fecdafc6c4ecf49e0b3dc4e42bd166cdb646907788c7ffa",
            // Legacy v2 signer (minSdk 24-32), CN=Android, OU=Android, O=Google Inc.
            "1eecc46fdc2173437d70140f163aaa97941d41b04d91da3eb689aec4f339abeb",
        ),
        targets = listOf(
            AppTarget(
                version = "2.10.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 302),
                minSdk = 24,
            ),
            AppTarget(
                version = "2.10.4",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 310),
                minSdk = 29,
            ),
            // 2.11.1 (versionCode 314), minSdk 29; signer unchanged.
            AppTarget(
                version = "2.11.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 314),
                minSdk = 29,
            ),
        )
    )

    val KIMI_COMPATIBILITY = Compatibility(
        name = "Kimi",
        packageName = "com.moonshot.kimichat",
        // APKM bundle: base + ABI/density/language splits, minSdk 26.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111,
        signatures = setOf(
            // Current v3 signer (minSdk 33+), CN=moonshot.
            "ffe237c0e032ca5d2ee217d685edf253382ac7c54316b5b7b7b099e40dbbec3b",
            // Legacy v2 signer (minSdk 24-32), CN=Android, OU=Android, O=Google Inc.
            "12d315dfaf119f44a08b9c2255d795722cc4850fd80024a27b977cdf87f0a69a",
        ),
        targets = listOf(
            AppTarget(
                version = "3.2.3",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 395),
                minSdk = 26,
            ),
            // 3.2.5 (versionCode 397), minSdk 26; signer unchanged (CN=moonshot).
            AppTarget(
                version = "3.2.5",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 397),
                minSdk = 26,
            ),
            // 3.2.6 (versionCode 398), minSdk 26; signer unchanged (CN=moonshot).
            AppTarget(
                version = "3.2.6",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 398),
                minSdk = 26,
            )
        )
    )

    val GROK_COMPATIBILITY = Compatibility(
        name = "Grok",
        packageName = "ai.x.grok",
        // Split bundle: 1.2.66 ships as APKM (base + arm64_v8a + density/language
        // splits, minSdk 29); 1.2.60 shipped as XAPK (minSdk 32). The patch
        // fingerprints match both releases structurally, since R8 renamed nearly
        // every obfuscated owner between them.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        // CN=Android, OU=Android, O=Google Inc. (analyzed base APK, unchanged signer).
        signatures = setOf("521bf5ce7c981faba4ebd86d23f778885537cad021bc107d8915d005e99f4a12"),
        targets = listOf(
            AppTarget(
                version = "1.2.66-release.00",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 11266200),
                minSdk = 29,
            ),
            AppTarget(
                version = "1.2.60-release.01",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 11260201),
                minSdk = 32,
            ),
            // 1.2.67-release.01 (versionCode 11267201), minSdk 29; signer
            // unchanged (CN=Android, OU=Android, O=Google Inc.).
            AppTarget(
                version = "1.2.67-release.01",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 11267201),
                minSdk = 29,
            )
        )
    )

    val GROK_BUILD_COMPATIBILITY = Compatibility(
        name = "Grok Build",
        packageName = "ai.x.grok.build",
        // APKM bundle: base + arm64_v8a/x86_64 + density splits, minSdk 28.
        // Separate package, signer and codebase (Cursor Android rebrand); never
        // share Grok's compatibility or app-layer anchors.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x383838,
        // CN=Android, OU=Android, O=Google Inc. (analyzed base APK).
        signatures = setOf("cdcb47a648c4cd50ada612b4ad849cb85feeb4e660b02de95d06e41d88f25829"),
        targets = listOf(
            AppTarget(
                version = "0.6.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2751),
                minSdk = 28,
            )
        )
    )

    // Original Microsoft Publisher for Android App Bundles signing certificate (DER, Base64).
    // SHA-256: 1fb4de760f40f30e66d308518a1bd9d14ef1411bffa9d6762876b602661d54ed
    // Used only when an app-specific seed is required; never trusted for another package.
    const val COPILOT_ORIGINAL_CERT_B64 =
        "MIIGqDCCBJCgAwIBAgITMwAAAAZErL4ZV1WrCwAAAAAABjANBgkqhkiG9w0BAQwFADBWMQswCQYDVQQGEwJVUzEeMBwGA1UE" +
        "ChMVTWljcm9zb2Z0IENvcnBvcmF0aW9uMScwJQYDVQQDEx5NaWNyb3NvZnQgQW5kcm9pZCBQbGF5IEFwcCBQQ0EwHhcNMjIw" +
        "NTEyMjAxNjQxWhcNMzQwOTMwMjAxNjQxWjCBijELMAkGA1UEBhMCVVMxEzARBgNVBAgTCldhc2hpbmd0b24xEDAOBgNVBAcT" +
        "B1JlZG1vbmQxHjAcBgNVBAoTFU1pY3Jvc29mdCBDb3Jwb3JhdGlvbjE0MDIGA1UEAxMrTWljcm9zb2Z0IFB1Ymxpc2hlciBm" +
        "b3IgQW5kcm9pZCBBcHAgQnVuZGxlczCCAiIwDQYJKoZIhvcNAQEBBQADggIPADCCAgoCggIBALn51Zj4mjRzV/QoWukcePjP" +
        "Q0+SlNDsVxRrOrakXF4otiaTuctq35VRao49LVpB6u4w9/iX4ydvsTrgAHaqKDkYd4QgoLdX2h/Z6E+OsXf9xNRJdXRqNd1y" +
        "f4HEznGuSiTOT3IEDtZVQyPX3Oe8ysaRc49fhGtcUBcpHgclUbH4x25mfcELZmwB7aLkBJ+JczbYYcl0Qt+DBYquf/vwCh7S" +
        "S4zqM3fD3/+RVNwcfxAkKwrw0PgBmE3wsa9aHg2Ghrotpj6VGKWjm+Y4Yv0XFduhVAFRMudtK8HfMNWNLakB5Oj6Eomr800y" +
        "BvDjM8PWRULgszQUdpuWZp3c/orxfTf9GNbWXJU9DTtzYLpUKTdLZXub06iPgREhFjgnD4H+JRNVdbQXZ3dYmpvubG2S4laA" +
        "8qh+sUJg5bKw9zDOpdZSLV2B8bn9cDICsDcLDqqwiRgeAhYgUBcn0sRxK4P7H8UNBmtNYOroc+1qsFdFtxkIB9zWPSp+P4JA" +
        "tnGc6Bu1OOagXE5IKZ1YwWEg+T9Y+H1E0VH71eKL/I+k2H6HLi6SmkGGIzK1jo5NscINGZIbRHpOs6ozImFowa4vQZ4AltYW" +
        "LHmggD7T/MNj1mvOoL+LD4YSPCLmzd4IuNxxSWtAeSSU0UiV5bmKAY+nFaRPeC5jFIrfX6KNDMDgs6yF55GRAgMBAAGjggE4" +
        "MIIBNDAVBgNVHSUEDjAMBgorBgEEAYI3TAIBMB0GA1UdDgQWBBTWlxPw94t0Mgx96IP1XJFz6zV94zAfBgNVHSMEGDAWgBSV" +
        "BJ3bYDVMZcPfc6Wao5sRv+ls1DBfBgNVHR8EWDBWMFSgUqBQhk5odHRwOi8vd3d3Lm1pY3Jvc29mdC5jb20vcGtpb3BzL2Ny" +
        "bC9NaWNyb3NvZnQlMjBBbmRyb2lkJTIwUGxheSUyMEFwcCUyMFBDQS5jcmwwbAYIKwYBBQUHAQEEYDBeMFwGCCsGAQUFBzAC" +
        "hlBodHRwOi8vd3d3Lm1pY3Jvc29mdC5jb20vcGtpb3BzL2NlcnRzL01pY3Jvc29mdCUyMEFuZHJvaWQlMjBQbGF5JTIwQXBw" +
        "JTIwUENBLmNydDAMBgNVHRMBAf8EAjAAMA0GCSqGSIb3DQEBDAUAA4ICAQAsEC/+t6cqphgMUTGCVUvOf/gBy1wzfIx1QnIT" +
        "FDW5BdwQtmRxzzsrkeIv9063vnswmw+/lq3XLISUbvqM/r6xRpoI2A6/yK2SrYUjHzmnH0wfmsEwjPWDSFhoXyR5KITG2OnY" +
        "GuzPXA2Jstk4n9XiUYWjyQWXJoquO8jPHf9lk1O/Bu+UcivwXba4QvT9LngvOrG9x8A+3ds8uFnzryjC7k0AXbxdP/p3XCgJ" +
        "bUmIk1UN6lReD3zsnsNvMsuMMm35lLXRB9DUpNMy4e6qu/ibP4VjOoNMRquAO2RX8LXRFXDEaA8QU6VN3rlG4fBfw/6V97cg" +
        "Kppk6M7sjPc/JuRukLMOiC71uPQzZYQ4nF/BqyiK+hF4EpUdpoV0iRC143YrftI+xiqX3lE3eTF17rvCaVmxIhRVvIgYbZyh" +
        "TWhOb8GU1+MLwe23zM0onSLXCEgYm+mpc5lo1q5bux+uy1NoftIHX2ZLUVpB62fOmVXCLERv9By0/hpcaaQLLCbMYWe3H686" +
        "8kHH1DDflvRAZiEcg877WVwcAmOkeKTzvlUOxpv8J2pUmsazNd04pXXOOFsanGR7tGQIPy9FOSU58xXeSXXZpJnkC0reetcH" +
        "wnBp43owAulmRSnYjLRMDTeUwFkecBZYoWUg9AqP8yLUQlSGFunlB0LGjJEFN3906TKIIQ=="

    val COPILOT_COMPATIBILITY = Compatibility(
        name = "Microsoft Copilot",
        packageName = "com.microsoft.office.officehubrow",
        // Large APKM bundle: 362 MB base + 33 density/language/feature splits,
        // arm64-v8a only, minSdk 33 / targetSdk 36.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0078D4,
        // CN=Microsoft Publisher for Android App Bundles, O=Microsoft Corporation.
        signatures = setOf("1fb4de760f40f30e66d308518a1bd9d14ef1411bffa9d6762876b602661d54ed"),
        targets = listOf(
            AppTarget(
                version = "16.0.20813.20018",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 45629894),
                minSdk = 33,
            )
        )
    )

    val WILDLIFE_COMPATIBILITY = Compatibility(
        name = "VPN by Google",
        packageName = "com.google.android.apps.privacy.wildlife",
        // Split APKM: base + arm64-v8a + density/language splits, minSdk 34.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4285F4,
        // CN=Android, OU=Android, O=Google Inc. (analyzed base APK).
        signatures = setOf("ed0a72103a549f7a43003abd793463ed2053a617b5bfcd77030ce7805c0fd239"),
        targets = listOf(
            AppTarget(
                version = "2026.12.12.1042813214.0-release",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 133474),
                minSdk = 34,
            )
        )
    )

    val NINJAVPN_COMPATIBILITY = Compatibility(
        name = "Ninja VPN",
        packageName = "app.ninjavpn.android",
        // XAPK split bundle: base + config.arm64_v8a / hdpi / en / zh.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE11D2E,
        // Play app-signing certificate of the analyzed 1.4.8 base APK (v3 scheme).
        signatures = setOf("55be01db516cc19f5dc37163f9908216e1a3b2186e5e2df1c2f6bc72ee571bc2"),
        targets = listOf(
            AppTarget(
                version = "1.4.8",
                // The XAPK ships only arm64-v8a native code (Xray + WireGuard).
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 45),
                minSdk = 32,
            )
        )
    )

    val MINIMAX_COMPATIBILITY = Compatibility(
        name = "MiniMax",
        packageName = "com.minimax.ai",
        // APKM bundle: base + ABI/density/language splits, minSdk 24.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6C5CE7,
        // CN=MiniMax (analyzed base APK); unchanged across 4.25.0 and 4.26.1.
        signatures = setOf("46473a8e0f05a979b91fd242e01bd5d847b941e5e9a408841c2c77e4395b39ac"),
        targets = listOf(
            AppTarget(
                version = "4.25.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 42500),
                minSdk = 24,
            ),
            AppTarget(
                version = "4.26.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 42601),
                minSdk = 24,
            ),
        )
    )

    val LINER_COMPATIBILITY = Compatibility(
        name = "Liner",
        packageName = "com.getliner.liner",
        // APKCube split bundle (.apks): base + ABI/density/language splits, minSdk 24.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x3B82F6,
        // CN=Android, OU=Android, O=Google Inc. (analyzed base APK): v3 signer for
        // minSdk 33+, legacy v2 signer for minSdk 24-32.
        signatures = setOf(
            "cf2fbd199bb91b33785eceb60793101cb016833a6ff9b68a4250f50a006e0640",
            "410067bc96aa0db121a8c75edad887b4d59045c5c005ea8cd854d7f1d35559e6",
        ),
        targets = listOf(
            AppTarget(
                version = "26.45.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 10151),
                minSdk = 24,
            )
        )
    )

    val SIDER_COMPATIBILITY = Compatibility(
        name = "Sider",
        packageName = "ai.sider.ChatGPT.android",
        // Split bundle (.xapk): base + config.arm64_v8a + config.xxhdpi splits,
        // 4.2.1 is minSdk 26.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x10A37F,
        // CN=Android, OU=Android, O=Google Inc. (analyzed base APK); single signer,
        // no rotation.
        signatures = setOf("8ee4db83d4c82dc8b045ff46f61915aaf4bdefae454b42c2e39397ab49f09722"),
        targets = listOf(
            // 4.2.1 (versionCode 172), minSdk 26; signer unchanged.
            AppTarget(
                version = "4.2.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 172),
                minSdk = 26,
            ),
            AppTarget(
                version = "4.1.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 170),
                minSdk = 29,
            )
        )
    )

    val APNEO_COMPATIBILITY = Compatibility(
        name = "Apneo",
        packageName = "com.vmi.apneo.android",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x228BE6,
        signatures = setOf("e3b4bada92e058364dff926c71ea4222f9c1ec6b27b5dc4cdb648ad0a1fb25d6"),
        targets = listOf(
            AppTarget(version = "1.5.13827", versionCode = 13827, minSdk = 22)
        )
    )

    val STAMINA_COMPATIBILITY = Compatibility(
        name = "Stamina",
        packageName = "com.shuowang.stamina",
        // APKCube split bundle (.apks): base + arm64-v8a + 8 locale and 5 density splits.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0A0A0A,
        // CN=Android, OU=Android, O=Google Inc. (Play-signed base APK, v3 scheme only).
        signatures = setOf("59b07a8a60f81864b3992f4d30d5c6aa581f8b8c7e96708cee159802e41d7a31"),
        targets = listOf(
            AppTarget(version = "1.24.2", versionCode = 41, minSdk = 29)
        )
    )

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
