package app.rimixyz.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    private const val XRECORDER_CERT_SHA256 =
        "11D5525D76147B28FC6D974ABC56710576CF14A7CE78CF8E75FD8A67E312CEC0"

    val COMPATIBILITY_17TRACK = Compatibility(
        name = "17TRACK",
        packageName = "yqtrack.app",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1878F3,
        targets = listOf(
            // Analyzed APKS: SHA-256 ed1cafb92155ebb5a62601add5605e6b25e1ae09d8d33c0db6af7938707f6a7f.
            // base.apk:      ee689e63c4d471638940df10c32ead6b4f8500a8f07f2b27d03eed54b598b7c6.
            AppTarget(version = "3.1.6988", versionCode = 10488)
        )
    )

    val COMPATIBILITY_AUTOCLICKER = Compatibility(
        name = "Auto Clicker",
        packageName = "com.truedevelopersstudio.automatictap.autoclicker",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2962FF,
        signatures = setOf(
            // SHA-256 do certificado lido de META-INF/GOOGPLAY.RSA com keytool -printcert.
            "3978336c89d5429f50a756f68582160b0dc0332aa82f7056faa52bfc4fed35a2"
        ),
        targets = listOf(
            // APK analisado: SHA-256 2A48AF68982BFF95588B740AAED2DE2994DD1A26A419CD66DB929B13CEBB3975.
            AppTarget(version = "2.3.0", versionCode = 93)
        )
    )

    val COMPATIBILITY_AUTOCLICKER_FOR_GAMES = Compatibility(
        name = "Auto Clicker (for Games)",
        packageName = "autoclicker.clicker.autoclickerapp.autoclickerforgames",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xEF6C00,
        signatures = setOf(
            // SHA-256 do certificado v3 do base.apk analisado (CN=Android do bundle
            // APKCubed, com Source Stamp; builds de loja podem divergir).
            "fa3a2c75b2a9abeb8c5acdd1bb83812fa566315792a132105311085937359b41"
        ),
        targets = listOf(
            // APKS analisado: SHA-256 57D8EC171F5208CCF7F5E4CA4F86C0AE20FD0C55D9CACD9DA462EB9DBC873D21.
            // base.apk:          2D6D004FC1FB09D8A625CC864A768F94C0A461D32A2D0A7671CA48B522F6005E.
            AppTarget(version = "1.4.9", versionCode = 54, minSdk = 29)
        )
    )

    val COMPATIBILITY_CLEANX = Compatibility(
        name = "CleanX",
        packageName = "com.xstudios.cleanx",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x00897B,
        signatures = setOf(
            // SHA-256 do certificado v3 do base.apk analisado (Play App Signing;
            // o Source Stamp 3257d599... fica à parte, como nos demais alvos).
            "06574eabea542aeaabb5c26ed2c0a9a5bb142146349dc4948eb5dda8f438eb1d"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 c51571ef74da203da7fc485afa48dc07d55ee812eb40c3349066c9135a5e617e.
            // base.apk:          80d3de828e682e84d69a803c8e86c562dd4f4fda45dc137f9cec188e43fd9afa.
            AppTarget(version = "1.0.10", versionCode = 37, minSdk = 32)
        )
    )

    val COMPATIBILITY_DAYLIO = Compatibility(
        name = "Daylio",
        packageName = "net.daylio",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x26A69A,
        signatures = setOf(
            // SHA-256 do certificado do signer (v2/v3) do base.apk analisado;
            // o Source Stamp 3257d599... fica à parte, como nos demais alvos.
            "6afb7e4100413a77e13b6a1e4f8ac1f9e3421862b3678fb9abe6aa531e859a9d"
        ),
        targets = listOf(
            // APKS analisado: SHA-256 6a1ad151952480b93cb2121828fb9e2d66aea6714bf50aec6319612f39df33b7.
            // base.apk:          3ee5911cd7153ad4fe33da609cc501bb313b1e2f3d64828f201fa4c6c0d5b5dc.
            AppTarget(version = "1.72.0", versionCode = 291)
        )
    )

    val COMPATIBILITY_EASY_VOICE_RECORDER = Compatibility(
        name = "Easy Voice Recorder",
        packageName = "com.coffeebeanventures.easyvoicerecorder",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5722,
        signatures = setOf(
            // SHA-256 do certificado do signer do base.apk analisado (apksigner
            // --print-certs; o Source Stamp 3257d599... fica à parte).
            "30f59bae6b6855f781c1fe1cdfeea5665d5389255ff4679377c2f3259dbb192b"
        ),
        targets = listOf(
            // APKM analisado: SHA-256 0E449769F09A92668C2185EC9DDFD95B0F2B80700E1C7498581648F7CB99A8D0.
            // base.apk:          3D5D7D2D3DDE0F818E30AD2D1610FC245391DD972A70DE66CCC7BA86FEF0AB52.
            AppTarget(version = "3.1.0", versionCode = 363100301, minSdk = 30)
        )
    )

    val COMPATIBILITY_HABITNOW = Compatibility(
        name = "HabitNow",
        packageName = "com.habitnow",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4A90E2,
        signatures = setOf(
            // SHA-256 do certificado do base.apk analisado (v2/v3 + Source Stamp).
            "9ef69083e4d204e7efd51a1f8146fad98680979144e699cafb37a8d246fd5375"
        ),
        targets = listOf(
            // APKS analisado: SHA-256 0FD4E0BC0E6A00331FEE7AE1DAC188A46F07935EE46CEB9A2F7CD43E6B57DE6E.
            AppTarget(version = "2.5.5", versionCode = 229)
        )
    )

    val COMPATIBILITY_LIBRA = Compatibility(
        name = "Libra Weight Manager",
        packageName = "net.cachapa.libra",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2196F3,
        signatures = setOf(
            // SHA-256 do certificado v2/v3 do base.apk analisado (Source Stamp 3257d599... à parte).
            "2546053cee9013e04b2cd650d53e60dc757f0b48cd190ea47783da169cc05935"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 FFD65D77227A545B879DD93F05A1294F5ECD96443F3F409EE3931255A2802CFA.
            // base.apk: 0ACD47D2C877BC6CB71F1CC6590DC28E70426C6DF2DB32EEEAAFB213F1519672.
            AppTarget(version = "4.9.17", versionCode = 1064, minSdk = 28)
        )
    )

    val COMPATIBILITY_LOLLIPOP_SCREEN_RECORDER = Compatibility(
        name = "Lollipop Screen Recorder",
        packageName = "com.blogspot.byterevapps.lollipopscreenrecorder",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00BCD4,
        signatures = setOf(
            // SHA-256 do certificado do signer (v1/v2) do APK analisado, lido com keytool -printcert (CN=Byte Rev).
            "9d20994e0cb3ee32a1a39ea4e3e59dce3b7c064975d2084c7a77f4077588c5b5"
        ),
        targets = listOf(
            // APK analisado: SHA-256 20B935419FB91E347FE50FDDF5A576EFDDF9CBF5ADA2DDEB750756AC727F5112.
            AppTarget(version = "4.22.1", versionCode = 185)
        )
    )

    val COMPATIBILITY_MYTHERAPY = Compatibility(
        name = "MyTherapy",
        packageName = "eu.smartpatient.mytherapy",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0F9D58,
        signatures = setOf(
            // SHA-256 do certificado do base.apk analisado (v2/v3, Source Stamp à parte).
            "3099a23a0569e918f79d43bc144622c245e18e8928f997a9a8c883c9348ed5f7"
        ),
        targets = listOf(
            // APKS analisado: SHA-256 0a0958266aa671454e32ab5cec6fc3bb80a0eb002634a096b8c9d525ff7ff302.
            AppTarget(version = "4.18.3", versionCode = 4018003)
        )
    )

    val COMPATIBILITY_NEWSTARSOCCER = Compatibility(
        name = "New Star Soccer",
        packageName = "com.newstargames.newstarsoccer",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1B5E20,
        signatures = setOf(
            // SHA-256 do certificado do base.apk analisado (v1/v2/v3 e Source Stamp).
            "bec73a9ac3f4e7da49ab4f5ecc56fe3162011fe87d6eba0eb6454bd167dd8086"
        ),
        targets = listOf(
            // APKM analisado: SHA-256 271972df9296ea2e10d810f3250be54fe50c423ee6780fc75224196a3e0d1778.
            AppTarget(version = "4.35", versionCode = 143)
        )
    )

    val COMPATIBILITY_NOTISAVE = Compatibility(
        name = "Notisave",
        packageName = "com.tenqube.notisave",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x455A64,
        signatures = setOf(
            // SHA-256 do signer principal confirmada com apksigner --print-certs no base.apk.
            // O Source Stamp (3257d599...) é mantido à parte, como nos demais alvos.
            "792e6242acdb39da3f798e1d841bfb5ad4dfd2eeca17665f3480e402d115c997"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 DC10DD2CBB23379C25DFE532209F7A5E3F40A9172AC773221C535539F55DD541.
            // base.apk: AD585A8DC99B42D6CAD3C4F1F6A9BACA8CEBC8CBC1ACD44E517400F38A338C10.
            AppTarget(version = "274.1.3.2", versionCode = 316)
        )
    )

    val COMPATIBILITY_PERIODCALENDAR = Compatibility(
        name = "Period Calendar",
        packageName = "com.popularapp.periodcalendar",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE91E63,
        signatures = setOf(
            // SHA-256 of the v2/v3 signing certificate from the analyzed APK (Source Stamp excluded).
            "65e23127f684f86d247f4eef72e2f782383d876153a8e5056f219b44db4a52d2"
        ),
        targets = listOf(
            // Analyzed APK: SHA-256 f19dbe7097107267a49dc61a842258abfcb040badfd1e083b3a27f371095a8dd.
            AppTarget(version = "1.80.371", versionCode = 371, minSdk = 32)
        )
    )

    val COMPATIBILITY_POCOLAUNCHER = Compatibility(
        name = "POCO Launcher",
        packageName = "com.mi.android.globallauncher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFD400,
        signatures = setOf(
            // SHA-256 do certificado do APK analisado (v1/v2/v3 Xiaomi).
            "c9009d01ebf9f5d0302bc71b2fe9aa9a47a432bba17308a3111b75d7b2149025"
        ),
        targets = listOf(
            // APK analisado: SHA-256 6b7404669c2f5005d3a3e9e12a42fe9be5c92566730f7d7f94469d0fa87b5ace.
            AppTarget(
                version = "RELEASE-7.50.06.2599-10091027",
                versionCode = 750062599,
                minSdk = 34,
            )
        )
    )

    val COMPATIBILITY_READEST = Compatibility(
        name = "Readest",
        packageName = "com.bilingify.readest",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x37474F,
        signatures = setOf(
            // SHA-256 do certificado v2/v3 do base.apk analisado (distribuição Play,
            // CN=Android com Source Stamp; o stamp 3257d599... fica à parte).
            "e0e76055808d3adea0d1cf7c208540a3dd4be64d175c0fde26577d9c5b295f51"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 DB22541C0F6F17D56B5F611BC20A991E11D644B73D536A95952CDD1DC922FA93.
            // base.apk:          D8ABCBC6D177C224C88879036E639A347B22C670289F2418B7CC7CE1ADDA0EF6.
            AppTarget(version = "0.12.26", versionCode = 12027, minSdk = 26)
        )
    )

    val COMPATIBILITY_RECOVER_DELETED_MESSAGES = Compatibility(
        name = "Recover Deleted Messages",
        packageName = "recover.deleted.messages.business.messagerecovery",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x8E24AA,
        signatures = setOf(
            // SHA-256 do certificado v2/v3 do base.apk analisado (CN=Android do bundle
            // APKCubed, com Source Stamp; builds de loja podem divergir).
            "0eeb6ad625718cdd69e1f65a1a74ac0bc84e409c106729551f4257240bc6da1e"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 F636E2B4479C241D0F9DAE9B08506975012F3341591D865FC02C7F46865270EC.
            // base.apk:          80FD14942727E1C4B9D6CC813714C4576CC77CEC3895B501CF36AB3B20D27C7B.
            AppTarget(version = "1.0.30", versionCode = 30, minSdk = 24)
        )
    )

    val COMPATIBILITY_RETRO_BOWL = Compatibility(
        name = "Retro Bowl",
        packageName = "com.newstargames.retrobowl",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0D47A1,
        signatures = setOf(
            // SHA-256 do certificado declarado do base.apk analisado (v1/v2/v3,
            // lido via REA inspect_apk_signature; builds de loja podem divergir).
            "d335f9b71fe66c859360bf89220bb1a89d88b54da0aa822e57d42947dca7b1a8"
        ),
        targets = listOf(
            // XAPK analisado: base.apk 3a38df8ee6e1e34cc0dc0d3174321a1c47cabf7b1044fafe4b4def54ea7ae42d.
            AppTarget(version = "1.6.54", versionCode = 1006054)
        )
    )

    val COMPATIBILITY_SLEEPCYCLE = Compatibility(
        name = "Sleep Cycle",
        packageName = "com.northcube.sleepcycle",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x311B92,
        signatures = setOf(
            // SHA-256 of the v2/v3 signing certificate from the analyzed base.apk (Source Stamp excluded).
            "f9e746cd9d4be57e23663e9826baff5a4775e80257980a3f986eb1eb4eec9970"
        ),
        targets = listOf(
            // Analyzed APKS: SHA-256 63087664a2a578f5677bd0132d1bd1fd3e6a6e2464eb6cf1ec1ce0b65418a47e.
            // base.apk:      5b0172fd7a5af692b7f0c87bbf8b7722a7763894c58fa4f8689427c7cd31faa8.
            AppTarget(version = "4.26.48", versionCode = 10461, minSdk = 29)
        )
    )

    val COMPATIBILITY_THECATAPULT = Compatibility(
        name = "The Catapult",
        packageName = "com.byv.TheCatapult",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x795548,
        signatures = setOf(
            // SHA-256 do certificado do signer (v2/v3) do base.apk analisado
            // (REA inspect_apk_signature; Source Stamp 3257d599... à parte).
            "5130f154bcbdff870b0815e7e2cd08555c8131906f7bd0e9c9e6400fa690e4d4"
        ),
        targets = listOf(
            // APKS analisado: SHA-256 FDF05645D38FCF0F02348256ED50957FBC76320F77E5061474341FBFC6E855AC.
            // base.apk:          D4AF79CA118CB973BEBBB9519C33E483E85549845530FD0E647E1352210902C3.
            AppTarget(version = "1.4.1", versionCode = 41, minSdk = 24)
        )
    )

    val COMPATIBILITY_THECATAPULT2 = Compatibility(
        name = "The Catapult 2",
        packageName = "com.byv.TheCatapult2",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6D4C41,
        signatures = setOf(
            // SHA-256 of the v2/v3 signing certificate from the analyzed base.apk (Source Stamp excluded).
            "19df75299a935db7e0a17c255d20511a7e2bc493e0006d5e55fda4a28678ad78"
        ),
        targets = listOf(
            // Analyzed APKS: SHA-256 635060EEC5D6FB3F92ADA06B3275DD47647F45DF84FD7B998314D091A40A4A9B.
            // base.apk:      81367F4660215A6D3CB49470F80896B0700DAE12DC76D1B72870E699C2F21537.
            AppTarget(version = "8.3.7", versionCode = 247, minSdk = 24)
        )
    )

    val COMPATIBILITY_THEDAYBEFORE = Compatibility(
        name = "The Day Before",
        packageName = "com.aboutjsp.thedaybefore",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x5C6BC0,
        signatures = setOf(
            // SHA-256 do certificado do signer (v2/v3) do base.apk analisado
            // (puxado via ADB de instalação da Play Store); o Source Stamp
            // 3257d599... fica à parte, como nos demais alvos.
            "37a19c4234b4f2d04dcd9c06ea575ae57fdd7957d8f616e6260264c1cffa1882"
        ),
        targets = listOf(
            // base.apk analisado: SHA-256 8bc59af6890f8af83b6a157f461f6770003bb803b833e5ebef43f460c0628768.
            // versionName literal do manifest: "v5.3.0".
            AppTarget(version = "v5.3.0", versionCode = 1088)
        )
    )

    val COMPATIBILITY_THEDAYCOUPLE = Compatibility(
        name = "The Couple (Days in Love)",
        packageName = "com.ibillstudio.thedaycouple",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFC70AC,
        signatures = setOf(
            // SHA-256 do certificado do signer (v2/v3) do base.apk analisado
            // (bundle APKMirror v4.0.11); o Source Stamp 3257d599... fica à parte,
            // como nos demais alvos. Mesmo certificado de COMPATIBILITY_THEDAYBEFORE.
            "37a19c4234b4f2d04dcd9c06ea575ae57fdd7957d8f616e6260264c1cffa1882"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 2116EC6902D6A77DA74A4150E525D7017298E4DF26C26F3334664B504544FE01.
            // base.apk:          CDC5F5A7347644174D6CA6E5B01425D627129A19C57BA8B83A3B33D44ECDAA83.
            // versionName literal do manifest: "v4.0.11".
            AppTarget(version = "v4.0.11", versionCode = 640, minSdk = 29)
        )
    )

    val COMPATIBILITY_THENOTCH = Compatibility(
        name = "TheNotch",
        packageName = "com.dattatech.thenotch",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x37474F,
        targets = listOf(
            // Analyzed APKS: SHA-256 e055b4b3e9c0147fe3f1733f44cc1ce811bf57cab9c1267b2d9aaabeeb3ea18e.
            // base.apk:      4ec37a20d9ec50a701de7fe49a2d779724c986d0cbc468179aa07478838a42a4.
            AppTarget(version = "0.1.52", versionCode = 56, minSdk = 32)
        )
    )

    val COMPATIBILITY_ACTION_NOTCH = Compatibility(
        name = "Action Notch",
        packageName = "com.androxus.touchthenotch",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x37474F,
        targets = listOf(
            // Analyzed APKS: SHA-256 fdf964f0b40c2273f1bc1640c8c7ab43993782ea12cd5980f6e79395baefc421.
            // base.apk:      2800fc4a7184ac2e64cabaa3b059a772a423b57de6e6d28769e615fb828318.
            AppTarget(version = "1.7.3", versionCode = 73, minSdk = 29)
        )
    )

    val COMPATIBILITY_AMPEREFLOW = Compatibility(
        name = "AmpereFlow",
        packageName = "com.androxus.batterymeter",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x43A047,
        targets = listOf(
            // Analyzed APKS: SHA-256 35DA82105F697CA872B26EB3223AFDADF36FDC321BF367F05173BF1E1818937B.
            // base.apk:      35FEFC617FEF92EF8E7F66B63BE02DC9A80F90602B3CD769B8296690DB43A359.
            AppTarget(version = "2.3.4", versionCode = 134, minSdk = 29)
        )
    )

    val COMPATIBILITY_TDM = Compatibility(
        name = "TDM",
        packageName = "com.tdm.manager",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFB8C00,
        signatures = setOf(
            // SHA-256 do signer do base.apk analisado (v1/v2/v3, mesmo certificado).
            "d0576253f7a9f0e5b4c1d1c40a75eb7d3794aafc2dfe0bb49f0ae9917b38a94e"
        ),
        targets = listOf(
            // Bundle APKS analisado: SHA-256 EF5F8B81E71B90BF4169184F65E9A4BE9732E74CB0C0203C1A4CBE75C1F108B6.
            // base.apk:            SHA-256 EEAC071A5E29B82A130EE6ABD597CC78824725375102C5EC6DE3425122C57A91.
            AppTarget(version = "2.2.4", versionCode = 61, minSdk = 21)
        )
    )

    val COMPATIBILITY_VIDEODOWNLOADER = Compatibility(
        name = "Video Downloader",
        packageName = "video.downloader.videodownloader.tube",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4CAF50,
        signatures = setOf(
            // SHA-256 do signer principal do base.apk analisado (v2/v3 + Source Stamp à parte).
            "3d02743113dfa5cf13634dd9cc0494dfe5fa140ffd07265f8bbb831d1f6cc999"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 6E40EFF01BBFB2D00012C7291DF53FD4C314D56993F2A50D2C9C16DE54B8AE6D.
            // base.apk:          56BCC224730D845411989F8EB784AFBF0B6808E7A2BE5E0360CD2952825302C4.
            AppTarget(version = "1.49.0", versionCode = 336, minSdk = 24)
        )
    )

    val COMPATIBILITY_WRESTLINGREVOLUTION = Compatibility(
        name = "Wrestling Revolution",
        packageName = "air.WRCareer",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xD32F2F,
        targets = listOf(
            // Version analyzed and confirmed by reverse engineering of the APK.
            AppTarget(version = "2.150.64")
        )
    )

    val COMPATIBILITY_XRECORDER = Compatibility(
        name = "XRecorder",
        packageName = "videoeditor.videorecorder.screenrecorder",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2962FF,
        signatures = setOf(XRECORDER_CERT_SHA256),
        targets = listOf(
            // Bundle analisado: SHA-256 abc9e0c7166a3d106e918b5884de717b614ad81508ace6bee67e48b7616c2137.
            // base.apk:          SHA-256 bbbefb52804ba7a16d8c5508ef5b99dc2130cfd899f374867eed8ff5e3eef1b7.
            // Gravacao e estado Pro testados em aparelho real.
            AppTarget(version = "2.5.6.1", versionCode = 2561002)
        )
    )

    /**
     * Compatibilidade separada apenas para Disable receipt upload, o único patch
     * ainda não testado em execução e marcado como experimental.
     */
    val COMPATIBILITY_XRECORDER_EXPERIMENTAL = Compatibility(
        name = "XRecorder",
        packageName = "videoeditor.videorecorder.screenrecorder",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2962FF,
        signatures = setOf(XRECORDER_CERT_SHA256),
        targets = listOf(
            AppTarget(version = "2.5.6.1", versionCode = 2561002, isExperimental = true)
        )
    )

    val COMPATIBILITY_YOURLIFE = Compatibility(
        name = "YourLife Simulator",
        packageName = "com.holandastudios.yourlife",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x9C27B0,
        signatures = setOf(
            // SHA-256 do certificado v3 do base.apk analisado (Play App Signing;
            // o Source Stamp fica de fora, como nos demais alvos APKS).
            "1bf2cf2ccbdfe7454c27a408d7ca0e26947b403751d6ccc4dfa2ada210b5ef83"
        ),
        targets = listOf(
            // Bundle analisado: SHA-256 8D20DA2CB09A9BF5318F733A4011597ACC06326C52A4F469017FE22CDC249071.
            // base.apk:          8f943f2b06fc0ac8a78c56680ab46e86ed1c6abc101cb2fd4a95ea930eb0ec92.
            AppTarget(version = "1.1.3", versionCode = 30, minSdk = 23)
        )
    )
}