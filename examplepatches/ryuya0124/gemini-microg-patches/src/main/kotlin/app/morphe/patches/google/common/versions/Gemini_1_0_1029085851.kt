package app.morphe.patches.google.common.versions

val gemini101029085851 = gemini101009090390.copy(
    versionName = "1.0.1029085851",
    versionCode = "361",
    minSdk = 28,
    inputSha256 = mapOf(
        "gemini-base.apk" to "cc592b31a4af9b62cc0e170c64ae5470fa0fac7f02bd71f30086f244af9e4f5e",
        "gemini-base-api28.apk" to "2ca0b30785663b61f0770447446c4568bbc7b9f203ea74d34bb83963412581f1"
    ),
    validation = listOf(
        "2026-12-05: two Google-signed XAPK bases, minSdk 28 and 32; five exact Google package strings in each",
        "2026-12-05: four default patches each; API 31 and 37 emulator launches reached sign-in with Google 17.80.18.ve.arm64"
    )
)
