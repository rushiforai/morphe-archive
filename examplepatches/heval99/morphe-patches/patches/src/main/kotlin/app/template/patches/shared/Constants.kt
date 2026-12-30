package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

// The supported apps: one COMPATIBILITY_* entry per app, with only its newest verified AppTarget.
// Notes about an app (anchors, decisions, what was not checked) are in docs/app-notes/, one file per entry:
// COMPATIBILITY_AQUAMAIL -> docs/app-notes/aquamail.md. Add new ones there, not here.
// What stays here: the signer's name behind its hash, and a line or two where a value looks wrong without its reason.
object Constants {
    private const val FLASHSCORE_SOURCE_NOTE = "Download the .apks from apkcube.com"

    val COMPATIBILITY_SOFASCORE = Compatibility(
        name = "Sofascore", // App name as it appears in the Android launcher.
        packageName = "com.sofascore.results",
        apkFileType = ApkFileType.APKM, // Preferred or recommended file type.
        appIconColor = 0x384CF4, // Icon color in Morphe Manager.
        signatures = setOf("ecd3a2c9902adbef2653b105924a97f1755bbebb93c5f2b2a1fb56c7b009f841"), // CN=Sofa Score, O=SofaScore
        targets = listOf(
            AppTarget(
                version = "26.12.14",
                versionCode = 261214003
            )
        )
    )

    val COMPATIBILITY_FOTMOB = Compatibility(
        name = "FotMob",
        packageName = "com.mobilefootie.wc2010",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00985F,
        signatures = setOf("99eb36651caf7752dc34770ee1afbf5b5f4e07a906243904104eb5acc9ffbaf4"), // CN=Christer Nordvik, O=Score Service
        targets = listOf(
            AppTarget(
                version = "246.18986.20261214",
                versionCode = 18986
            )
        )
    )

    val COMPATIBILITY_MYFITNESSPAL = Compatibility(
        name = "MyFitnessPal",
        packageName = "com.myfitnesspal.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0072BC,
        signatures = setOf(
            "e391b8490556f1066d25f55a93a38b989d581545032c60ebab99b37bee2fdc28", // Google Play app signing key (CN=Android, O=Google Inc.)
            "e2f39185315095611b23f9602cef6332a89db8960ee76a45fb41eeef4975d95d" // CN=MyFitnessPal LLC (older builds, rotation lineage)
        ),
        targets = listOf(AppTarget(version = "26.50.0", versionCode = 51889))
    )

    val COMPATIBILITY_BOXBOX = Compatibility(
        name = "BoxBox",
        packageName = "club.boxbox.android",
        apkFileType = ApkFileType.APKM, // bundle-only on APKMirror and APKPure (checked 2026-10-07)
        appIconColor = 0xFF0000,
        signatures = setOf("ea97f13707620039a2c9d8ab8f3122304e1dedb58ea87b131845e0b14b8d7518"), // Google Play app signing key
        targets = listOf(
            AppTarget(version = "5.4.21", versionCode = 265)
        )
    )

    val COMPATIBILITY_365SCORES = Compatibility(
        name = "365Scores",
        packageName = "com.scores365",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107,
        signatures = setOf("08ab809258f8d7c0ac7451033d6b12c8ca70053ab4f37942fc988cb6571b963b"), // CN=Roe Aharoni, O=365 Scores
        targets = listOf(
            AppTarget(version = "15.0.4", versionCode = 1504)
        )
    )

    val COMPATIBILITY_LIVESCORE = Compatibility(
        name = "Livescore",
        packageName = "com.livescore",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC8102E,
        signatures = setOf("82bf3a1c6498d93a22c4fe6ab8f272d5a8495093a8e04a66b0b1c92cdcd12ebb"), // CN=Sebastian, O=Cloeme
        targets = listOf(AppTarget(version = "10.7", versionCode = 2322))
    )

    val COMPATIBILITY_FISHBUDDY = Compatibility(
        name = "FishBuddy",
        packageName = "no.fishbuddy_playground.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0288D1,
        signatures = setOf("dad0c2bd5066aeaf984967fd562e98ec7b4cced799ec9aab2a256d930eff389a"), // Google Play app signing key
        targets = listOf(
            AppTarget(version = "11.0.158", versionCode = 110158)
        )
    )

    val COMPATIBILITY_BRAVE = Compatibility(
        name = "Brave Browser",
        packageName = "com.brave.browser",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        signatures = setOf("9c2db70513515fdbfbbc585b3edf3d7123d4dc67c94ffd306361c1d79bbf18ac"), // CN=Chris Lacy, O=Digital Ashes
        // No versionCode: Brave's arm64 and x86_64 builds of one version have different ones.
        targets = listOf(
            AppTarget(version = "1.101.68"),
        )
    )

    // Same app as COMPATIBILITY_BRAVE, for the patches that Morphe Manager flags as experimental. Update both together.
    val COMPATIBILITY_BRAVE_EXPERIMENTAL = Compatibility(
        name = "Brave Browser",
        packageName = "com.brave.browser",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        signatures = setOf("9c2db70513515fdbfbbc585b3edf3d7123d4dc67c94ffd306361c1d79bbf18ac"), // CN=Chris Lacy, O=Digital Ashes
        targets = listOf(
            AppTarget(
                version = "1.101.68",
                isExperimental = true,
            ),
        )
    )

    val COMPATIBILITY_EASYNOTES = Compatibility(
        name = "EasyNotes",
        packageName = "easynotes.notes.notepad.notebook.privatenotes.note",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00ACFF,
        signatures = setOf("6591e7c2a62f9db462192e5417921fb74ecfd72f660e5270ef512b9a5fa4267a"), // CN=gulooloo, O=gulooloo
        targets = listOf(
            AppTarget(
                version = "1.3.69.1223",
                versionCode = 10577
            )
        )
    )

    val COMPATIBILITY_FAIREMAIL = Compatibility(
        name = "FairEmail",
        packageName = "eu.faircode.email",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        signatures = setOf("e02067249f5a350e0ec703fe9df4dd682e0291a09f0c2e041050bbe7c064f5c9"), // O=FairCode
        targets = listOf(
            AppTarget(version = "1.2345", versionCode = 2345)
        )
    )

    val COMPATIBILITY_AQUAMAIL = Compatibility(
        name = "Aqua Mail",
        packageName = "org.kman.AquaMail",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00B0FF,
        signatures = setOf("da3a93962f82949130f2869637f7abbd0d8f4fff3527a089b06a1078acb7d684"), // CN=Kostya Vasilyev, O="Hypnotica, Inc."
        targets = listOf(AppTarget(version = "2.8.4", versionCode = 200804039))
    )

    val COMPATIBILITY_WUNDERGROUND = Compatibility(
        name = "Weather Underground",
        packageName = "com.wunderground.android.weather",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        signatures = setOf("baea216abcdbf01625d10a858453c1c879e451ba5c4dda3eca77c08c6e20c8cd"), // CN=John Celenza, O=Weather Underground
        targets = listOf(AppTarget(version = "6.20.1", versionCode = 2019070035))
    )

