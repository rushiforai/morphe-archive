package app.morphe.patches.google.common.versions

val gemini444 = gemini101029085851.copy(
    versionName = "1.0.411.1041356000.0-release",
    versionCode = "444",
    // Morphe lists one target per version. Each APK keeps its own minimum SDK.
    minSdk = 28,
    inputSha256 = mapOf(
        "gemini-base.apk" to "f79df54ffe17a7eaf593e012fb5208400b06e69d951d84ea5ed018419da53ab6",
        "gemini-base-api28.apk" to "84b7722408500bc51bdf604ff670bc41f2caab47adbec584aae5a61b3959ea38",
        "gemini-base-api29.apk" to "4e5d745a68c6eed58d18910b8417ea033375a5ab93e363b3d5bbb6d06b8f6d39",
    ),
    validation = listOf(
        "Google-signed Play Store API 32 base and APKMirror API 28 and 29 bases share version code 444.",
        "API 31 emulator: API 28 and 29 launchers both received chat replies with Google 17.86.10.ve.",
    ),
)
