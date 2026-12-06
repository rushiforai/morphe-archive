package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_EXAMPLE = Compatibility(
        name = "XYZ app", // App name as it appears in the Android launcher.
        packageName = "com.example.app",
        apkFileType = ApkFileType.APK, // Preferred or recommended file type.
        appIconColor = 0xFF0045, // Icon color in Morphe Manager. Usually the same color as the icon background.
        targets = listOf(
            // "version = null" means the patch works with the latest app target
            // and is expected to work with all future app targets.
            //
            // It is highly recommended to always include the exact app version developed
            // your patches for or the last version you have confirmed as 100% working.
            //
            // It is highly preferred to use app versions that are
            // available on apkmirror.com or uptodown.com, as Morphe web-search will
            // redirect users to these sites. If an app version is not available
            // on ApkMirror or UpToDown, then the user will be sent to Google search.
            AppTarget(
                version = "2.0.0"
            ),
            AppTarget(
                version = "1.0.2"
            )
        )
    )

    val COMPATIBILITY_EXAMPLE_2 = Compatibility(
        name = "XYZ app",
        packageName = "com.example.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00FF45, // Icon color in Morphe Manager. Usually the same color as the icon background.
        targets = listOf(
            // 'any' version supported experimentally.
            AppTarget(
                version = null,
                isExperimental = true
            ),
            // App version confirmed 100% working.
            AppTarget(
                version = "1.0.2"
            )
        )
    )

    // Version code restriction.
    // Required for certain apps that can have multiple architecture releases with the same
    // version name (1.0.1) but different version codes (584009457).
    val COMPATIBILITY_EXAMPLE_3 = Compatibility(
        name = "XYZ app",
        packageName = "com.example.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00FF45,
        targets = listOf(
            AppTarget(
                version = "1.0.5",
                // Required version code. If the user tries to patch a different version code
                // then Manager will warn they have the wrong original apk/apkm.
                //
                // This declaration is only required when multiple architecture releases have the
                // same version code but only 1 specific version code works or has been well tested.
                // If there is only 1 release for each architecture file type, then it's best
                // not to declare this.

                versionCode = 584009457,
            )
        )
    )

    val STICKER_MAKER_COMPATIBILITY = Compatibility(
        name = "Sticker Maker",
        packageName = "com.marsvard.stickermakerforwhatsapp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4CAF50, // A nice green color
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "1.0.10-5",
                versionCode = 1001005,

            )
        )
    )

    val MALAYALAM_KEYBOARD_COMPATIBILITY = Compatibility(
        name = "Manglish Keyboard",
        packageName = "com.clusterdev.malayalamkeyboard",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x212121,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "17.7.1",
            )
        )
    )

    val CANDYLINK_VPN_COMPATIBILITY = Compatibility(
        name = "CandyLink VPN",
        packageName = "com.candylink.openvpn",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "4.0.2",
            ),
            AppTarget(
                version = "4.0.1",
            )
        )
    )

    val MELON_VPN_COMPATIBILITY = Compatibility(
        name = "Melon VPN",
        packageName = "com.vpnbottle.melon.free.unblock.fast.vpn",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "8.0.527",
                versionCode = 80527
            ),
            AppTarget(
                version = "8.0.338",
            ),
            AppTarget(
                version = "8.0.212",
            ),
            AppTarget(
                version = "8.0.211",
            )
        )
    )

    val APK_SIGNER_COMPATIBILITY = Compatibility(
        name = "apk-signer",
        packageName = "com.haibison.apksigner",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "7.3.13",
                versionCode = 123
            ),
            AppTarget(
                version = "7.3.14"
            ),
            AppTarget(
                version = "7.4.0"
            ),
            AppTarget(
                version = "7.4.2"
            )
        )
    )

    val FOOTEJ_COMPATIBILITY = Compatibility(
        name = "Footej Camera",
        packageName = "com.footej.camera",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x008D85,
        targets = listOf(
            AppTarget(
                version = "2.4.1 build 202",
                versionCode = 20202,
            )
        )
    )
    val MVIDEO_COMPATIBILITY = Compatibility(
        name = "Mvideo",
        packageName = "music.videomaker.slideshow",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x7DFD91,
        targets = listOf(
            AppTarget(
                version = "1.0.11515",
                versionCode = 11515,
            )
        )
    )

    val BEATLY_COMPATIBILITY = Compatibility(
        name = "Beat.ly",
        packageName = "vinkle.video.editor",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0B0217,
        targets = listOf(
            AppTarget(
                version = "2.46.10897",
                versionCode = 10897,
            ),
            AppTarget(
                version = "2.46.10891"
            )
        )
    )
    val REVERSO_COMPATIBILITY = Compatibility(
        name = "Reverso Context",
        packageName = "com.softissimo.reverso.context",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF8FBFF,
        targets = listOf(
            AppTarget(
                version = "16.5.0",
                versionCode = 12000099
            )
        )
    )

    val FFPMPEG_COMPATIBILITY = Compatibility(
        name = "FFmpeg Media Encoder",
        packageName = "com.silentlexx.ffmpeggui",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C300,
        targets = listOf(
            AppTarget(
                version = null,
            )
        )
    )

    val VIDMA_COMPATIBILITY = Compatibility(
        name = "Vidma",
        packageName = "vidma.video.editor.videomaker",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1C1C1C,
        targets = listOf(
            AppTarget(
                version = "2.11.5",
                versionCode = 20110501
            )
        )
    )

    val VIDEO_COMPATIBILITY = Compatibility(
        name = "Video to MP3",
        packageName = "mp3videoconverter.videotomp3.videotomp3converter",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xCE2492,
        targets = listOf(
            AppTarget(
                version = "2.2.7.1",
                versionCode = 227100
            )
        )
    )

    val OVICUT_COMPATIBILITY = Compatibility(
        name = "OviCut",
        packageName = "video.editor.videoeditor.musicvideoeditor",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1C2029,
        targets = listOf(
            AppTarget(
                version = "2.3.1",
                versionCode = 3203017
            )
        )
    )

    val GOCUT_COMPATIBILITY = Compatibility(
        name = "GoCut",
        packageName = "com.videoedit.gocut",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "3.0.4",
                versionCode = 311
            ),
            AppTarget(
                version = "3.0.3",
            ),
            AppTarget(
                version = "3.0.2",
            ),
            AppTarget(
                version = "3.0.1",
            )
        )
    )

    val TREBEDIT_COMPATIBILITY = Compatibility(
        name = "TrebEdit",
        packageName = "com.teejay.trebedit",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x293F53,
        targets = listOf(
            AppTarget(
                version = "3.5.5",
                versionCode = 114
            )
        )
    )

    val YATSE_COMPATIBILITY = Compatibility(
        name = "Yatse",
        packageName = "org.leetzone.android.yatsewidgetfree",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00D0C9,
        targets = listOf(
            AppTarget(
                version = "12.0.0",
                versionCode = 31108308
            )
        )
    )

    val WORLD_MAP_COMPATIBILITY = Compatibility(
        name = "World Map Quiz",
        packageName = "com.qbis.guessthecountry",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x59ADAE,
        targets = listOf(
            AppTarget(
                version = "3.38",
                versionCode = 169
            )
        )
    )

    val MP3CUTTER_COMPATIBILITY = Compatibility(
        name = "MP3 Cutter and Ringtone Maker",
        packageName = "com.atomic.apps.ringtone.cutter",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC02997,
        targets = listOf(
            AppTarget(
                version = "4.1",
                versionCode = 400001
            )
        )
    )

    val WHEREISMYTRAIN_COMPATIBILITY = Compatibility(
        name = "Where is my Train",
        packageName = "com.whereismytrain.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x03A9F4,
        targets = listOf(
            AppTarget(
                version = "7.1.5.974952539",
            )
        )
    )

    val IDM_COMPATIBILITY = Compatibility(
        name = "1DM",
        packageName = "idm.internet.download.manager",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1689C5,
        targets = listOf(
            AppTarget(
                version = "20.0",
                versionCode = 30257,
                description = "Universal APKM (160-640 dpi, Android 7.0+), build 30257"
            )
        )
    )

    val INSTA_LITE_COMPATIBILITY = Compatibility(
        name = "Instagram Lite",
        packageName = "com.instagram.lite",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = null
            )
        )
    )

}