    val COMPATIBILITY_MONEFY = Compatibility(
        name = "Monefy",
        packageName = "com.monefy.app.lite",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x8BC34A,
        signatures = setOf("1648cbbe1517389ffbf1d6e0dd911dab52656d53ed01be670f9caf112dbeb85e"), // CN=Monefy App, O=www.monefy.me
        targets = listOf(AppTarget(version = "1.23.9", versionCode = 2241))
    )

    val COMPATIBILITY_FLASHSCORE = Compatibility(
        name = "Flashscore",
        packageName = "eu.livesport.FlashScore_com",
        // APKS on purpose: the owner gets this app from apkcube.com, which serves .apks (hence the note too). APKM still works.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        signatures = setOf("2c8830db33069e1beb410e5f37ea0949b4c5852fde108c6e3895738e07226550"), // CN=Pavel Cvetler, O=LiveSport s.r.o.
        targets = listOf(
            AppTarget(version = "26.12.2", versionCode = 532, description = FLASHSCORE_SOURCE_NOTE),
        )
    )

    val COMPATIBILITY_ONEFOOTBALL = Compatibility(
        name = "OneFootball",
        packageName = "de.motain.iliga",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C853,
        signatures = setOf("5099231f83f0f6d011f15287f37fe37b6392f97b9908f6f44ea6cb86d44356ab"), // CN=Appsolute, OU=SD
        targets = listOf(
            AppTarget(version = "15.156.1", versionCode = 1045110502)
        )
    )

    val COMPATIBILITY_OSMAND = Compatibility(
        name = "OsmAnd",
        packageName = "net.osmand",
        apkFileType = ApkFileType.APKM, // bundle-only on APKMirror and APKPure (checked 2026-10-07)
        appIconColor = 0x7CB342,
        signatures = setOf("d192f4fffff2fae37f2821e4ca44f4cbe2483e7ffa24a8472043f685dd5bed27"), // CN=Victor Shcherb, OU=OsmAnd
        targets = listOf(
            AppTarget(version = "5.4.11", versionCode = 5411)
        )
    )

    val COMPATIBILITY_JETAUDIO = Compatibility(
        name = "jetAudio",
        packageName = "com.jetappfactory.jetaudio",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF6D00,
        signatures = setOf("6bd7d17bd3553400ef40222f4a7cd4cee0c0b276e97e3ce831baa7f1d0b71b4b"), // CN=JetAudio Team, O=JetAppFactory
        targets = listOf(AppTarget(version = "13.2.0", versionCode = 261370))
    )

    val COMPATIBILITY_FUTBIN = Compatibility(
        name = "Futbin",
        packageName = "com.futbin",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x26A69A,
        signatures = setOf("1cf7ff75f2e364c2e671321af98f86d35979fe8f3575da508b90d530df75e904"), // CN=Dirk Duncan, O=FUTBIN
        targets = listOf(AppTarget(version = "27.20", versionCode = 7020))
    )

    val COMPATIBILITY_PCW = Compatibility(
        name = "Pocket Color Wheel",
        packageName = "com.pocketcolorwheel.PCW",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9C27B0,
        signatures = setOf("fb2ba2a7e820705bd774b02f9c34b36a51bb6d0ebdbc81ff2d67b97ad39fd46c"), // Google Play app signing key
        targets = listOf(AppTarget(version = "3.27", versionCode = 58))
    )

    val COMPATIBILITY_YOUCUT = Compatibility(
        name = "YouCut",
        packageName = "com.camerasideas.trimmer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE91E63,
        signatures = setOf("0920a10484a7528eb20e8662b91c01f7263cbf725a06dc507c99e3267eb38d74"),
        targets = listOf(AppTarget(version = "1.730.1226", versionCode = 1226))
    )

    val COMPATIBILITY_MOONREADER = Compatibility(
        name = "Moon+ Reader",
        packageName = "com.flyersoft.moonreader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x283593,
        signatures = setOf("5ac646ebc68017e4cc582b11b1c2ae5d29b15d9b0ac3a54fc60972417b41c9ad"), // CN=Seany Zhou
        targets = listOf(AppTarget(version = "11.0", versionCode = 1100004))
    )

    val COMPATIBILITY_LIBRERA = Compatibility(
        name = "Librera",
        packageName = "com.foobnix.pdf.reader",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5,
        signatures = setOf("cdf4e1c31c41a55ed72896bf443ce56d50fb34bb933e3189b3ddc2609c90d8f9"), // CN=Ivan Ivanenko
        targets = listOf(AppTarget(version = "10.2.51", versionCode = 7908))
    )

    val COMPATIBILITY_ALARMCLOCK = Compatibility(
        name = "Alarm Clock Xtreme",
        packageName = "com.alarmclock.xtreme.free",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF44336,
        signatures = setOf("7638e4e83b50c513ec1eb886301a451b6f0751cf470ec9921e916a6818203359"), // CN=Irene Duke
        targets = listOf(AppTarget(version = "26.06.0", versionCode = 70004221))
    )

    val COMPATIBILITY_BUSINESSCALENDAR = Compatibility(
        name = "Business Calendar 2",
        packageName = "com.appgenix.bizcal",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009688,
        signatures = setOf("53d3dc3f50ea8256ea27768bc0c6c24d44c1dcf8b478fa08496a721658a21a8f"), // CN=Michael Kopplin, O=Mikado Software
        targets = listOf(AppTarget(version = "2.56.0", versionCode = 256001))
    )

    val COMPATIBILITY_EXPERTPLAYER = Compatibility(
        name = "TV Smarters Player Expert",
        packageName = "app.expert.player",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        signatures = setOf(
            "78601372350f222eed7007cd300a115fd215dacd7b2352c5077d6db026b4168a", // Google Play app signing key (11.6.3)
            "d27f7ca42f2fa8952c535d92368d6a60c2b62e8f0af206de5768d10d488041b0", // O=IPTV, official direct build (owner-trusted 2026-12-09)
        ),
        targets = listOf(AppTarget(version = "12.0.2", versionCode = 331))
    )

    val COMPATIBILITY_SIMPLERADIO = Compatibility(
        name = "Simple Radio",
        packageName = "com.streema.simpleradio",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF6D00,
        signatures = setOf("e9dc74df7439ad7a73c7cb916b7dd5697281e0a3f6bfac93208ec7bd9f70725a"), // OU=Streema
        targets = listOf(AppTarget(version = "6.3.2", versionCode = 908))
    )

    val COMPATIBILITY_PIMUSICPLAYER = Compatibility(
        name = "Pi Music Player",
        packageName = "com.Project100Pi.themusicplayer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3F51B5,
        signatures = setOf("f1b56e1d0e7901712e4ed9be385a34b7a11b696c60c9f458cf804ae3cf0f8636"), // CN=100PiDevs, O=Team100Pi
        targets = listOf(AppTarget(version = "3.2.4.0_release_1", versionCode = 32401))
    )

    val COMPATIBILITY_SHAZAM = Compatibility(
        name = "Shazam",
        packageName = "com.shazam.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0088FF,
        signatures = setOf("bffeb14903fbc92fffe6404a3654098a3f85c81a3513afd5dceac121cd678d1c"), // CN=Tony Miller, O=Shazam Entertainment Ltd.
        targets = listOf(
            AppTarget(version = "17.3.0-261203", versionCode = 1700300),
        )
    )

    val COMPATIBILITY_PODCASTREPUBLIC = Compatibility(
        name = "Podcast Republic",
        packageName = "com.podcast.podcasts",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF5722,
        signatures = setOf("5efb79c6024b970c74f30a2012aa63cb018140966a397e709bcb11f74fd7de01"), // CN=Yoga Monkey, O=Guru
        targets = listOf(AppTarget(version = "9.17.0-260909124", versionCode = 260909124))
    )

    val COMPATIBILITY_CASTBOX = Compatibility(
        name = "Castbox",
        packageName = "fm.castbox.audiobook.radio.podcast",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF44336,
        signatures = setOf("5efb79c6024b970c74f30a2012aa63cb018140966a397e709bcb11f74fd7de01"), // CN=Yoga Monkey, O=Guru
        targets = listOf(AppTarget(version = "11.27.0-261014339", versionCode = 261014339))
    )

    val COMPATIBILITY_SOUNDHOUND = Compatibility(
        name = "SoundHound",
        packageName = "com.melodis.midomiMusicIdentifier.freemium",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        signatures = setOf("56d8b2577bea4cb34487e6c60225f1e3f0abc39e24fd34e45769876ebb062a3c"), // O=Melodis
        targets = listOf(AppTarget(version = "10.5.8", versionCode = 21134))
    )

    val COMPATIBILITY_ONECRICKET = Compatibility(
        name = "OneCricket",
        packageName = "one.cricket.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0D47A1,
        signatures = setOf("6e795e00c60134f927a1a8d61677926fadac536befce84d617358def4ae8a4d9"), // CN=OneCricket, O=OneCricket
        targets = listOf(AppTarget(version = "26.10.01", versionCode = 91))
    )

    val COMPATIBILITY_FISHINGPOINTS = Compatibility(
        name = "Fishing Points",
        packageName = "com.gregacucnik.fishingpoints",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        signatures = setOf("4e8e4f711a222f9c9c75b4fa1560bb3cb09d7a25b1ce26db1808b2b0e042ca15"), // CN=Grega Cucnik
        targets = listOf(AppTarget(version = "4.8.3", versionCode = 414))
    )

    val COMPATIBILITY_AISCORE = Compatibility(
        name = "AiScore",
        packageName = "com.onesports.score",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C853,
        signatures = setOf("175a57de17de7811434710e42b2afbbf8e60811e54a6e570b740fa7bb4c6906f"), // CN=onescore, O=onescore
        targets = listOf(AppTarget(version = "4.3.5", versionCode = 301))
    )

    val COMPATIBILITY_BESOCCER = Compatibility(
        name = "BeSoccer",
        packageName = "com.resultadosfutbol.mobile",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D32,
        signatures = setOf("97f9d6deb3d9d3ca623528b77dddc530c49516c90e948628e0354bb530cc3b6f"), // CN=Alejandro Sanchez Blanes, O=Resultados-Futbol.com
        targets = listOf(AppTarget(version = "6.8.0", versionCode = 23005556))
    )

    val COMPATIBILITY_NATIVECAMERA = Compatibility(
        name = "Native Camera",
        packageName = "com.rawcam.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xD0BCFF,
        signatures = setOf("e6cb3d3dc3c31c4ffbcc5a2b95d71875c1861ee2b17ddc3e591471c274bd9768"), // Google Play app signing key
        targets = listOf(
            AppTarget(version = "1.4.8", versionCode = 60)
        )
    )

    val COMPATIBILITY_ZTNNOTEPAD = Compatibility(
        name = "#Notepad",
        packageName = "com.ztnstudio.notepad",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107,
        signatures = setOf("d7508eb3c26f90cbf457dc823b6008f4927d78bf0e64edcde5472fff9564bde5"), // O=ZTN Studios
        targets = listOf(AppTarget(version = "5.4.4.19080", versionCode = 19080))
    )

    val COMPATIBILITY_SMARTWOD = Compatibility(
        name = "SmartWOD Timer",
        packageName = "net.smartwod.timer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x333333,
        signatures = setOf("0c002344faaad0e17db0deca425519632476f7d2d9ebda4fb99f6828d9c73f99"), // Google Play app signing key
        targets = listOf(AppTarget(version = "1.48.6", versionCode = 10000420))
    )

    val COMPATIBILITY_BLUEMAIL = Compatibility(
        name = "BlueMail",
        packageName = "me.bluemail.mail",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x006CEF,
        signatures = setOf("46cc9dad502c7581cb5fa56c1e7ea092db8f31948f4a6af2388fcf9391c41af6"), // O=BlueMail
        targets = listOf(AppTarget(version = "2.2.456", versionCode = 49517))
    )

    val COMPATIBILITY_TRUECALLER = Compatibility(
        name = "Truecaller",
        packageName = "com.truecaller",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0087FF,
        signatures = setOf("7712b5f255f2c85b8b164519116ac4381bb9a3582dcdd2b73ac06ee7464913ae"), // CN=truecaller
        targets = listOf(AppTarget(version = "26.49.9", versionCode = 2649009))
    )

    val COMPATIBILITY_HEVY = Compatibility(
        name = "Hevy",
        packageName = "com.hevy",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x101012,
        signatures = setOf("add9aa0d804a1a14a04119d44fa7cb4cc229c86322991eda526f5455d11580ef"), // Google Play app signing key
        targets = listOf(AppTarget(version = "3.6.2", versionCode = 3533118))
    )

    val COMPATIBILITY_EASYLAUNCHER = Compatibility(
        name = "Easy Homescreen",
        packageName = "easy.launcher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x212121,
        signatures = setOf("b85f085f998a77c5feedc1ddc5c75c51b68bb1a0e0c7881cd924130c9f7bb45a"), // Google Play app signing key
        targets = listOf(AppTarget(version = "1.10.37", versionCode = 11037))
    )

    val COMPATIBILITY_CREX = Compatibility(
        name = "CREX",
        packageName = "in.cricketexchange.app.cricketexchange",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x262626,
        signatures = setOf("b9e623fa79aeb566d3388d717d074da7ae4e63160440d24f89c5c0f2af37ea07"), // CN=Purushotam Rawat
        targets = listOf(AppTarget(version = "26.12.06", versionCode = 692))
    )

    val COMPATIBILITY_INTERVALTIMER = Compatibility(
        name = "Interval Timer",
        packageName = "cc.dreamspark.intervaltimer",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x607D8B,
        signatures = setOf("3de6afd771d45215b2fed0573cf27a726a78ec4d151b04efb1c0ce160fa96a48"), // CN=Su-Au Hwang, O=dreamspark.cc
        targets = listOf(AppTarget(version = "2.3.31", versionCode = 239031))
    )

    val COMPATIBILITY_VESSELFINDER = Compatibility(
        name = "VesselFinder",
        packageName = "com.astrapaging.vff",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x112D5A,
        signatures = setOf("d24b40de530cd622a604740c9dd036475ee6acfb326d29e34a06adcd1f6c6a1f"), // CN=Astra Paging Ltd., O=Astra Paging Ltd.
        targets = listOf(AppTarget(version = "6.8.0", versionCode = 680))
    )

    val COMPATIBILITY_WSJ = Compatibility(
        name = "The Wall Street Journal",
        packageName = "wsj.reader_sp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000, // Black WSJ logotype on a #F7F7F7 adaptive-icon background.
        signatures = setOf("23bb0cd3b5fbc3fdd4f869b2c423ef79ea25ff7c54b06ea29ccd49472f66451f"), // CN=Wall Street Journal Digital Network, O=The Wall Street Journal
        targets = listOf(AppTarget(version = "15.15.0.46456", versionCode = 710046456))
    )

    val COMPATIBILITY_BREVENT = Compatibility(
        name = "Brevent",
        packageName = "me.piebridge.brevent",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0288D1,
        signatures = setOf("b7ab38fa38c82ef3cb28b1f9044c0360794abf109bcb2ce97e8ad939d736bd1f"), // CN=Liu DongMiao, O=piebridge.me
        targets = listOf(AppTarget(version = "4.2.32.1", versionCode = 541))
    )

    val COMPATIBILITY_MONEYCONTROL = Compatibility(
        name = "Moneycontrol",
        packageName = "com.divum.MoneyControl",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0066A1,
        signatures = setOf("032e7418eec3fc2935e7235dca5abb40f180f57b616977499b24634c96b26064"), // CN=Ganapathy, O=Divum Corporate Services
        // Experimental (owner, 2026-10-14): not tested on a device, Akamai blocks the emulator even on the original app.
        targets = listOf(AppTarget(version = "14.6.4", versionCode = 639, isExperimental = true))
    )

    val COMPATIBILITY_HYPERION = Compatibility(
        name = "Hyperion Launcher",
        packageName = "projekt.launcher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3C59AD, // Mid-point of the icon's blue-to-indigo background gradient.
        signatures = setOf("b83ad17c73dc062be4dc188f2b91e7f7632f69f85f962616e6866effe43bf603"), // O=projekt
        targets = listOf(AppTarget(version = "2.2.22", versionCode = 20222))
    )

    val COMPATIBILITY_SMARTLAUNCHER = Compatibility(
        name = "Smart Launcher",
        packageName = "ginlemon.flowerfree",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2196F3, // Smart Launcher's blue
        signatures = setOf("dbc3effb13da2f7447a07f29b9e9c605e301d001196301897a1656c75b22de60"), // CN=vincenzo colucci
        targets = listOf(AppTarget(version = "6.6 build 031", versionCode = 660310))
    )

    val COMPATIBILITY_GUARDIAN = Compatibility(
        name = "The Guardian",
        packageName = "com.guardian",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x052962, // Guardian navy.
        signatures = setOf("4965429ead99251c84c2d557d4e6f36c7bc3b35c1ea18e1996bcca13e55a9e7d"), // CN=Android, O=Guardian News and Media
        targets = listOf(AppTarget(version = "6.244.23717", versionCode = 23717))
    )

    val COMPATIBILITY_YAHOO_SPORTS = Compatibility(
        name = "Yahoo Sports",
        packageName = "com.yahoo.mobile.client.android.sportacular",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6001D2, // Yahoo purple.
        signatures = setOf("d3f1fb1b2c81e096e3f5809a503afda0cfaf56b9d39dedc656ee2660acef614c"), // CN=Yahoo! mobile CA, O=Yahoo! Inc.
        targets = listOf(AppTarget(version = "12.31.0", versionCode = 11168802))
    )

    val COMPATIBILITY_BLUETOOTH_FINDER = Compatibility(
        name = "Bluetooth Scanner",
        packageName = "com.pzolee.bluetoothscanner",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1084F7, // The icon's Bluetooth blue (on black).
        signatures = setOf("62799dcaf6986c6c512397a1d0bcb7f2f212685f3f97f8c5f3f5084f8df0e380"), // CN=Zoltan Pallagi
        targets = listOf(AppTarget(version = "1.9.5", versionCode = 95))
    )

    val COMPATIBILITY_BLE_SCANNER = Compatibility(
        name = "BLE Scanner",
        packageName = "com.macdom.ble.blescanner",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E59A8, // Mid-point of the icon's blue gradient.
        signatures = setOf("bdfa4f78a08ea34576beba64605359c93df8ae7b6b53f896741af52d3a8a0977"), // CN=Ashok Domadiya
        targets = listOf(AppTarget(version = "4.9", versionCode = 76))
    )

    val COMPATIBILITY_IR_CODE_FINDER = Compatibility(
        name = "IrCode Finder",
        packageName = "ru.wasiliysoft.ircodefindernec",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009688, // The icon's teal background.
        signatures = setOf("79131c22b4d86ad2ab256d9fca57e7b7ffea7b84b09a67b4b26226ac7d92c2c3"), // CN=Vitaliy Vasilchenko, O=WasiliySoft
        targets = listOf(AppTarget(version = "14.17.0 build 206 InAPP", versionCode = 206))
    )

    val COMPATIBILITY_PRO_LAUNCHER = Compatibility(
        name = "Pro Launcher",
        packageName = "app.prolauncher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111, // The icon's near-black background (white glyph).
        signatures = setOf("07fd559fb0d1e34ee71433f11e1ca05945a069f8009d7214f74c3770a6bd6da7"), // Google Play app signing key
        targets = listOf(AppTarget(version = "v2.4.6", versionCode = 279))
    )

    val COMPATIBILITY_NIAGARA = Compatibility(
        name = "Niagara Launcher",
        packageName = "bitpit.launcher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x03004C, // The adaptive icon's background colour (ic_launcher_background).
        signatures = setOf("ccb918002c40334b416899258de4f730a36c5d38821b3cb6fcb8c15a4b8198ed"), // CN=Peter Huber
        targets = listOf(AppTarget(version = "1.16.42", versionCode = 1649))
    )

    val COMPATIBILITY_VIA = Compatibility(
        name = "Via",
        packageName = "mark.via.gp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFB700, // The icon's largest stroke (amber; with red and blue, on white).
        signatures = setOf("3df7f89d3b8d1315f05710c914fccbcf3a4e24980afddccb8dcebde90836a390"), // CN=Various Tu
        targets = listOf(AppTarget(version = "7.7.0", versionCode = 20261222))
    )

    val COMPATIBILITY_DIGISPORT = Compatibility(
        name = "Digi Sport",
        packageName = "ro.rcsrds.digisport",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1D56A8, // The icon's blue gradient (mid-tone).
        signatures = setOf("014322fe24ad21500ec22894f597be2f29904fe0762f7a27b887762de80c2853"), // CN=DigiSport, O=RCS&RDS
        targets = listOf(AppTarget(version = "1.1.17", versionCode = 77))
    )

    val COMPATIBILITY_FOOTBALL433 = Compatibility(
        name = "433",
        packageName = "com.football433",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF1FF00, // The adaptive icon's neon yellow background.
        signatures = setOf("87a49808a3bbed73e6af698a594f2ef984d35a36bda298eb400a5b2ed29fb2d0"), // Google Play app signing key
        targets = listOf(AppTarget(version = "2.3.688", versionCode = 1008))
    )

    // Same app as COMPATIBILITY_FOOTBALL433, only for "Disable telemetry" (experimental). Update both together.
    val COMPATIBILITY_FOOTBALL433_EXPERIMENTAL = Compatibility(
        name = "433",
        packageName = "com.football433",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF1FF00,
        signatures = setOf("87a49808a3bbed73e6af698a594f2ef984d35a36bda298eb400a5b2ed29fb2d0"), // Google Play app signing key
        targets = listOf(AppTarget(version = "2.3.688", versionCode = 1008, isExperimental = true))
    )

    val COMPATIBILITY_MAILCOM = Compatibility(
        name = "mail.com",
        packageName = "com.mail.mobile.android.mail",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x283167, // The adaptive icon's navy background.
        signatures = setOf("07ada0886afd11865d631373b2078ee6d15d8c4769f622b890bcbef778ccdfbe"), // CN=Raimund Rix, O=1&1 Mail & Media GmbH
        targets = listOf(AppTarget(version = "9.23.4", versionCode = 405229))
    )

    val COMPATIBILITY_EUROSPORT = Compatibility(
        name = "Eurosport",
        packageName = "com.eurosport",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000, // The adaptive icon's black background.
        signatures = setOf("cabdcdfd15a3395a9cbcd9a073784338383f4260adf2f9b1125a512ca3fb09a1"), // Google Play app signing key
        targets = listOf(AppTarget(version = "8.36.0", versionCode = 114235))
    )

    val COMPATIBILITY_LEQUIPE = Compatibility(
        name = "L'Équipe",
        packageName = "lequipe.fr",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A1E32,
        signatures = setOf("6d9f086b1df6eb441304d1d114c674185c985bc46fafcb045211db6172bd6e59"), // CN=Xavier Debbasch, O=Airweb
        // Experimental until it is checked on an arm64 device (owner decision).
        targets = listOf(AppTarget(version = "10.74.0", versionCode = 1640, isExperimental = true))
    )

    val COMPATIBILITY_TRANSFERMARKT = Compatibility(
        name = "Transfermarkt",
        packageName = "de.transfermarkt.v2",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x001AA3, // The adaptive icon's blue background.
        signatures = setOf("69932f3cc60e277715dd59f601a6ad3455b2850f03cace2131eef8ccb1454f08"), // Google Play app signing key
        targets = listOf(AppTarget(version = "4.4.2", versionCode = 2082))
    )

    val COMPATIBILITY_FIREFOX_FOCUS = Compatibility(
        name = "Firefox Focus",
        packageName = "org.mozilla.focus",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7542E5, // The icon's purple.
        signatures = setOf("6203a473be36d64ee37f87fa500edbc79eab930610ab9b9fa4ca7d5c1f1b4ffc"), // CN=Release Engineering, O=Mozilla Corporation
        targets = listOf(AppTarget(version = "162.0.2", versionCode = 403521649))
    )

    val COMPATIBILITY_FIREFOX = Compatibility(
        name = "Firefox",
        packageName = "org.mozilla.firefox",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF7139, // The icon's orange.
        signatures = setOf("a78b62a5165b4494b2fead9e76a280d22d937fee6251aece599446b2ea319b04"), // O=Mozilla Corporation
        // Only the arm64 versionCode is declared: the x86_64 one was not checked.
        targets = listOf(
            AppTarget(
                version = "162.0.2",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2016202823),
            )
        )
    )

    val COMPATIBILITY_BLEACHER_REPORT = Compatibility(
        name = "Bleacher Report",
        packageName = "com.bleacherreport.android.teamstream",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1A1A1A, // The adaptive icon's background colour.
        signatures = setOf("60baa40540f4950406f327d85761d6e4c533a169d7129e20dfac56fb3124a4f0"), // CN=Sam Parnell, O=Bleacher Report
        targets = listOf(AppTarget(version = "11.16.0.40", versionCode = 55089))
    )

    val COMPATIBILITY_UPNOTE = Compatibility(
        name = "UpNote",
        packageName = "com.getupnote.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2F6FED,
        signatures = setOf("2b546d93493095f7314f6b26d17fb238a8c94d95594a52d76db78e81f73ed196"),
        targets = listOf(AppTarget(version = "9.22.8", versionCode = 360))
    )

    val COMPATIBILITY_STRUCTURED = Compatibility(
        name = "Structured",
        packageName = "io.unorderly.structured",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4D6BFE,
        signatures = setOf("9e808bcb0eed0fb8620403fbf174186a5fe3a7ade002d547a79ce3beea7e36bc"),
        targets = listOf(AppTarget(version = "4.1.3", versionCode = 41046))
    )

    val COMPATIBILITY_BOOKLY = Compatibility(
        name = "Bookly",
        packageName = "com.twodoor.bookly",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D5B,
        signatures = setOf("abe821f2d1f04d226fe1e994f68e13929c2b75745a8c0ed08fffa7bd1a362255"),
        targets = listOf(AppTarget(version = "2.4.7", versionCode = 511))
    )

    val COMPATIBILITY_MINIMALIST = Compatibility(
        name = "Minimalist Launcher",
        packageName = "com.qqlabs.minimalistlauncher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1B1B1B,
        signatures = setOf("30ab0a6a032881270eed4c161fc304d3d5c22f5822dcf4505708f97e6fb6a47a"),
        targets = listOf(AppTarget(version = "2.0.2v243", versionCode = 243))
    )

    val COMPATIBILITY_DROIDCAM = Compatibility(
        name = "DroidCam",
        packageName = "com.dev47apps.obsdroidcam",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F8B4C,
        signatures = setOf("c7190a0fe7b87e46212ae3ddf26dd31435c5aa9558bfeb442f2f64386fff27f3"),
        targets = listOf(AppTarget(version = "10.0", versionCode = 83))
    )

    val COMPATIBILITY_MANGO = Compatibility(
        name = "Mango Launcher",
        packageName = "app.pinya.mango",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A524,
        signatures = setOf("7959db394ab099fd6827d09ecc2ae865b1e5952f0bdf4e273aa37004a668e98d"),
        targets = listOf(AppTarget(version = "1.79", versionCode = 79))
    )

    val COMPATIBILITY_RTENEWS = Compatibility(
        name = "RTÉ News",
        packageName = "ie.rte.news",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0B6E69,
        signatures = setOf("fe9b87e61648c71b5ecc586907a04698334f953c450bfc076c518d50f9112117"),
        targets = listOf(AppTarget(version = "10.0.5", versionCode = 442))
    )

    val COMPATIBILITY_FORZA_FOOTBALL = Compatibility(
        name = "Forza Football",
        packageName = "se.footballaddicts.livescore",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2BC4CC, // The teal of the icon's stripe (its background is white).
        signatures = setOf("57c298f08356061f9028f9b13b641b18a577660a7ff60cf2e7814944effb6c2c"), // O=FootballAddicts
        targets = listOf(AppTarget(version = "7.0.1", versionCode = 733))
    )

    val COMPATIBILITY_ADDMUSIC = Compatibility(
        name = "Add Music",
        packageName = "kgs.com.addmusictovideos",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE94122, // The adaptive icon's background colour (ic_launcher_background).
        signatures = setOf("f84527d66a38d0b79dc2a329d9d351bd28fae6efb58d5862a28d08f5c973f3cd"), // CN=Android, O=Google Inc. (Play app-signing key)
        targets = listOf(AppTarget(version = "9.9", versionCode = 125))
    )

    val COMPATIBILITY_NOTIALARM = Compatibility(
        name = "NotiAlarm",
        packageName = "com.soosu.notialarm",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFAF5FF, // The adaptive icon's background colour (ic_launcher_background).
        signatures = setOf("5848c2237e07f41aa409ca5ff5076f5a46cc74170330aa5b34d51c720ac62df3"), // CN=soosu, OU=soosu studio, O=soosu studio
        targets = listOf(AppTarget(version = "1.3.56", versionCode = 350103263))
    )

    val COMPATIBILITY_EXFILEMANAGER = Compatibility(
        name = "EX File Manager",
        packageName = "com.ace.ex.file.manager",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1F6AFF, // The app's brand blue (its result pages use #1F6AFF).
        signatures = setOf("bb9b5045146677bd3bad51046d95b0deea69befcd29012bb5ef515f034a510ef"), // CN=Android, O=Google Inc. (Play app signing)
        targets = listOf(AppTarget(version = "1.6.2", versionCode = 51))
    )

    val COMPATIBILITY_TASKITO = Compatibility(
        name = "Taskito",
        packageName = "com.fenchtose.reflog",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E7D32, // The green of the icon's background.
        signatures = setOf("5ab419834c1f5279b1ccaf262d75a6db2c2dcd9e8c1dab9bead92a640cf26727"), // CN=Jay Rambhia
        targets = listOf(AppTarget(version = "26.12.3", versionCode = 261203))
    )

    val COMPATIBILITY_TIMETUNE = Compatibility(
        name = "TimeTune",
        packageName = "com.gmail.jmartindev.timetune",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5, // The blue of the icon.
        signatures = setOf("e7d2d2abeead23bb674aaf5524bced66325b5e57d53e5f3b332ed684931f4e87"), // CN=Joaquin Martin
        targets = listOf(AppTarget(version = "5.6.3", versionCode = 584))
    )

    val COMPATIBILITY_BBCNEWS = Compatibility(
        name = "BBC News",
        packageName = "bbc.mobile.news.ww",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xBB1919, // BBC News red.
        signatures = setOf("fd76b3b8df5fe8fd590957eb0f78a996967dd3c8bd87aff41f47e7799d065dc7"), // O=BBC Worldwide Limited
        targets = listOf(AppTarget(version = "2026.12.0", versionCode = 10007115))
    )

    val COMPATIBILITY_DRTV = Compatibility(
        name = "DRTV",
        packageName = "dk.dr.webplayer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFD001E,
        signatures = setOf("0f5de4c316dc42f22ed62dd9b442b19902005e005c169cf146180a03998d3743"), // CN=DR TV, O=DR TV
        targets = listOf(AppTarget(version = "4.40.6", versionCode = 440600))
    )

    val COMPATIBILITY_VIAPLAY = Compatibility(
        name = "Viaplay",
        packageName = "com.viaplay.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE40050, // The icon's pink-to-red gradient (mid-tone).
        signatures = setOf("8b1a306bfad5bc14025c488f6350751657dcb2b6e7eab311778d64c78a82aa2c"), // CN=Niklas BJorkholm, OU=MTG
        targets = listOf(AppTarget(version = "26.50.0", versionCode = 2650000))
    )

    // Same app as COMPATIBILITY_VIAPLAY, only for "Skip ads" (experimental). Update both together.
    val COMPATIBILITY_VIAPLAY_EXPERIMENTAL = Compatibility(
        name = "Viaplay",
        packageName = "com.viaplay.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE40050,
        signatures = setOf("8b1a306bfad5bc14025c488f6350751657dcb2b6e7eab311778d64c78a82aa2c"), // CN=Niklas BJorkholm, OU=MTG
        targets = listOf(AppTarget(version = "26.50.0", versionCode = 2650000, isExperimental = true))
    )

    val COMPATIBILITY_BOLD = Compatibility(
        name = "Bold",
        packageName = "dk.bold",
        // APKS on purpose: the verified file came as .apks from apkcube.com.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x111111,
        signatures = setOf("4a82f8d055489660354920bffe80b57f851093b16e98d51043ca564468b28d3c"), // O=Bold.dk
        targets = listOf(AppTarget(version = "6.5.2", versionCode = 261))
    )

    val COMPATIBILITY_YOUSEE = Compatibility(
        name = "YouSee Play",
        packageName = "yiuo.mobile.tv",
        // APKS: the first verified file came as .apks from apkcube.com.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x00DC00, // The adaptive icon's background colour.
        signatures = setOf("54c2ab666332018c0e5f3870a78a185f84ae1b6ce870d0360bf7786cf9e1b9c2"), // O=YouSee A/S
        targets = listOf(AppTarget(version = "13.13.0 (build 22073)", versionCode = 130130000))
    )

    val COMPATIBILITY_EKSTRABLADET = Compatibility(
        name = "Ekstra Bladet",
        packageName = "dk.ekstrabladet.breakingnews",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // EB red.
        signatures = setOf("7a866b4e501bae03df60687e1c574d041061fc01e40e7e077ac6e85849e580d2"), // CN=Spoiled Milk
        targets = listOf(AppTarget(version = "2026.09.20", versionCode = 90318107))
    )

    val COMPATIBILITY_NORDJYSKE = Compatibility(
        name = "Nordjyske",
        packageName = "dk.nordjyske.reader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE20110, // The launcher foreground's red.
        signatures = setOf("485110a9940f451d9e5e03f82f471e79dbfcfcb0d0bf71e8ddbb31d6a8daea31"), // O=NORDJYSKE Medier A/S
        targets = listOf(AppTarget(version = "8.0.21", versionCode = 2012312511))
    )

    val COMPATIBILITY_JYLLANDSPOSTEN = Compatibility(
        name = "Jyllands Posten",
        packageName = "dk.jyllandsposten.jp",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC8102E, // JP red.
        signatures = setOf("ceca81c9c7ab3bd9327c1a33189d3511910f2e1191a97d8aebcb9c7a71d415d0"), // CN=Rune Lippert, O=Jyllands-Posten
        targets = listOf(AppTarget(version = "2026.11.20", versionCode = 90405314))
    )

    val COMPATIBILITY_POLNEWS = Compatibility(
        name = "Politiken",
        packageName = "dk.pol.news",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // Politiken red.
        signatures = setOf("a197b59666f5df008b5c089e295a75f3851f3376de119e5918522f4fb70d52e9"), // Play app-signing key
        targets = listOf(AppTarget(version = "4.1.6", versionCode = 302))
    )

    val COMPATIBILITY_BERLINGSKE = Compatibility(
        name = "Berlingske",
        packageName = "com.mecom.Berlingske",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x002B5C, // Berlingske blue.
        signatures = setOf("80d91716e88298892a4d34076ae3562ac9e2212e08048d09dbfeca2c26a6ed92"), // O=Berlingske Media AS
        targets = listOf(AppTarget(version = "4.5.8", versionCode = 117085))
    )

    val COMPATIBILITY_BT = Compatibility(
        name = "B.T.",
        packageName = "com.mecom.bt",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE30613, // B.T. red.
        signatures = setOf("80d91716e88298892a4d34076ae3562ac9e2212e08048d09dbfeca2c26a6ed92"), // O=Berlingske Media AS
        targets = listOf(AppTarget(version = "4.5.8", versionCode = 117085))
    )

    val COMPATIBILITY_FYENS = Compatibility(
        name = "Fyens Stiftstidende",
        packageName = "dk.fyensstifts.areader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // Fyens red.
        signatures = setOf("d2a6e4587a311a6f83d6531fed0e6e4616c4b1e345859f84b9a41bd99e94d518"), // Play app-signing key
        targets = listOf(AppTarget(version = "15.32", versionCode = 2012312710))
    )

    val COMPATIBILITY_STIFTEN = Compatibility(
        name = "Århus Stiftstidende",
        packageName = "dk.aasmain.areader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00539B, // Stiften blue.
        signatures = setOf("c0fc4e51454de69c159dd0e58693cee896ead3fcda6d588b2178d936ce4ef459"), // Play app-signing key
        targets = listOf(AppTarget(version = "15.32", versionCode = 2012312710))
    )

    val COMPATIBILITY_JYDSKEVESTKYSTEN = Compatibility(
        name = "JydskeVestkysten",
        packageName = "dk.jydskevestkystenmain.areader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // JV red.
        signatures = setOf("0502eeeedc11af996b8beed4a4aae0bb9f0ab43b7327b4d59425add358b1e23c"), // Play app-signing key
        targets = listOf(AppTarget(version = "15.32", versionCode = 2012312710))
    )

    val COMPATIBILITY_TV2NYHEDER = Compatibility(
        name = "TV 2 Nyheder",
        packageName = "dk.tv2.nyhedscenter",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // TV 2 red.
        signatures = setOf("ed472cfc59a2e354adafd9198e72ab1ada44ce088d77c5d0b58fbe8c233ee819"), // O=TV 2
        targets = listOf(AppTarget(version = "2026.12.1-10191:RELEASE", versionCode = 10191))
    )

    val COMPATIBILITY_TV2PLAY = Compatibility(
        name = "TV 2 Play",
        packageName = "dk.tv2.tv2play",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // TV 2 red.
        signatures = setOf("ed472cfc59a2e354adafd9198e72ab1ada44ce088d77c5d0b58fbe8c233ee819"), // O=TV 2
        targets = listOf(AppTarget(version = "2026.12-1", versionCode = 90854))
    )

    val COMPATIBILITY_BLOCKBUSTER = Compatibility(
        name = "Blockbuster",
        packageName = "dk.tdc.blockbuster.nordic",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0057B8, // Blockbuster blue.
        signatures = setOf("a0b7ba546cc4a358aaf11d1055523c98d90b2e09d326c620864e8f34e25ae4e7"), // O=Visualized
        targets = listOf(AppTarget(version = "7.1.29", versionCode = 639954290))
    )

    val COMPATIBILITY_NORDISKFILMPLUS = Compatibility(
        name = "Nordisk Film+",
        packageName = "com.nordiskfilmplus.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0B1F3A, // Nordisk Film+ navy.
        signatures = setOf("cc9acc7c3e4532a5a231d831d820517a7b89e70c4875f86199e5b971167f8c0e"), // Play app-signing key
        targets = listOf(AppTarget(version = "1.5.4", versionCode = 1050401))
    )

    val COMPATIBILITY_ALLENTE = Compatibility(
        name = "Allente",
        packageName = "com.canaldigital.go",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0096D6, // Allente blue.
        signatures = setOf("2497860f6d690d0178f76d9ee637c9ae7a38e03c7dd790fd8645850c74d0d39d"), // O=Canal Digital AS
        targets = listOf(AppTarget(version = "6.3.0.0", versionCode = 1000006076))
    )

    val COMPATIBILITY_GPSMAPCAMERA = Compatibility(
        name = "GPS Map Camera Editor",
        packageName = "com.gkfriend.gpsmapcameraeditor",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3FA9E0,
        signatures = setOf("ad0e198835238d37a5519b4cc50173c2a28a556b8806c3ab963fcbd516238d37"),
        targets = listOf(AppTarget(version = "1.0.35", versionCode = 93))
    )

    val COMPATIBILITY_SAMSUNG_KEYBOARD = Compatibility(
        name = "Samsung Keyboard",
        packageName = "com.samsung.android.honeyboard",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3E91FF,
        signatures = setOf("34df0e7a9f1cf1892e45c056b4973cd81ccf148a4050d11aea4ac5a65f900a42"), // CN=Samsung Cert, O=Samsung Corporation
        targets = listOf(AppTarget(version = "5.9.50.48", versionCode = 595048400))
    )

    val COMPATIBILITY_CCLEANER = Compatibility(
        name = "CCleaner",
        packageName = "com.piriform.ccleaner",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D32,
        signatures = setOf("a6b7f6a15459bd7570c1dcfcd74fee577b113ea7b1610169c01de0aa3a6a814a"),
        targets = listOf(AppTarget(version = "26.16.1", versionCode = 800011534))
    )

    val COMPATIBILITY_ACTIONLAUNCHER = Compatibility(
        name = "Action Launcher",
        packageName = "com.actionlauncher.playstore",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009688,
        signatures = setOf("5f8dbfbee8b6372d3a515ab6f748fa894325ea40568ed6036a55f77cbcab41a2"),
        targets = listOf(AppTarget(version = "53.0", versionCode = 53000001))
    )

    val COMPATIBILITY_FXEXPLORER = Compatibility(
        name = "FX File Explorer",
        packageName = "nextapp.fx",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E7D32,
        signatures = setOf("02f79730223f454ccd108414ec063618b762a4768aedfb64462d8416f417c677"), // O=NextApp, Inc.
        targets = listOf(AppTarget(version = "9.1.0.8", versionCode = 9108))
    )

    val COMPATIBILITY_LISTONIC = Compatibility(
        name = "Listonic",
        packageName = "com.l",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE8472C,
        signatures = setOf("a466547928e013613e4d99bb06743c45a45bc4dfdeb51aee8974e9d99a859d9b"), // CN=Listonic
        targets = listOf(AppTarget(version = "9.27.1", versionCode = 240092701))
    )

    val COMPATIBILITY_MY_TALKING_TOM = Compatibility(
        name = "My Talking Tom",
        packageName = "com.outfit7.mytalkingtomfree",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A623,
        signatures = setOf("64d775b87675e4fcb9e6466efa2e38d6fe1c9dc75d74967880c48763c89f83d3"), // CN=Marko Stamcar, O=Outfit7 Ltd.
        targets = listOf(AppTarget(version = "26.6.2.9859", versionCode = 202606022))
    )

    val COMPATIBILITY_MY_TALKING_TOM_2 = Compatibility(
        name = "My Talking Tom 2",
        packageName = "com.outfit7.mytalkingtom2",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A623,
        signatures = setOf("45307b7ee00c3bd28f9c30b01a5bb446ba569bd3993831db8c053edb2227e7ce"), // O=Outfit7 Limited
        targets = listOf(AppTarget(version = "26.6.10.31141", versionCode = 202606100))
    )

    val COMPATIBILITY_ADGUARD = Compatibility(
        name = "AdGuard",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x68BC71, // AdGuard green
        signatures = setOf("bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"),
        targets = listOf(AppTarget(version = "4.16.3", versionCode = 42423001)),
        formFactor = FormFactor.MOBILE,
    )

    // The Android TV build: same package and signer as COMPATIBILITY_ADGUARD, own versionCode.
    val COMPATIBILITY_ADGUARD_TV = Compatibility(
        name = "AdGuard (Android TV)",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x68BC71, // AdGuard green
        signatures = setOf("bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"),
        targets = listOf(AppTarget(version = "4.16.3", versionCode = 42423002)),
        formFactor = FormFactor.TV,
    )

    val COMPATIBILITY_CAMSCANNER = Compatibility(
        name = "CamScanner",
        packageName = "com.intsig.camscanner",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x19BCAA, // CamScanner teal
        signatures = setOf("7fb4c4f789b7258fc63d300a8e94f393a6a8ec2f29d86dd0cafd1f36347ea23f"),
        targets = listOf(AppTarget(version = "7.31.5.2612090000", versionCode = 73151))
    )

    val COMPATIBILITY_WINK = Compatibility(
        name = "Wink",
        packageName = "com.meitu.wink",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF48FB1, // Meitu pink
        signatures = setOf("5fff7312661f889266713284367684b0356f63ef52a7ed00200dbad5c6244652"),
        targets = listOf(AppTarget(version = "3.24.5", versionCode = 32405))
    )

    val COMPATIBILITY_FELICITY = Compatibility(
        name = "Felicity",
        packageName = "app.simple.felicity",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7E57C2,
        signatures = setOf("fc63484813eb054135d0c1f45fc42a8b181a438ad6da1aea1e90990cc4159fdd"),
        targets = listOf(AppTarget(version = "0.0.38_alpha-play", versionCode = 38))
    )

    val COMPATIBILITY_LEMUR_BROWSER = Compatibility(
        name = "Lemur Browser",
        packageName = "com.lemurbrowser.exts",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF0C050, // The lemur's amber (on a white background).
        signatures = setOf("eb1e57d8d918e7a0b80cc57780b08e560d3e26e18e375910c2110fe2502b404a"),
        targets = listOf(AppTarget(version = "2.7.6.049", versionCode = 276049))
    )

    val COMPATIBILITY_EYECON = Compatibility(
        name = "Eyecon",
        packageName = "com.eyecon.global",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2196F3, // blue
        signatures = setOf("5e96ba4651af6183093d85ee5a9bbb4547446c40ff92f4be63fad1b21eb40778"), // CN=Yuval Samson, O=Eyecon Global Ltd
        targets = listOf(AppTarget(version = "4.2026.12.24.1446", versionCode = 820))
    )

    val COMPATIBILITY_YARAKIDS = Compatibility(
        name = "Yara Kids",
        packageName = "com.yarakids.game_learning_kids",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF9800, // orange
        signatures = setOf("ee24c6d923bf841b6dd480a8ee82cf006ddae6ca9c259fca6ef8de6803e0ed2d"), // CN=Android, O=Google Inc. (Play app-signing key, first-use pinned)
        targets = listOf(AppTarget(version = "47", versionCode = 47))
    )

    val COMPATIBILITY_MP3TAGGER = Compatibility(
        name = "Automatic Tag Editor",
        packageName = "com.fillobotto.mp3tagger",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE91E63, // pink
        signatures = setOf("538fbf04f304c4a9a6dc48638bcab88620e445c3be2b1d671bb3228fb04ff6d8"), // O=fillobotto
        targets = listOf(AppTarget(version = "2.4.8", versionCode = 810))
    )

    val COMPATIBILITY_FLATEQUALIZER = Compatibility(
        name = "Flat Equalizer",
        packageName = "com.jazibkhan.equalizer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3F51B5, // indigo
        signatures = setOf("ff7a74e94b17df3d02c69e1abfe0893fc1bc8f10f7fcbde8ca1594e41b8e8956"), // Play app signing, CN=Android
        targets = listOf(AppTarget(version = "6.3.5.8", versionCode = 355))
    )

    val COMPATIBILITY_WENOTE = Compatibility(
        name = "WeNote",
        packageName = "com.yocto.wenote",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107, // amber
        signatures = setOf("e39838040fdf12b12adea86a14feea20691716a178d19caa7382afb6c0e97d64"), // CN=Android, O=Google Inc. (Play app-signing key)
        targets = listOf(AppTarget(version = "6.95", versionCode = 695))
    )

    val COMPATIBILITY_LWPPLUS = Compatibility(
        name = "LWP+",
        packageName = "com.lb.lwp_plus",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3F51B5,
        signatures = setOf("daee083fa21a4e1d0dadcd3ef0e23d7bc155285aff34272594863fa6dcd3b592"), // Play app signing, CN=Android
        targets = listOf(AppTarget(version = "3.83", versionCode = 283))
    )
}
